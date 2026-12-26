package com.example.kainusa

import androidx.lifecycle.ViewModel
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

val LOCALE_ID: Locale = Locale.forLanguageTag("id-ID")

fun rupiah(n: Int) = "Rp" + NumberFormat.getNumberInstance(LOCALE_ID).format(n)

fun LocalDate.atEpoch(train: Train, arrival: Boolean): Long =
    (if (arrival) train.arrivesAt(this) else train.departsAt(this))
        .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

class BookingViewModel : ViewModel() {
    var started = false
    var service = Service.INTERCITY
        private set
    var roundTrip = false
    var returnDate: LocalDate? = null
    var returnTrain: Train? = null
    val returnSeats = mutableListOf<SeatKey>()
    var paymentDeadline: Long? = null
    var paymentMethod: String? = null
    var paymentReference: String? = null
    var selectedPromoId: String? = null

    val selectedPromo: PromoDefinition? get() = PromoCatalog.find(selectedPromoId)
    val discountAmount: Int get() = selectedPromo?.discount(ticketTotal) ?: 0
    val payableTotal: Int get() = (grandTotal - discountAmount).coerceAtLeast(0)

    fun selectPromo(promoId: String?, store: DemoStore): Boolean {
        if (promoId == null) {
            selectedPromoId = null
            return true
        }
        val promo = PromoCatalog.find(promoId) ?: return false
        if (!PromoCatalog.isEligible(promo, this, store)) return false
        selectedPromoId = promoId
        return true
    }

    fun selectService(selected: Service) {
        if (service == selected) return
        service = selected
        from = selected.options.first { it.code == selected.origin }
        to = selected.options.first { it.code == selected.destination }
        kelas = "Semua"
        clearBooking()
    }

    fun clearBooking() {
        train = null
        returnTrain = null
        seats.clear()
        returnSeats.clear()
        names.clear()
        ids.clear()
        lastOrder = null
        paymentDeadline = null
        paymentMethod = null
        paymentReference = null
        selectedPromoId = null
        holdCode = null
        titles.clear()
        idTypes.clear()
        contactName = ""
        contactPhone = ""
        contactEmail = ""
        selfIsPassenger = false
    }

    fun loadOrders(store: DemoStore) {
        store.seedDemoOrders()
        orders.clear()
        orders.addAll(store.readOrders())
        refreshOrders(store)
    }

    fun refreshOrders(store: DemoStore) {
        val now = System.currentTimeMillis()
        val updated = orders.map { it.refreshed(now) }
        if (updated != orders) {
            orders.clear()
            orders.addAll(updated)
            store.saveOrders(orders)
        }
    }

    fun order(code: String?): Order? = orders.firstOrNull { it.code == code }

    private fun replace(store: DemoStore, order: Order): Boolean {
        val updated = if (orders.any { it.code == order.code })
            orders.map { if (it.code == order.code) order else it }
        else listOf(order) + orders
        if (!store.saveOrders(updated)) return false
        orders.clear()
        orders.addAll(updated)
        return true
    }

    var from = stations[0]
    var to = stations[1]
    var date: LocalDate = LocalDate.now()
    var passengers = 2
        private set
    var kelas = "Semua"
    var train: Train? = null
    var lastOrder: Order? = null

    val seats = mutableListOf<SeatKey>()
    val names = mutableListOf<String>()
    val ids = mutableListOf<String>()

    val orders = mutableListOf<Order>()

    var holdCode: String? = null
    val titles = mutableListOf<String>()
    val idTypes = mutableListOf<String>()
    var contactName = ""
    var contactPhone = ""
    var contactEmail = ""
    var selfIsPassenger = false

    fun unavailableSeats(train: Train, day: LocalDate, coach: Int): Set<String> {
        val mine = orders.filter { it.code != holdCode }
            .flatMap { it.heldSeats(train.key, day) }
            .filter { it.startsWith("G$coach-") }
            .map { it.substringAfter("-") }
        return occupiedSeats(train.key, day, coach) + mine
    }

    fun seatsAvailable(train: Train, day: LocalDate): Int =
        (1..COACHES).sumOf { SEAT_CAPACITY / COACHES - unavailableSeats(train, day, it).size }

    val ticketTotal get() = seats.size * (train?.price ?: 0) +
        returnSeats.size * (returnTrain?.price ?: 0)
    val grandTotal get() = ticketTotal + SERVICE_FEE

    fun swap() { val t = from; from = to; to = t }

    fun setPassengerCount(n: Int) { passengers = n.coerceIn(1, 4); seats.clear(); returnSeats.clear() }

