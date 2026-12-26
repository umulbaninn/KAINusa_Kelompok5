package com.example.kainusa

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.random.Random

data class Station(val name: String, val code: String, val city: String = name) {
    val label get() = "$name ($code)"
}

data class Train(
    val name: String, val kelas: String, val depart: String, val arrive: String,
    val duration: String, val seatsLeft: Int, val price: Int,
    val number: String = "", val dayOffset: Int = 0, val run: String = ""
) {

    val key get() = "$number/$kelas/${run.ifEmpty { depart }}"
    val arriveLabel get() = if (dayOffset > 0) "$arrive (+$dayOffset)" else arrive
    val durationMinutes: Int
        get() {
            val start = LocalTime.parse(depart)
            val end = LocalTime.parse(arrive)
            return (end.toSecondOfDay() - start.toSecondOfDay()) / 60 + dayOffset * 24 * 60
        }

    fun departsAt(date: LocalDate): LocalDateTime = date.atTime(LocalTime.parse(depart))
    fun arrivesAt(date: LocalDate): LocalDateTime = departsAt(date).plusMinutes(durationMinutes.toLong())
}

val stations = listOf(

    Station("Bandung", "BD"), Station("Gambir", "GMR", "Jakarta"),
    Station("Yogyakarta", "YK"), Station("Surabaya Gubeng", "SGU", "Surabaya"),
    Station("Malang", "ML"), Station("Semarang Tawang", "SMT", "Semarang"),
    Station("Cirebon", "CN"), Station("Purwokerto", "PWT"),
    Station("Solo Balapan", "SLO", "Solo"), Station("Madiun", "MN"),

    Station("Padalarang", "PDL"), Station("Cicalengka", "CCL"),
    Station("Manggarai", "MRI", "Jakarta"), Station("Bogor", "BOO"),
    Station("Dukuh Atas", "DKA", "Jakarta"), Station("Harjamukti", "HJM", "Depok"),
    Station("BNI City", "BNC", "Jakarta"), Station("Soekarno-Hatta", "SHIA", "Tangerang")
)

enum class Service(val label: String, val origin: String, val destination: String) {
    INTERCITY("Antar Kota", "BD", "GMR"),
    LOCAL("Lokal", "PDL", "CCL"),
    COMMUTER("Komuter", "MRI", "BOO"),
    LRT("LRT", "DKA", "HJM"),
    AIRPORT("Bandara", "BNC", "SHIA");

    val options: List<Station>
        get() = if (this == INTERCITY) stations.take(10)
        else listOf(stations.first { it.code == origin }, stations.first { it.code == destination })
}

private data class Stop(val code: String, val minute: Int, val km: Int)

private data class Fare(val kelas: String, val price: Int)

private data class Line(
    val number: String, val name: String, val departures: List<String>,
    val stops: List<Stop>, val fares: List<Fare>
)

private fun stop(code: String, minute: Int, km: Int) = Stop(code, minute, km)

private val bandungJakarta = listOf(stop("BD", 0, 0), stop("GMR", 180, 150))

private val bandungSurabaya = listOf(
    stop("BD", 0, 0), stop("YK", 420, 390), stop("SLO", 475, 450),
    stop("MN", 550, 545), stop("SGU", 690, 700)
)

private val jakartaSolo = listOf(
    stop("GMR", 0, 0), stop("CN", 165, 220), stop("PWT", 285, 345),
    stop("YK", 420, 515), stop("SLO", 480, 575)
)

private val intercityLines = listOf(
    Line("KA 31", "Argo Parahyangan", listOf("05:00", "08:00", "18:30"), bandungJakarta,
        listOf(Fare("Eksekutif", 150_000))),
    Line("KA 35", "Argo Parahyangan", listOf("13:30", "20:15"), bandungJakarta,
        listOf(Fare("Ekonomi premium", 120_000))),
    Line("KA 217", "Serayu", listOf("09:15", "17:10"),
        listOf(stop("BD", 0, 0), stop("GMR", 230, 175)), listOf(Fare("Ekonomi", 80_000))),
    Line("KA 63", "Turangga", listOf("08:10", "19:20"), bandungSurabaya,
        listOf(Fare("Eksekutif", 480_000), Fare("Bisnis", 360_000))),
    Line("KA 105", "Mutiara Selatan", listOf("06:45", "21:05"), bandungSurabaya,
        listOf(Fare("Bisnis", 340_000), Fare("Ekonomi premium", 290_000))),
    Line("KA 69", "Malabar", listOf("07:05", "17:35"),
        listOf(stop("BD", 0, 0), stop("YK", 430, 390), stop("SLO", 490, 450),
            stop("MN", 570, 545), stop("ML", 850, 740)),
        listOf(Fare("Eksekutif", 450_000), Fare("Bisnis", 330_000), Fare("Ekonomi", 250_000))),
    Line("KA 131", "Harina", listOf("20:40"),
        listOf(stop("BD", 0, 0), stop("CN", 210, 215), stop("SMT", 410, 445), stop("SGU", 650, 725)),
        listOf(Fare("Eksekutif", 430_000), Fare("Bisnis", 320_000))),
    Line("KA 1", "Argo Bromo Anggrek", listOf("08:20", "20:30"),
        listOf(stop("GMR", 0, 0), stop("CN", 160, 220), stop("SMT", 300, 445), stop("SGU", 490, 725)),
        listOf(Fare("Eksekutif", 590_000))),
    Line("KA 7", "Argo Lawu", listOf("08:45", "20:45"), jakartaSolo,
        listOf(Fare("Eksekutif", 520_000))),
    Line("KA 137", "Fajar Utama", listOf("05:50", "15:10"), jakartaSolo,
        listOf(Fare("Eksekutif", 380_000), Fare("Ekonomi premium", 260_000)))
)

