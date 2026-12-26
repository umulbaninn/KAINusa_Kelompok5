package com.example.kainusa

import java.time.LocalDate

const val SERVICE_FEE = 7500
const val PAYMENT_WINDOW_MS = 15 * 60 * 1000L

const val CANCEL_CUTOFF_MS = 30 * 60 * 1000L
const val CANCEL_FEE_PERCENT = 25

enum class OrderStatus(val label: String) {
    LUNAS("Lunas"), MENUNGGU("Menunggu bayar"), SELESAI("Selesai"),
    DIBATALKAN("Dibatalkan"), KEDALUWARSA("Kedaluwarsa")
}

data class SeatKey(val coach: Int, val label: String) {
    val text get() = "G$coach-$label"
}

data class Order(
    val trainName: String, val from: Station, val to: Station, val kelas: String,
    val date: LocalDate, val depart: String, val seats: String, val code: String,
    val total: Int, val status: OrderStatus,
    val method: String = "", val service: String = "", val returnDetail: String = "",
    val paymentReference: String = "", val arrival: String = "",
    val passengerNames: List<String> = emptyList(), val paidAt: Long = 0L,
    val promoCode: String = "", val discountAmount: Int = 0,
    val trainKey: String = "", val returnTrainKey: String = "",
    val returnDate: LocalDate? = null, val returnSeats: String = "",

    val departsAt: Long = 0L, val endsAt: Long = 0L,
    val payDeadline: Long = 0L, val refundAmount: Int = 0,
    val passengerIds: List<String> = emptyList(),
    val contactName: String = "", val contactPhone: String = "", val contactEmail: String = ""
) {

    fun heldSeats(key: String, day: LocalDate): List<String> {
        if (status != OrderStatus.MENUNGGU && status != OrderStatus.LUNAS) return emptyList()
        val result = mutableListOf<String>()
        if (trainKey == key && date == day) result += seats.split(",").map { it.trim() }
        if (returnTrainKey == key && returnDate == day) result += returnSeats.split(",").map { it.trim() }
        return result.filter { it.isNotEmpty() }
    }
}

fun Order.refreshed(now: Long): Order = when {
    status == OrderStatus.MENUNGGU && now >= payDeadline -> copy(status = OrderStatus.KEDALUWARSA)
    status == OrderStatus.LUNAS && endsAt in 1..now -> copy(status = OrderStatus.SELESAI)
    else -> this
}

fun Order.canCancel(now: Long): Boolean =
    status == OrderStatus.LUNAS && departsAt - now >= CANCEL_CUTOFF_MS

fun refundFor(total: Int): Int = (total - SERVICE_FEE).coerceAtLeast(0) * (100 - CANCEL_FEE_PERCENT) / 100

fun validNik(value: String) = value.length == 16 && value.all { it in '0'..'9' }
fun validPassport(value: String) = value.length in 6..9 && value.all { it.isLetterOrDigit() } &&
    value.any { it.isDigit() }
fun validIdentity(value: String) = validNik(value) || validPassport(value)
fun validName(value: String) = value.trim().length >= 3 &&
    value.all { it.isLetter() || it in " .,'-" }