    fun chooseTrain(t: Train, returning: Boolean) {
        paymentDeadline = null
        paymentMethod = null
        paymentReference = null
        selectedPromoId = null
        if (returning) {
            returnTrain = t
            returnSeats.clear()
        } else {
            train = t
            seats.clear()
            returnTrain = null
            returnSeats.clear()
        }
    }

    fun toggleSeat(k: SeatKey, returning: Boolean) {
        val selection = if (returning) returnSeats else seats
        if (k in selection) selection.remove(k)
        else if (selection.size < passengers) selection.add(k)
    }

    fun preparePassengers() {
        if (names.size != passengers) {
            names.clear(); ids.clear(); titles.clear(); idTypes.clear()
            repeat(passengers) { names.add(""); ids.add(""); titles.add("Tuan"); idTypes.add("KTP") }
        }
    }

    fun ensurePaymentReference(): String {
        paymentReference?.let { return it }
        val method = paymentMethod.orEmpty()
        val prefix = when {
            method.startsWith("BCA", ignoreCase = true) -> "8808"
            method.startsWith("BRI", ignoreCase = true) -> "8877"
            method.startsWith("BNI", ignoreCase = true) -> "8811"
            method.startsWith("Mandiri", ignoreCase = true) -> "8899"
            method.startsWith("Permata", ignoreCase = true) -> "8858"
            else -> "88"
        }
        val suffix = (1..(16 - prefix.length)).map { ('0'..'9').random() }.joinToString("")
        return ("0000" + (prefix + suffix).drop(4)).also { paymentReference = it }
    }

    fun hold(store: DemoStore): Order? {
        val outbound = train ?: return null
        val method = paymentMethod ?: return null
        val deadline = paymentDeadline ?: return null
        if (System.currentTimeMillis() >= deadline) return null
        if (seats.size != passengers || (roundTrip && returnSeats.size != passengers)) return null
        if (names.size != passengers || names.any { !validName(it) } ||
            ids.size != passengers || ids.any { !validIdentity(it) }) return null
        selectedPromo?.let { if (!PromoCatalog.isEligible(it, this, store)) return null }
        val inbound = if (roundTrip) returnTrain ?: return null else null
        val inboundDay = if (roundTrip) returnDate ?: return null else null

        val previous = order(holdCode)?.takeIf { it.status == OrderStatus.MENUNGGU }
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        var code = previous?.code.orEmpty()
        while (code.isEmpty() || (previous == null && orders.any { it.code == code }))
            code = (1..6).map { chars.random() }.joinToString("")

        val returnSeatText = if (inbound != null) returnSeats.joinToString { it.text } else ""
        val returnDetail = if (inbound != null)
            "${to.code} → ${from.code} · $inboundDay · ${inbound.name} · ${inbound.depart} · $returnSeatText"
        else ""
        val honorific = names.indices.map { i ->
            val prefix = if (titles.getOrNull(i) == "Nyonya") "Ny." else "Tn."
            "$prefix ${names[i].trim()}"
        }
        val order = Order(
            outbound.name, from, to, outbound.kelas, date, outbound.depart,
            seats.joinToString { it.text }, code, payableTotal, OrderStatus.MENUNGGU,
            method, service.label, returnDetail, paymentReference.orEmpty(),
            outbound.arriveLabel, honorific, 0L,
            selectedPromo?.code.orEmpty(), discountAmount,
            outbound.key, inbound?.key.orEmpty(), inboundDay, returnSeatText,
            date.atEpoch(outbound, false),
            if (inbound != null) inboundDay!!.atEpoch(inbound, true) else date.atEpoch(outbound, true),
            deadline, 0, ids.toList(), contactName.trim(), contactPhone, contactEmail.trim()
        )
        if (!replace(store, order)) return null
        holdCode = code
        return order
    }

    fun confirmPayment(store: DemoStore, code: String): Order? {
        val now = System.currentTimeMillis()
        val pending = order(code)?.refreshed(now) ?: return null
        if (pending.status != OrderStatus.MENUNGGU) return null
        val paid = pending.copy(status = OrderStatus.LUNAS, paidAt = now)
        if (!replace(store, paid)) return null
        clearBooking()
        lastOrder = paid
        return paid
    }

    fun cancelOrder(store: DemoStore, code: String): Order? {
        val current = order(code) ?: return null
        val cancelled = when {
            current.status == OrderStatus.MENUNGGU -> current.copy(status = OrderStatus.DIBATALKAN)
            current.canCancel(System.currentTimeMillis()) ->
                current.copy(status = OrderStatus.DIBATALKAN, refundAmount = refundFor(current.total))
            else -> return null
        }
        if (!replace(store, cancelled)) return null
        if (holdCode == code) clearBooking()
        return cancelled
    }
}
