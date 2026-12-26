package com.example.kainusa

import android.os.CountDownTimer
import android.text.InputFilter
import android.text.InputType
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.kainusa.databinding.FragmentPassengersBinding
import com.example.kainusa.databinding.ItemContactBinding
import com.example.kainusa.databinding.FragmentPaymentBinding
import com.example.kainusa.databinding.FragmentResultsBinding
import com.example.kainusa.databinding.FragmentSeatsBinding
import com.example.kainusa.databinding.ItemDayBinding
import com.example.kainusa.databinding.ItemMethodBinding
import com.example.kainusa.databinding.ItemPassengerBinding
import java.time.format.DateTimeFormatter

class ResultsFragment : BaseFragment<FragmentResultsBinding>(FragmentResultsBinding::inflate) {
    private val returning get() = arguments?.getBoolean("returning") == true

    override fun init() {
        val initial = if (returning) vm.returnDate ?: return else vm.date
        val minimum = if (returning) vm.date else java.time.LocalDate.now()
        val days = (-1L..3L).map { initial.plusDays(it) }.filter { !it.isBefore(minimum) }
        val from = if (returning) vm.to else vm.from
        val to = if (returning) vm.from else vm.to
        val dayFmt = DateTimeFormatter.ofPattern("EEE", LanguageManager.dateLocale)
        val fullFmt = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", LanguageManager.dateLocale)
        val title = "${from.name} → ${to.name}"
        b.header.setup(title, null, { main.back() }, service = vm.service)
        b.rvTrains.layoutManager = LinearLayoutManager(requireContext())
        b.btnChangeSearch.text = if (returning) "Kembali" else "Ubah pencarian"
        b.btnChangeSearch.setOnClickListener { main.back() }

        fun render(date: java.time.LocalDate) {
            val leg = if (returning) "Pulang" else "Berangkat"
            b.header.tvSubtitle.apply {
                text = "$leg · ${date.format(fullFmt)} · ${vm.passengers} penumpang"
                visibility = android.view.View.VISIBLE
            }

            val earliest = if (returning) vm.train?.arrivesAt(vm.date) else null
            val list = schedules(vm.service, from, to, date).filter {
                (vm.kelas == "Semua" || it.kelas == vm.kelas ||
                    (vm.kelas == "Ekonomi" && it.kelas.startsWith("Ekonomi"))) &&
                    (earliest == null || it.departsAt(date).isAfter(earliest))
            }.map { it.copy(seatsLeft = vm.seatsAvailable(it, date)) }
            b.tvEmpty.visibility = if (list.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
            b.btnChangeSearch.visibility = b.tvEmpty.visibility
            b.rvTrains.adapter = TrainAdapter(list, from.name, to.name, vm.passengers) {
                vm.chooseTrain(it, returning)
                val isReturn = returning
                main.open(SeatsFragment().apply {
                    arguments = android.os.Bundle().apply { putBoolean("returning", isReturn) }
                })
            }
            b.dayRow.removeAllViews()
            days.forEach { day ->
                val item = ItemDayBinding.inflate(layoutInflater, b.dayRow, false)
                item.tvDay.text = day.format(dayFmt)
                item.tvNum.text = "${day.dayOfMonth}"
                item.root.isSelected = day == date
                item.root.setOnClickListener {
                    if (returning) vm.returnDate = day
                    else {
                        vm.date = day
                        if (vm.roundTrip && vm.returnDate?.isBefore(day) != false) vm.returnDate = day
                    }
                    render(day)
                }
                b.dayRow.addView(item.root)
            }
        }
        render(initial)
    }
}

class SeatsFragment : BaseFragment<FragmentSeatsBinding>(FragmentSeatsBinding::inflate) {
    private var coach = 1
    private val returning get() = arguments?.getBoolean("returning") == true
    private val selection get() = if (returning) vm.returnSeats else vm.seats

    override fun init() {
        val t = (if (returning) vm.returnTrain else vm.train) ?: return
        b.vSelected.isSelected = true
        b.header.setup(if (returning) "Pilih kursi pulang" else "Pilih kursi", "${t.name} · ${t.kelas}", { main.back() }, 1, service = vm.service)
        b.coachRow.setChips(listOf("Gerbong 1", "Gerbong 2", "Gerbong 3"), "Gerbong $coach") {
            coach = it.last().digitToInt()
            renderSeats()
        }
        b.bottom.btnAction.setOnClickListener {
            if (vm.roundTrip && !returning) {
                main.open(ResultsFragment().apply {
                    arguments = android.os.Bundle().apply { putBoolean("returning", true) }
                })
            } else {
                vm.preparePassengers()
                main.open(PassengerFragment())
            }
        }
        renderSeats()
    }

