package com.example.kainusa

import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kainusa.databinding.FragmentHistoryBinding
import com.example.kainusa.databinding.FragmentPaymentReceiptBinding
import com.example.kainusa.databinding.FragmentTicketBinding
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class TicketFragment : BaseFragment<FragmentTicketBinding>(FragmentTicketBinding::inflate) {
    override fun init() {
        vm.refreshOrders(main.store)
        val o = vm.order(vm.lastOrder?.code) ?: vm.lastOrder ?: return
        vm.lastOrder = o
        b.header.setup(
            if (o.status == OrderStatus.LUNAS) "Boarding Pass" else "Detail tiket",
            if (o.status == OrderStatus.LUNAS) "Tunjukkan saat boarding di stasiun" else o.code,
            { main.back() }, if (o.status == OrderStatus.LUNAS) 4 else null, service = orderService(o.service)
        )

        b.tvTrain.text = o.trainName
        b.tvRoute.text = "${o.from.code} → ${o.to.code}"
        b.tvStationNames.text = "${o.from.name} → ${o.to.name}"
        b.tvClass.pill(o.kelas, R.color.orange, R.color.navy)
        b.tvDate.text = o.date.format(DateTimeFormatter.ofPattern("d MMM yyyy", LanguageManager.dateLocale))
        b.tvDepart.text = o.depart
        b.tvArrival.text = o.arrival.ifBlank { "-" }
        b.tvSeats.text = o.seats
        b.qr.code = o.code
        b.tvCode.text = o.code

        val seatList = o.seats.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val passengerLines = o.passengerNames.mapIndexed { index, name ->
            val seat = seatList.getOrNull(index)
            if (seat.isNullOrBlank()) name else "$name  ·  $seat"
        }
        b.tvPassengers.text = if (passengerLines.isEmpty()) {
            "Data penumpang tidak tersedia"
        } else passengerLines.joinToString("\n")

        b.tvBookingDetail.text = listOf(o.service, o.returnDetail)
            .filter { it.isNotBlank() }.joinToString("\n")
        b.tvBookingDetail.visibility = if (b.tvBookingDetail.text.isEmpty())
            android.view.View.GONE else android.view.View.VISIBLE

        renderStatus(o)
        b.btnPrintBoardingPass.setOnClickListener {
            DocumentPrinter.printBoardingPass(requireContext(), o)
        }
        b.btnPaymentReceipt.setOnClickListener { main.open(PaymentReceiptFragment()) }
        b.btnHistory.setOnClickListener { main.resetTo(HistoryFragment()) }
        LanguageManager.apply(b.root, main.store.language)
    }

    private fun renderStatus(o: Order) {
        val active = o.status == OrderStatus.LUNAS
        val cancelled = o.status == OrderStatus.DIBATALKAN
        b.tvStatusBanner.text = when (o.status) {
            OrderStatus.LUNAS -> "Pembayaran berhasil"
            OrderStatus.SELESAI -> "Perjalanan selesai"
            else -> "Tiket dibatalkan"
        }
        if (cancelled) {
            b.statusBanner.backgroundTintList = androidx.core.content.ContextCompat
                .getColorStateList(requireContext(), R.color.red_bg)
            val red = androidx.core.content.ContextCompat.getColor(requireContext(), R.color.red_fg)
            b.tvStatusBanner.setTextColor(red)
            b.ivStatusBanner.visibility = android.view.View.GONE
        }

        b.qr.visibility = if (active) android.view.View.VISIBLE else android.view.View.GONE
        b.btnPrintBoardingPass.visibility = if (active) android.view.View.VISIBLE else android.view.View.GONE
        b.btnCancelTicket.visibility =
            if (o.canCancel(System.currentTimeMillis())) android.view.View.VISIBLE else android.view.View.GONE
        b.btnCancelTicket.setOnClickListener { askCancel(o) }
    }

    private fun askCancel(o: Order) {
        val language = main.store.language
        val refund = refundFor(o.total)
        val message = if (language == "en")
            "Total paid: ${rupiah(o.total)}\nDeductions (service fee + $CANCEL_FEE_PERCENT%): ${rupiah(o.total - refund)}\nRefund: ${rupiah(refund)}\n\nAll passengers and trips in booking ${o.code} will be cancelled."
        else
            "Total dibayar: ${rupiah(o.total)}\nPotongan (biaya layanan + $CANCEL_FEE_PERCENT%): ${rupiah(o.total - refund)}\nDana kembali: ${rupiah(refund)}\n\nSemua penumpang dan perjalanan pada kode ${o.code} akan dibatalkan."
        com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle(LanguageManager.text("Batalkan tiket?", language))
            .setMessage(message)
            .setNegativeButton(LanguageManager.text("Belum", language), null)
            .setPositiveButton(LanguageManager.text("Batalkan tiket", language)) { _, _ ->
                if (vm.cancelOrder(main.store, o.code) != null) {
                    toast("Tiket berhasil dibatalkan.")
                    main.resetTo(HistoryFragment())
                } else toast("Batas waktu pembatalan sudah lewat")
            }
            .show()
    }
}

