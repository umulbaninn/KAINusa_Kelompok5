package com.example.kainusa

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.time.LocalDate

data class AccountProfile(val name: String, val phone: String, val birthDate: String = "", val nik: String = "")
data class SavedPassenger(val title: String, val name: String, val idType: String, val id: String)
data class RecentSearch(val from: Station, val to: Station, val date: LocalDate)

class DemoStore(context: Context) {
    private val prefs = context.getSharedPreferences("kainusa_demo", Context.MODE_PRIVATE)
    val email: String? get() = prefs.getString("session", null)

    fun signIn(email: String) {
        prefs.edit().putString("session", email).apply()
    }

    fun signOut() {
        prefs.edit().remove("session").apply()
    }

    fun nikUsed(nik: String, exceptEmail: String? = null): Boolean =
        nik.isNotBlank() && prefs.all.any { (key, value) ->
            key.startsWith("profile-nik:") && value == nik &&
                key.removePrefix("profile-nik:") != exceptEmail
        }

    fun emailExists(email: String): Boolean =
        email == DEMO_EMAIL || prefs.contains("account:$email")

    fun register(
        email: String,
        password: String,
        name: String = email.substringBefore("@"),
        phone: String,
        birthDate: String,
        nik: String = ""
    ): Boolean {
        if (emailExists(email)) return false
        return prefs.edit()
            .putString("account:$email", fingerprint(email, password))
            .putString("profile-name:$email", name.trim())
            .putString("profile-phone:$email", phone.trim())
            .putString("profile-birth:$email", birthDate)
            .putString("profile-nik:$email", nik.trim())
            .commit()
    }

    fun matches(email: String, password: String): Boolean =
        if (email == DEMO_EMAIL) password == "kainusa123"
        else prefs.getString("account:$email", null) == fingerprint(email, password)