    private fun renderSeats() {
        val ctx = requireContext()
        b.seatContainer.removeAllViews()
        for (row in 1..SEAT_ROWS) {
            val line = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
            listOf("A", "B", null, "C", "D").forEach { col ->
                if (col == null) {
                    line.addView(android.view.View(ctx), LinearLayout.LayoutParams(ctx.dp(30), 1))
                } else if (seatExists("$row$col")) {
                    line.addView(seatView("$row$col"), LinearLayout.LayoutParams(ctx.dp(46), ctx.dp(46)).apply {
                        setMargins(ctx.dp(5), ctx.dp(5), ctx.dp(5), ctx.dp(5))
                    })
                } else {

                    line.addView(android.view.View(ctx), LinearLayout.LayoutParams(ctx.dp(46), ctx.dp(46)).apply {
                        setMargins(ctx.dp(5), ctx.dp(5), ctx.dp(5), ctx.dp(5))
                    })
                }
            }
            b.seatContainer.addView(line)
        }
        refreshBottom()
    }

    private fun seatView(label: String): TextView {
        val ctx = requireContext()
        val key = SeatKey(coach, label)
        val train = if (returning) vm.returnTrain else vm.train
        val day = if (returning) vm.returnDate else vm.date
        val taken = train != null && day != null && label in vm.unavailableSeats(train, day, coach)
        val selected = key in selection
        return TextView(ctx).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = 15f
            setBackgroundResource(R.drawable.bg_seat)
            setTextColor(ContextCompat.getColorStateList(ctx, R.color.seat_text))
            setTypeface(null, if (selected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
            isEnabled = !taken
            isSelected = selected
            setOnClickListener { vm.toggleSeat(key, returning); renderSeats() }
        }
    }

    private fun refreshBottom() {
        val label = if (selection.isEmpty()) "Pilih ${vm.passengers} kursi"
            else "${selection.size} kursi · ${selection.joinToString { it.text }}"
        b.bottom.tvLabel.text = LanguageManager.text(label, main.store.language)
        b.bottom.tvTotal.text = rupiah(vm.ticketTotal)
        b.bottom.btnAction.text = "Lanjut"
        b.bottom.btnAction.isEnabled = selection.size == vm.passengers
        LanguageManager.apply(b.root, main.store.language)
    }
}

class PassengerFragment : BaseFragment<FragmentPassengersBinding>(FragmentPassengersBinding::inflate) {
    private val items = mutableListOf<ItemPassengerBinding>()