class PaymentReceiptFragment : BaseFragment<FragmentPaymentReceiptBinding>(FragmentPaymentReceiptBinding::inflate) {
    override fun init() {
        val o = vm.lastOrder ?: run {
            toast("Data pesanan tidak tersedia")
            main.back()
            return
        }
        b.header.setup("Bukti Pembayaran", "Rincian transaksi tiket KAInusa", { main.back() })

        val english = main.store.language == "en"
        val locale = if (english) Locale.ENGLISH else LOCALE_ID
        val paidAt = if (o.paidAt > 0L) {
            LocalDateTime.ofInstant(Instant.ofEpochMilli(o.paidAt), ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", locale))
        } else if (english) "Not available" else "Tidak tersedia"
        val subtotal = (o.total + o.discountAmount - SERVICE_FEE).coerceAtLeast(0)

        b.tvReceiptNumber.text = "${if (english) "Receipt no." else "No. bukti"}: PAY-${o.code}"
        b.tvPaidAt.text = "${if (english) "Payment date" else "Tanggal pembayaran"}: $paidAt"
        b.tvTrain.text = o.trainName
        b.tvRoute.text = "${o.from.name} (${o.from.code}) → ${o.to.name} (${o.to.code})"
        val travelDate = o.date.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))
        b.tvTravelInfo.text = if (english) "$travelDate · Departure ${o.depart} · ${LanguageManager.text(o.kelas, "en")} · Seats ${o.seats}"
            else "$travelDate · ${o.depart} · ${o.kelas} · Kursi ${o.seats}"
        b.tvMethod.text = o.method.ifBlank { "-" }
        b.tvPaymentReference.text = o.paymentReference.ifBlank { "-" }
        b.tvTicketSubtotal.text = rupiah(subtotal)
        b.tvServiceFee.text = rupiah(SERVICE_FEE)
        b.rowPromo.visibility = if (o.discountAmount > 0) android.view.View.VISIBLE else android.view.View.GONE
        b.tvPromoLabel.text = if (o.promoCode.isBlank()) "Promo" else "Promo (${o.promoCode})"
        b.tvPromoAmount.text = "-${rupiah(o.discountAmount)}"
        b.tvTotalPaid.text = rupiah(o.total)
        b.tvPaymentStatus.text = when (o.status) {
            OrderStatus.LUNAS -> if (english) "PAID" else "LUNAS"
            OrderStatus.SELESAI -> if (english) "PAID · COMPLETED" else "LUNAS · SELESAI"
            OrderStatus.MENUNGGU -> if (english) "AWAITING PAYMENT" else "MENUNGGU PEMBAYARAN"
            OrderStatus.KEDALUWARSA -> if (english) "EXPIRED" else "KEDALUWARSA"
            OrderStatus.DIBATALKAN -> (if (english) "CANCELLED · Refund " else "DIBATALKAN · Dana kembali ") +
                rupiah(o.refundAmount)
        }

        b.btnPrintReceipt.setOnClickListener {
            DocumentPrinter.printPaymentReceipt(requireContext(), o)
        }
        b.btnBackToTicket.setOnClickListener { main.back() }
        LanguageManager.apply(b.root, main.store.language)
    }
}

class HistoryFragment : BaseFragment<FragmentHistoryBinding>(FragmentHistoryBinding::inflate) {
    override val showNav = true
    override val tabId = R.id.nav_history

    override fun init() {
        b.header.setup("Riwayat pesanan", "Semua perjalananmu")
        vm.refreshOrders(main.store)

        val adapter = OrderAdapter { o ->
            vm.refreshOrders(main.store)
            val current = vm.order(o.code) ?: o
            when {
                current.status == OrderStatus.MENUNGGU ->
                    main.open(PaymentInstructionFragment.of(current.code, fromHistory = true))
                current.status == OrderStatus.KEDALUWARSA -> toast("Pesanan sudah kedaluwarsa")
                current.paidAt == 0L && current.status == OrderStatus.DIBATALKAN ->
                    toast("Pesanan ini dibatalkan sebelum dibayar")
                else -> {
                    vm.lastOrder = current
                    main.open(TicketFragment())
                }
            }
        }
        b.rv.layoutManager = LinearLayoutManager(requireContext())
        b.rv.adapter = adapter

        fun load(filter: String) {
            adapter.items = vm.orders.filter {
                when (filter) {
                    "Aktif" -> it.status == OrderStatus.LUNAS || it.status == OrderStatus.MENUNGGU
                    "Selesai" -> it.status == OrderStatus.SELESAI
                    "Batal" -> it.status == OrderStatus.DIBATALKAN || it.status == OrderStatus.KEDALUWARSA
                    else -> true
                }
            }
        }
        b.filterRow.setChips(listOf("Semua", "Aktif", "Selesai", "Batal"), "Semua") { load(it) }
        load("Semua")
    }
}