    private fun fingerprint(email: String, password: String): String =
        MessageDigest.getInstance("SHA-256").digest("$email:$password".toByteArray())
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }

    fun readProfile(): AccountProfile {
        val owner = email ?: return AccountProfile("Nama Pengguna", "")
        val defaultName = if (owner == DEMO_EMAIL) "Pengguna Demo" else owner.substringBefore("@")
        return AccountProfile(
            prefs.getString("profile-name:$owner", defaultName) ?: defaultName,
            prefs.getString("profile-phone:$owner", "") ?: "",
            prefs.getString("profile-birth:$owner", "") ?: "",
            prefs.getString("profile-nik:$owner", "") ?: ""
        )
    }

    fun saveProfile(profile: AccountProfile): Boolean {
        val owner = email ?: return false
        return prefs.edit()
            .putString("profile-name:$owner", profile.name)
            .putString("profile-phone:$owner", profile.phone)
            .putString("profile-birth:$owner", profile.birthDate)
            .putString("profile-nik:$owner", profile.nik)
            .commit()
    }

    fun changePassword(currentPassword: String, newPassword: String): Boolean {
        val owner = email ?: return false
        if (owner == DEMO_EMAIL || !matches(owner, currentPassword) || newPassword.length < 6) return false
        return prefs.edit().putString("account:$owner", fingerprint(owner, newPassword)).commit()
    }

    fun readSavedPaymentMethods(): Set<String> {
        val owner = email ?: return emptySet()
        return prefs.getStringSet("saved-methods:$owner", emptySet())?.toSet() ?: emptySet()
    }

    fun savePaymentMethods(methods: Set<String>): Boolean {
        val owner = email ?: return false
        return prefs.edit().putStringSet("saved-methods:$owner", methods.toSet()).commit()
    }

    var language: String
        get() = prefs.getString("language", "id") ?: "id"
        set(value) { prefs.edit().putString("language", if (value == "en") "en" else "id").apply() }

    fun readReadNotificationIds(): Set<String> {
        val owner = email ?: return emptySet()
        return prefs.getStringSet("read-notifications:$owner", emptySet())?.toSet() ?: emptySet()
    }

    fun markNotificationRead(notificationId: String): Boolean {
        val owner = email ?: return false
        val updated = readReadNotificationIds().toMutableSet().apply { add(notificationId) }
        return prefs.edit().putStringSet("read-notifications:$owner", updated).commit()
    }

    fun markAllNotificationsRead(): Boolean {
        val owner = email ?: return false
        val allIds = NotificationCatalog.items.map { it.id }.toSet()
        return prefs.edit().putStringSet("read-notifications:$owner", allIds).commit()
    }

    fun unreadNotificationCount(): Int =
        (NotificationCatalog.items.map { it.id }.toSet() - readReadNotificationIds()).size

    private fun station(name: String, code: String) =
        stations.firstOrNull { it.code == code } ?: Station(name, code)

    fun readOrders(): List<Order> {
        val owner = email ?: return emptyList()
        val saved = JSONArray(prefs.getString("orders:$owner", "[]"))
        return List(saved.length()) { index ->
            val item = saved.getJSONObject(index)
            Order(
                item.getString("train"), station(item.getString("from"), item.getString("fromCode")),
                station(item.getString("to"), item.getString("toCode")), item.getString("class"),
                LocalDate.parse(item.getString("date")), item.getString("depart"), item.getString("seats"),
                item.getString("code"), item.getInt("total"), OrderStatus.valueOf(item.getString("status")),
                item.optString("method"), item.optString("service"), item.optString("return"),
                item.optString("paymentReference"), item.optString("arrival"),
                item.optJSONArray("passengerNames")?.let { names ->
                    List(names.length()) { nameIndex -> names.optString(nameIndex) }
                } ?: emptyList(),
                item.optLong("paidAt", 0L),
                item.optString("promoCode"),
                item.optInt("discountAmount", 0),
                item.optString("trainKey"), item.optString("returnTrainKey"),
                item.optString("returnDate").takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) },
                item.optString("returnSeats"),
                item.optLong("departsAt", 0L), item.optLong("endsAt", 0L),
                item.optLong("payDeadline", 0L), item.optInt("refundAmount", 0),
                item.optJSONArray("passengerIds")?.let { ids ->
                    List(ids.length()) { idIndex -> ids.optString(idIndex) }
                } ?: emptyList(),
                item.optString("contactName"), item.optString("contactPhone"), item.optString("contactEmail")
            )
        }.map { order ->

            if (order.departsAt > 0L) order else {
                val departs = runCatching { order.date.atTime(java.time.LocalTime.parse(order.depart)) }
                    .getOrDefault(order.date.atStartOfDay())
                    .atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                order.copy(departsAt = departs, endsAt = departs + 12 * 60 * 60 * 1000L)
            }
        }
    }

    fun saveOrders(orders: List<Order>): Boolean {
        val owner = email ?: return false
        val data = JSONArray()
        orders.forEach { o ->
            data.put(JSONObject().apply {
                put("train", o.trainName)
                put("from", o.from.name)
                put("fromCode", o.from.code)
                put("to", o.to.name)
                put("toCode", o.to.code)
                put("class", o.kelas)
                put("date", o.date.toString())
                put("depart", o.depart)
                put("seats", o.seats)
                put("code", o.code)
                put("total", o.total)
                put("status", o.status.name)
                put("method", o.method)
                put("service", o.service)
                put("return", o.returnDetail)
                put("paymentReference", o.paymentReference)
                put("arrival", o.arrival)
                put("passengerNames", JSONArray(o.passengerNames))
                put("paidAt", o.paidAt)
                put("promoCode", o.promoCode)
                put("discountAmount", o.discountAmount)
                put("trainKey", o.trainKey)
                put("returnTrainKey", o.returnTrainKey)
                put("returnDate", o.returnDate?.toString().orEmpty())
                put("returnSeats", o.returnSeats)
                put("departsAt", o.departsAt)
                put("endsAt", o.endsAt)
                put("payDeadline", o.payDeadline)
                put("refundAmount", o.refundAmount)
                put("passengerIds", JSONArray(o.passengerIds))
                put("contactName", o.contactName)
                put("contactPhone", o.contactPhone)
                put("contactEmail", o.contactEmail)
            })
        }
        return prefs.edit().putString("orders:$owner", data.toString()).commit()
    }

    fun seedDemoOrders() {
        if (email != DEMO_EMAIL || prefs.getBoolean("demo-seeded", false)) return
        fun sample(code: String, daysFromNow: Long, status: OrderStatus): Order {
            val date = LocalDate.now().plusDays(daysFromNow)
            val departs = date.atTime(8, 0).atZone(java.time.ZoneId.systemDefault())
                .toInstant().toEpochMilli()
            return Order(
                "Argo Parahyangan", stations[0], stations[1], "Eksekutif", date, "08:00",
                "G1-4A, G1-4B", code, 307500, status, "BCA Virtual Account", Service.INTERCITY.label,
                arrival = "11:00", passengerNames = listOf("Tn. Budi Santoso", "Ny. Sari Dewi"),
                paidAt = System.currentTimeMillis(), trainKey = "KA 31/Eksekutif/08:00",
                departsAt = departs, endsAt = departs + 3 * 60 * 60 * 1000L
            )
        }
        val samples = listOf(sample("7K2M9Q", 7, OrderStatus.LUNAS), sample("9B4T6H", -20, OrderStatus.SELESAI))
        if (saveOrders(samples + readOrders().filterNot { o -> samples.any { it.code == o.code } }))
            prefs.edit().putBoolean("demo-seeded", true).apply()
    }

    fun readSavedPassengers(): List<SavedPassenger> {
        val owner = email ?: return emptyList()
        val saved = JSONArray(prefs.getString("passengers:$owner", "[]"))
        return List(saved.length()) { i ->
            val item = saved.getJSONObject(i)
            SavedPassenger(item.getString("title"), item.getString("name"),
                item.getString("idType"), item.getString("id"))
        }
    }

    fun savePassengers(passengers: List<SavedPassenger>) {
        val owner = email ?: return
        val merged = (passengers + readSavedPassengers()).distinctBy { it.id }.take(10)
        val data = JSONArray()
        merged.forEach { p ->
            data.put(JSONObject().put("title", p.title).put("name", p.name)
                .put("idType", p.idType).put("id", p.id))
        }
        prefs.edit().putString("passengers:$owner", data.toString()).apply()
    }

    fun readRecentSearches(): List<RecentSearch> {
        val owner = email ?: return emptyList()
        return prefs.getString("recent:$owner", "").orEmpty().split(";").mapNotNull { row ->
            val parts = row.split(",")
            if (parts.size != 3) return@mapNotNull null
            val from = stations.firstOrNull { it.code == parts[0] } ?: return@mapNotNull null
            val to = stations.firstOrNull { it.code == parts[1] } ?: return@mapNotNull null
            val date = runCatching { LocalDate.parse(parts[2]) }.getOrNull() ?: return@mapNotNull null
            RecentSearch(from, to, date)
        }
    }

    fun addRecentSearch(search: RecentSearch) {
        val owner = email ?: return
        val list = (listOf(search) + readRecentSearches())
            .distinctBy { it.from.code to it.to.code }.take(3)
        prefs.edit().putString("recent:$owner",
            list.joinToString(";") { "${it.from.code},${it.to.code},${it.date}" }).apply()
    }

    fun resetPassword(email: String, phone: String, birthDate: String, newPassword: String): Boolean {
        if (email == DEMO_EMAIL || !prefs.contains("account:$email") || newPassword.length < 6) return false
        if (prefs.getString("profile-phone:$email", "") != phone ||
            prefs.getString("profile-birth:$email", "") != birthDate) return false
        return prefs.edit().putString("account:$email", fingerprint(email, newPassword)).commit()
    }

    companion object {
        const val DEMO_EMAIL = "demo@kainusa.test"
    }
}