    override fun init() {
        b.header.setup("Data penumpang", "Isi sesuai kartu identitas", { main.back() }, 2, service = vm.service)
        items.clear()
        val profile = main.store.readProfile()
        if (vm.contactName.isBlank()) vm.contactName = profile.name
        if (vm.contactPhone.isBlank()) vm.contactPhone = profile.phone
        if (vm.contactEmail.isBlank()) vm.contactEmail = main.store.email.orEmpty()

        val contact = ItemContactBinding.inflate(layoutInflater, b.passengerList, false)
        contact.etContactName.setText(vm.contactName)
        contact.etContactPhone.setText(vm.contactPhone)
        contact.etContactEmail.setText(vm.contactEmail)
        contact.etContactName.doAfterTextChanged { vm.contactName = it.toString() }
        contact.etContactPhone.doAfterTextChanged { vm.contactPhone = it.toString() }
        contact.etContactEmail.doAfterTextChanged { vm.contactEmail = it.toString() }
        contact.cbSelf.isChecked = vm.selfIsPassenger
        contact.cbSelf.setOnCheckedChangeListener { _, checked ->
            val first = items.firstOrNull()
            val me = main.store.readProfile()
            if (checked && me.nik.isEmpty()) {

                contact.cbSelf.isChecked = false
                toast("Isi nomor KTP di Profil terlebih dahulu")
                return@setOnCheckedChangeListener
            }
            vm.selfIsPassenger = checked
            first ?: return@setOnCheckedChangeListener
            if (checked) {
                vm.idTypes[0] = "KTP"
                first.idTypeRow.setChips(listOf("KTP", "Paspor"), "KTP") {
                    if (vm.idTypes[0] != it) {
                        vm.idTypes[0] = it
                        applyIdType(first, it)
                        first.etId.setText("")
                    }
                }
                applyIdType(first, "KTP")
                first.etName.setText(me.name)
                first.etId.setText(me.nik)
            } else {
                first.etName.setText("")
                first.etId.setText("")
            }
        }

        contact.root.isSaveFromParentEnabled = false
        b.passengerList.addView(contact.root)

        val saved = main.store.readSavedPassengers()
        vm.names.indices.forEach { i ->
            val item = ItemPassengerBinding.inflate(layoutInflater, b.passengerList, false)
            item.tvTitle.text = "Penumpang ${i + 1}"
            val outbound = vm.seats[i].text
            val inbound = vm.returnSeats.getOrNull(i)?.text
            item.tvSeat.pill(
                LanguageManager.text(if (inbound == null) "Kursi $outbound" else "$outbound / $inbound", main.store.language),
                R.color.orange_bg, R.color.orange_fg
            )
            item.etName.setText(vm.names[i])
            item.etId.setText(vm.ids[i])
            item.etName.doAfterTextChanged { vm.names[i] = it.toString() }
            item.etId.doAfterTextChanged { vm.ids[i] = it.toString().trim().uppercase() }
            item.titleRow.setChips(listOf("Tuan", "Nyonya"), vm.titles[i]) { vm.titles[i] = it }
            applyIdType(item, vm.idTypes[i])
            item.idTypeRow.setChips(listOf("KTP", "Paspor"), vm.idTypes[i]) {
                if (vm.idTypes[i] != it) {
                    vm.idTypes[i] = it
                    applyIdType(item, it)
                    item.etId.setText("")
                }
            }
            item.btnSaved.visibility = if (saved.isEmpty()) View.GONE else View.VISIBLE
            item.btnSaved.setOnClickListener { pickSaved(i, item, saved) }
            item.root.isSaveFromParentEnabled = false
            b.passengerList.addView(item.root)
            items.add(item)
        }

        b.bottom.tvLabel.text = LanguageManager.text("Total", main.store.language)
        b.bottom.tvTotal.text = rupiah(vm.ticketTotal)
        b.bottom.btnAction.setOnClickListener {
            if (validate(contact)) main.open(PaymentFragment())
        }
    }

    private fun applyIdType(item: ItemPassengerBinding, type: String) {
        val passport = type == "Paspor"
        item.etId.inputType = if (passport)
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
        else InputType.TYPE_CLASS_NUMBER
        item.etId.filters = arrayOf(InputFilter.LengthFilter(if (passport) 9 else 16))
        item.etId.hint = LanguageManager.text(if (passport) "Nomor paspor" else "16 digit", main.store.language)
    }

    private fun pickSaved(index: Int, item: ItemPassengerBinding, saved: List<SavedPassenger>) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(LanguageManager.text("Penumpang tersimpan", main.store.language))
            .setItems(saved.map { "${it.name} · ${it.idType} ••••${it.id.takeLast(4)}" }.toTypedArray()) { _, which ->
                val p = saved[which]
                vm.titles[index] = p.title
                vm.idTypes[index] = p.idType
                item.titleRow.setChips(listOf("Tuan", "Nyonya"), p.title) { vm.titles[index] = it }
                applyIdType(item, p.idType)
                item.idTypeRow.setChips(listOf("KTP", "Paspor"), p.idType) {
                    vm.idTypes[index] = it
                    applyIdType(item, it)
                    item.etId.setText("")
                }
                item.etName.setText(p.name)
                item.etId.setText(p.id)
            }.show()
    }