private fun every(minutes: Int, first: String, last: String): List<String> {
    val result = mutableListOf<String>()
    var t = LocalTime.parse(first)
    val end = LocalTime.parse(last)
    while (!t.isAfter(end)) {
        result.add(t.toString())
        t = t.plusMinutes(minutes.toLong())
    }
    return result
}

private val urbanLines = mapOf(
    Service.LOCAL to Line("LK 401", "Lokal Bandung Raya", every(90, "05:15", "20:15"),
        listOf(stop("PDL", 0, 0), stop("CCL", 85, 42)), listOf(Fare("Ekonomi", 5_000))),
    Service.COMMUTER to Line("KRL", "Commuter Line Bogor", every(30, "05:00", "22:00"),
        listOf(stop("MRI", 0, 0), stop("BOO", 65, 45)), listOf(Fare("Ekonomi", 6_000))),
    Service.LRT to Line("LRT", "LRT Jabodebek", every(30, "05:20", "22:20"),
        listOf(stop("DKA", 0, 0), stop("HJM", 50, 25)), listOf(Fare("Ekonomi", 15_000))),
    Service.AIRPORT to Line("KAB", "KA Bandara", every(60, "05:10", "21:10"),
        listOf(stop("BNC", 0, 0), stop("SHIA", 50, 36)), listOf(Fare("Ekonomi", 70_000)))
)

const val COACHES = 3
const val SEAT_ROWS = 6

fun seatExists(label: String) = label != "1D" && label != "6A"

val seatLabels = (1..SEAT_ROWS).flatMap { row -> listOf("A", "B", "C", "D").map { "$row$it" } }
    .filter(::seatExists)

val SEAT_CAPACITY = seatLabels.size * COACHES

fun occupiedSeats(trainKey: String, date: LocalDate, coach: Int): Set<String> {
    val random = Random("$trainKey|$date|$coach".hashCode())

    val ratio = if (random.nextInt(8) == 0) 0.95 else 0.15 + random.nextDouble() * 0.4
    return seatLabels.shuffled(random).take((seatLabels.size * ratio).toInt()).toSet()
}

private fun durationText(minutes: Int): String = when {
    minutes < 60 -> "${minutes}m"
    else -> "${minutes / 60}j ${minutes % 60}m"
}

private fun segmentPrice(full: Int, km: Int, totalKm: Int, date: LocalDate): Int {
    val ratio = maxOf(0.4, km.toDouble() / totalKm)
    val weekend = date.dayOfWeek == DayOfWeek.FRIDAY || date.dayOfWeek == DayOfWeek.SUNDAY
    val surcharge = if (weekend && full >= 50_000) 1.1 else 1.0
    val raw = (full * ratio * surcharge).toInt()
    return if (full < 50_000) raw else (raw + 2_500) / 5_000 * 5_000
}

private fun Line.run(from: Station, to: Station, date: LocalDate): List<Train> {
    val a = stops.indexOfFirst { it.code == from.code }
    val b = stops.indexOfFirst { it.code == to.code }
    if (a < 0 || b < 0 || a == b) return emptyList()
    val reverse = a > b
    val total = stops.last()
    fun minuteOf(index: Int) = if (reverse) total.minute - stops[index].minute else stops[index].minute
    val minutes = minuteOf(b) - minuteOf(a)
    val km = kotlin.math.abs(stops[b].km - stops[a].km)
    val trainNumber = if (reverse) "$number-R" else number

    return departures.flatMap { departure ->
        val start = LocalTime.parse(departure).toSecondOfDay() / 60 + minuteOf(a)

        val depart = LocalTime.ofSecondOfDay((start % 1440) * 60L)
        val arriveMinute = start % 1440 + minutes
        val arrive = LocalTime.ofSecondOfDay((arriveMinute % 1440) * 60L)
        fares.map { fare ->
            Train(
                name, fare.kelas, depart.toString(), arrive.toString(), durationText(minutes), 0,
                segmentPrice(fare.price, km, total.km, date), trainNumber, arriveMinute / 1440, departure
            )
        }
    }
}

fun schedules(
    service: Service, from: Station, to: Station, date: LocalDate,
    now: LocalDateTime = LocalDateTime.now()
): List<Train> {
    if (from == to || date.isBefore(now.toLocalDate())) return emptyList()
    val lines = if (service == Service.INTERCITY) intercityLines else listOfNotNull(urbanLines[service])
    return lines.flatMap { it.run(from, to, date) }
        .filter { it.departsAt(date).isAfter(now) }
        .map { train ->
            val taken = (1..COACHES).sumOf { occupiedSeats(train.key, date, it).size }
            train.copy(seatsLeft = SEAT_CAPACITY - taken)
        }
        .sortedWith(compareBy<Train> { it.depart }.thenByDescending { it.price })
}