    private fun validate(contact: ItemContactBinding): Boolean {
        fun error(message: String) = LanguageManager.text(message, main.store.language)
        var ok = true
        fun check(field: android.widget.EditText, valid: Boolean, message: String) {
            field.error = if (valid) null else error(message)
            if (!valid) ok = false
        }
        check(contact.etContactName, validName(vm.contactName), "Minimal 3 huruf")
        check(contact.etContactPhone,
            Regex("[+]?[0-9]{8,15}").matches(vm.contactPhone.filterNot { it in " -()" }),
            "Gunakan 8–15 digit, boleh diawali +")
        check(contact.etContactEmail,
            android.util.Patterns.EMAIL_ADDRESS.matcher(vm.contactEmail.trim()).matches(),
            "Format email tidak valid")
        items.forEachIndexed { i, item ->
            check(item.etName, validName(vm.names[i]), "Isi nama lengkap (huruf saja)")
            val passport = vm.idTypes[i] == "Paspor"
            val idOk = if (passport) validPassport(vm.ids[i]) else validNik(vm.ids[i])
            check(item.etId, idOk, if (passport) "Nomor paspor 6–9 karakter" else "Harus 16 digit")
            if (idOk && vm.ids.count { it == vm.ids[i] } > 1)
                check(item.etId, false, "Identitas sama dengan penumpang lain")
        }
        if (ok) main.store.savePassengers(vm.names.indices.map {
            SavedPassenger(vm.titles[it], vm.names[it].trim(), vm.idTypes[it], vm.ids[it])
        })
        return ok
    }
}

class PaymentFragment : BaseFragment<FragmentPaymentBinding>(FragmentPaymentBinding::inflate) {
    private var timer: CountDownTimer? = null

    private data class PaymentGroup(
        val title: String,
        val subtitle: String,
        val icon: Int,
        val providers: List<String>
    )

    private val groups = listOf(
        PaymentGroup(
            "Virtual Account", "Transfer melalui rekening bank", R.drawable.ic_wallet,
            listOf("BCA Virtual Account", "BRI Virtual Account", "BNI Virtual Account", "Mandiri Virtual Account", "Permata Virtual Account")
        ),
        PaymentGroup(
            "QRIS", "Pembayaran menggunakan kode QR", R.drawable.ic_ticket,
            listOf("QRIS")
        ),
        PaymentGroup(
            "E-Wallet", "Bayar menggunakan saldo dompet digital", R.drawable.ic_wallet,
            listOf("DANA", "OVO", "GoPay", "ShopeePay", "LinkAja")
        )
    )

    override fun init() {
        val t = vm.train ?: return
        b.header.setup("Pembayaran", "Periksa pesananmu", { main.back() }, 3, service = vm.service)

        val inbound = if (vm.roundTrip) vm.returnTrain else null
        b.tvTrain.text = if (inbound == null) "${t.name} · ${t.kelas}"
            else "${t.name} / ${inbound.name}"
        b.tvTickets.text = if (inbound == null) "${vm.passengers} tiket × ${rupiah(t.price)}"
            else "${vm.passengers} × (${rupiah(t.price)} + ${rupiah(inbound.price)})"
        b.tvPassengers.text = vm.names.joinToString(", ")
        b.tvTicketsPrice.text = rupiah(vm.ticketTotal)
        b.tvFee.text = rupiah(SERVICE_FEE)
        renderPaymentGroups()
        renderPromoSection()

        b.bottom.tvLabel.text = LanguageManager.text("Total", main.store.language)
        b.bottom.tvTotal.text = rupiah(vm.payableTotal)
        b.bottom.btnAction.text = "Lanjut bayar"
        b.bottom.btnAction.isEnabled = !vm.paymentMethod.isNullOrBlank()

        val deadline = vm.paymentDeadline
            ?: (System.currentTimeMillis() + PAYMENT_WINDOW_MS).also { vm.paymentDeadline = it }
        b.bottom.btnAction.setOnClickListener {
            if (System.currentTimeMillis() >= deadline) {
                timer?.cancel()
                expirePayment()
                return@setOnClickListener
            }
            if (vm.paymentMethod.isNullOrBlank()) {
                toast("Pilih metode pembayaran terlebih dahulu")
                return@setOnClickListener
            }
            vm.ensurePaymentReference()
            val order = vm.hold(main.store)
            if (order == null) toast("Pembayaran belum dapat dikonfirmasi. Periksa data pesanan.")
            else main.open(PaymentInstructionFragment.of(order.code))
        }

        startTimer(deadline)
    }

    private fun renderPromoSection() {
        var promo = vm.selectedPromo
        if (promo != null && !PromoCatalog.isEligible(promo, vm, main.store)) {
            vm.selectPromo(null, main.store)
            promo = null
            toast(LanguageManager.text("Promo tidak lagi memenuhi syarat dan telah dihapus.", main.store.language))
        }

        b.rowDiscount.visibility = if (promo == null) View.GONE else View.VISIBLE
        b.tvDiscountLabel.text = LanguageManager.text("Diskon promo", main.store.language)
        b.tvDiscountAmount.text = "- ${rupiah(vm.discountAmount)}"
        b.tvTotalPay.text = rupiah(vm.payableTotal)

        if (promo == null) {
            b.tvPromoTitle.text = LanguageManager.text("Pilih promo", main.store.language)
            b.tvPromoSubtitle.text = LanguageManager.text("Gunakan kode promo yang tersedia", main.store.language)
            b.tvPromoAction.text = LanguageManager.text("Pilih", main.store.language)
        } else {
            b.tvPromoTitle.text = "${promo.code} · ${LanguageManager.text(promo.title, main.store.language)}"
            b.tvPromoSubtitle.text = "${LanguageManager.text("Diskon berhasil diterapkan", main.store.language)}: ${rupiah(vm.discountAmount)}"
            b.tvPromoAction.text = LanguageManager.text("Ganti", main.store.language)
        }
        b.promoCard.setOnClickListener { showPromoPicker() }
        b.bottom.tvTotal.text = rupiah(vm.payableTotal)
    }

    private fun showPromoPicker() {
        val ctx = requireContext()
        val language = main.store.language
        var pickerDialog: androidx.appcompat.app.AlertDialog? = null

        val list = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, ctx.dp(4), 0, ctx.dp(8))
        }
        val intro = TextView(ctx).apply {
            text = LanguageManager.text(
                "Pilih satu promo yang memenuhi syarat. Diskon dihitung dari subtotal harga tiket, tidak termasuk biaya layanan.",
                language
            )
            textSize = 13f
            setTextColor(ContextCompat.getColor(ctx, R.color.muted))
            setPadding(ctx.dp(2), ctx.dp(2), ctx.dp(2), ctx.dp(12))
        }
        list.addView(intro)

        PromoCatalog.items.forEach { promo ->
            val eligible = PromoCatalog.isEligible(promo, vm, main.store)
            val selected = promo.id == vm.selectedPromoId
            val card = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(ctx.dp(10), ctx.dp(10), ctx.dp(10), ctx.dp(10))
                background = GradientDrawable().apply {
                    cornerRadius = ctx.dp(14).toFloat()
                    setColor(ContextCompat.getColor(ctx, if (selected) R.color.blue_bg else R.color.white))
                    setStroke(
                        ctx.dp(if (selected) 2 else 1),
                        ContextCompat.getColor(ctx, if (selected) R.color.blue else R.color.line)
                    )
                }
                isClickable = eligible
                isFocusable = eligible
                alpha = if (eligible) 1f else 0.78f
            }

            val image = ImageView(ctx).apply {
                setImageResource(PromoCatalog.imageFor(promo, language))
                scaleType = ImageView.ScaleType.CENTER_CROP
                contentDescription = LanguageManager.text(promo.title, language)
                clipToOutline = true
                background = GradientDrawable().apply { cornerRadius = ctx.dp(9).toFloat() }
            }
            card.addView(image, LinearLayout.LayoutParams(ctx.dp(112), ctx.dp(63)))

            val details = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
            }
            val title = TextView(ctx).apply {
                text = "${promo.code} · ${LanguageManager.text(promo.title, language)}"
                textSize = 13.5f
                setTextColor(ContextCompat.getColor(ctx, R.color.navy))
                setTypeface(typeface, Typeface.BOLD)
            }
            details.addView(title)

            val discount = TextView(ctx).apply {
                text = "${promo.percent}% OFF · ${if (language == "en") "Max." else "Maks."} ${rupiah(promo.maxDiscount)}"
                textSize = 12.5f
                setTextColor(ContextCompat.getColor(ctx, R.color.green_fg))
                setTypeface(typeface, Typeface.BOLD)
                setPadding(0, ctx.dp(3), 0, ctx.dp(2))
            }
            details.addView(discount)

            val description = TextView(ctx).apply {
                text = LanguageManager.text(promo.description, language)
                textSize = 11.5f
                maxLines = 2
                setTextColor(ContextCompat.getColor(ctx, R.color.muted))
            }
            details.addView(description)

            val minimum = TextView(ctx).apply {
                text = "${LanguageManager.text("Minimum harga tiket", language)} ${rupiah(promo.minSpend)}"
                textSize = 11f
                setTextColor(ContextCompat.getColor(ctx, R.color.muted))
                setPadding(0, ctx.dp(3), 0, 0)
            }
            details.addView(minimum)

            val status = TextView(ctx).apply {
                text = when {
                    selected -> "${LanguageManager.text("Promo sedang dipakai", language)} · ${LanguageManager.text("Diskon", language)} ${rupiah(promo.discount(vm.ticketTotal))}"
                    eligible -> "${LanguageManager.text("Bisa digunakan", language)} · ${LanguageManager.text("Diskon", language)} ${rupiah(promo.discount(vm.ticketTotal))}"
                    else -> "${LanguageManager.text("Belum memenuhi syarat", language)}: ${LanguageManager.text(PromoCatalog.unavailableReason(promo, vm, main.store), language)}"
                }
                textSize = 11f
                setTextColor(ContextCompat.getColor(ctx, if (eligible) R.color.green_fg else R.color.orange_fg))
                setPadding(0, ctx.dp(4), 0, 0)
            }
            details.addView(status)

            card.addView(details, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = ctx.dp(10)
            })
            list.addView(card, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = ctx.dp(10) })

            if (eligible) {
                card.setOnClickListener {
                    if (vm.selectPromo(promo.id, main.store)) {
                        pickerDialog?.dismiss()
                        renderPromoSection()
                        toast(LanguageManager.text("Promo berhasil digunakan", language))
                    }
                }
            }
        }

        val scroll = ScrollView(ctx).apply {
            isFillViewport = true
            addView(list)
        }
        val builder = MaterialAlertDialogBuilder(ctx)
            .setTitle(LanguageManager.text("Pilih promo", language))
            .setView(scroll)
            .setNegativeButton(LanguageManager.text("Tutup", language), null)

        if (vm.selectedPromoId != null) {
            builder.setNeutralButton(LanguageManager.text("Hapus promo", language)) { _, _ ->
                vm.selectPromo(null, main.store)
                renderPromoSection()
                toast(LanguageManager.text("Promo dihapus", language))
            }
        }

        pickerDialog = builder.create()
        pickerDialog?.show()
    }

    private fun renderPaymentGroups() {
        val ctx = requireContext()
        b.methodList.removeAllViews()

        groups.forEach { group ->
            val groupSelected = group.providers.contains(vm.paymentMethod)
            val header = TextView(ctx).apply {
                text = "${LanguageManager.text(group.title, main.store.language)}  ${if (groupSelected) "▴" else "▾"}\n${LanguageManager.text(group.subtitle, main.store.language)}"
                textSize = 15f
                setTextColor(ContextCompat.getColor(ctx, R.color.navy))
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setPadding(ctx.dp(14), ctx.dp(13), ctx.dp(14), ctx.dp(13))
                setBackgroundResource(R.drawable.bg_box)
                backgroundTintList = android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(ctx, if (groupSelected) R.color.orange_bg else R.color.white)
                )
                isSelected = groupSelected
                contentDescription = "Buka pilihan ${group.title}"
            }
            val children = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                visibility = if (groupSelected) android.view.View.VISIBLE else android.view.View.GONE
                setPadding(ctx.dp(8), ctx.dp(4), ctx.dp(4), ctx.dp(8))
            }

            val savedMethods = main.store.readSavedPaymentMethods()
            group.providers.forEach { provider ->
                val row = ItemMethodBinding.inflate(layoutInflater, children, false)
                row.tvTitle.text = provider
                val sub = if (provider in savedMethods) "Metode tersimpan" else when (group.title) {
                    "Virtual Account" -> "Nomor virtual account otomatis"
                    "QRIS" -> "Scan kode QR"
                    else -> "Pembayaran melalui $provider"
                }
                row.tvSub.text = LanguageManager.text(sub, main.store.language)
                row.icon.setImageResource(group.icon)
                row.icon.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(ctx, when (group.title) {
                        "Virtual Account" -> R.color.cat_blue
                        "QRIS" -> R.color.peach
                        else -> R.color.cat_green
                    })
                )
                row.rb.isChecked = vm.paymentMethod == provider
                row.root.setOnClickListener {
                    vm.paymentMethod = provider
                    vm.paymentReference = null
                    renderPaymentGroups()
                    b.bottom.btnAction.isEnabled = true
                }
                children.addView(row.root)
            }

            header.setOnClickListener {
                val willOpen = children.visibility != android.view.View.VISIBLE
                if (willOpen && !group.providers.contains(vm.paymentMethod)) {
                    vm.paymentMethod = null
                    vm.paymentReference = null
                    b.bottom.btnAction.isEnabled = false
                }
                children.visibility = if (willOpen) android.view.View.VISIBLE else android.view.View.GONE
                header.text = "${LanguageManager.text(group.title, main.store.language)}  ${if (willOpen) "▴" else "▾"}\n${LanguageManager.text(group.subtitle, main.store.language)}"
            }
            b.methodList.addView(header, LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = ctx.dp(6)
            })
            b.methodList.addView(children, LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = ctx.dp(8)
            })
        }
        LanguageManager.apply(b.root, main.store.language)
    }

    private fun startTimer(deadline: Long) {
        val remaining = deadline - System.currentTimeMillis()
        if (remaining <= 0L) {
            expirePayment()
            return
        }
        timer?.cancel()
        timer = object : CountDownTimer(remaining, 1000L) {
            override fun onTick(ms: Long) {
                val seconds = (ms + 999) / 1000
                b.tvTimer.text = "Selesaikan dalam %02d:%02d".format(seconds / 60, seconds % 60)
            }
            override fun onFinish() { b.root.post { expirePayment() } }
        }.start()
    }

    override fun onResume() {
        super.onResume()
        if (vm.paymentDeadline?.let { System.currentTimeMillis() >= it } == true) {
            b.root.post { expirePayment() }
        }
    }

    private fun expirePayment() {
        if (!isAdded || view == null || parentFragmentManager.isStateSaved || vm.paymentDeadline == null) return
        timer?.cancel()
        b.bottom.btnAction.isEnabled = false
        vm.clearBooking()
        vm.refreshOrders(main.store)
        toast("Waktu pembayaran habis. Pesanan dibatalkan.")
        main.resetTo(HomeFragment())
    }

    override fun onDestroyView() {
        timer?.cancel()
        super.onDestroyView()
    }
}

class PaymentInstructionFragment : BaseFragment<com.example.kainusa.databinding.FragmentPaymentInstructionBinding>(
    com.example.kainusa.databinding.FragmentPaymentInstructionBinding::inflate
) {
    private var timer: CountDownTimer? = null
    private val code get() = arguments?.getString("code")

    override fun init() {
        val order = vm.order(code)
        if (order == null || order.status != OrderStatus.MENUNGGU) {

            b.root.post { if (isAdded && !parentFragmentManager.isStateSaved) main.back() }
            return
        }
        val method = order.method
        val fromHistory = arguments?.getBoolean("fromHistory") == true

        b.header.setup("Detail pembayaran", method, { main.back() },
            if (fromHistory) null else 3, service = orderService(order.service))
        b.tvPaymentProvider.text = method
        b.tvPaymentAmount.text = rupiah(order.total)
        val reference = order.paymentReference

        if (method.equals("QRIS", ignoreCase = true)) {
            b.tvReferenceLabel.text = LanguageManager.text("Kode QR pembayaran", main.store.language)
            b.qrPayment.visibility = View.VISIBLE
            b.qrPayment.code = "KAINUSA|QRIS|$reference|${order.total}"
            b.tvPaymentReference.visibility = View.GONE
            b.btnCopyReference.visibility = View.GONE
            b.tvPaymentInstruction.text = LanguageManager.text(
                "1. Buka aplikasi pembayaran yang mendukung QRIS.\n2. Pilih menu Scan atau Bayar dengan QR.\n3. Pindai kode QR di atas.\n4. Periksa nominal pembayaran sebelum melanjutkan.",
                main.store.language
            )
        } else {
            b.tvReferenceLabel.text = LanguageManager.text(
                if (method.contains("Virtual Account", ignoreCase = true)) "Nomor virtual account" else "Kode pembayaran",
                main.store.language
            )
            b.qrPayment.visibility = View.GONE
            b.tvPaymentReference.visibility = View.VISIBLE
            b.tvPaymentReference.text = reference.chunked(4).joinToString(" ")
            b.btnCopyReference.visibility = View.VISIBLE
            b.btnCopyReference.setOnClickListener {
                val clipboard = requireContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                    as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Nomor pembayaran", reference))
                toast("Nomor pembayaran berhasil disalin")
            }
            val instructions = if (method.contains("Virtual Account", ignoreCase = true)) {
                "1. Buka aplikasi mobile banking atau internet banking.\n2. Pilih menu Transfer atau Virtual Account.\n3. Masukkan nomor virtual account di atas.\n4. Pastikan nama dan nominal pembayaran sesuai.\n5. Selesaikan pembayaran pada aplikasi bank."
            } else {
                "1. Buka aplikasi $method.\n2. Pilih menu pembayaran atau tagihan.\n3. Ikuti instruksi pembayaran pada aplikasi.\n4. Pastikan nominal pembayaran sesuai."
            }
            b.tvPaymentInstruction.text = LanguageManager.text(instructions, main.store.language)
        }

        b.btnBackToMethods.visibility = if (fromHistory) View.GONE else View.VISIBLE
        b.btnBackToMethods.setOnClickListener { main.back() }
        b.btnCancelOrder.setOnClickListener { askCancel(order.code) }
        b.bottom.tvLabel.text = LanguageManager.text("Total pembayaran", main.store.language)
        b.bottom.tvTotal.text = rupiah(order.total)
        b.bottom.btnAction.text = LanguageManager.text("Konfirmasi bayar", main.store.language)
        b.bottom.btnAction.setOnClickListener { askPaymentConfirmation(order.code) }
        LanguageManager.apply(b.root, main.store.language)
        startTimer(order.payDeadline)
    }

    private fun askCancel(orderCode: String) {
        val language = main.store.language
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(LanguageManager.text("Batalkan pesanan?", language))
            .setMessage(LanguageManager.text("Kursi yang ditahan akan dilepas.", language))
            .setNegativeButton(LanguageManager.text("Belum", language), null)
            .setPositiveButton(LanguageManager.text("Batalkan pesanan", language)) { _, _ ->
                if (vm.cancelOrder(main.store, orderCode) != null) {
                    timer?.cancel()
                    toast("Pesanan dibatalkan")
                    main.resetTo(HistoryFragment())
                }
            }
            .show()
    }

    private fun askPaymentConfirmation(orderCode: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(LanguageManager.text("Konfirmasi pembayaran", main.store.language))
            .setMessage(LanguageManager.text(
                "Pastikan kamu sudah menyelesaikan pembayaran. Lanjutkan?",
                main.store.language
            ))
            .setNegativeButton(LanguageManager.text("Belum", main.store.language)) { dialog, _ -> dialog.dismiss() }
            .setPositiveButton(LanguageManager.text("Konfirmasi", main.store.language)) { _, _ ->
                if (vm.confirmPayment(main.store, orderCode) == null) {
                    expirePayment()
                } else {
                    timer?.cancel()
                    toast("Pembayaran berhasil")
                    main.finishBooking()
                }
            }
            .show()
    }

    private fun startTimer(deadline: Long) {
        timer?.cancel()
        val remaining = deadline - System.currentTimeMillis()
        if (remaining <= 0L) {
            expirePayment()
            return
        }
        timer = object : CountDownTimer(remaining, 1000L) {
            override fun onTick(ms: Long) {
                val seconds = (ms + 999) / 1000
                b.tvPaymentTimer.text = LanguageManager.text(
                    "Selesaikan dalam %02d:%02d".format(seconds / 60, seconds % 60), main.store.language)
            }
            override fun onFinish() { b.root.post { expirePayment() } }
        }.start()
    }

    override fun onResume() {
        super.onResume()
        val order = vm.order(code) ?: return
        if (order.status == OrderStatus.MENUNGGU && System.currentTimeMillis() >= order.payDeadline) {
            b.root.post { expirePayment() }
        }
    }

    private fun expirePayment() {
        if (!isAdded || view == null || parentFragmentManager.isStateSaved) return
        timer?.cancel()
        vm.refreshOrders(main.store)
        if (vm.holdCode == code) vm.clearBooking()
        toast("Waktu pembayaran habis. Pesanan dibatalkan.")
        main.resetTo(HistoryFragment())
    }

    override fun onDestroyView() {
        timer?.cancel()
        super.onDestroyView()
    }

    companion object {
        fun of(code: String, fromHistory: Boolean = false) = PaymentInstructionFragment().apply {
            arguments = android.os.Bundle().apply {
                putString("code", code)
                putBoolean("fromHistory", fromHistory)
            }
        }
    }
}
