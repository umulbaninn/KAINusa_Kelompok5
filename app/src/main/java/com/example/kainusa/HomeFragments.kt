package com.example.kainusa

import android.app.DatePickerDialog
import android.graphics.drawable.GradientDrawable
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import androidx.core.widget.doAfterTextChanged
import androidx.core.content.ContextCompat
import com.example.kainusa.databinding.FragmentHomeBinding
import com.example.kainusa.databinding.FragmentSearchBinding
import com.example.kainusa.databinding.ItemCategoryBinding
import com.example.kainusa.databinding.ItemPopularBinding
import com.example.kainusa.databinding.ItemRecentBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class HomeFragment : BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {
    override val showNav = true
    override val tabId = R.id.nav_home

    override fun init() {
        val h = LocalTime.now().hour
        b.tvGreeting.text = when {
            h < 11 -> "Selamat pagi,"; h < 15 -> "Selamat siang,"
            h < 18 -> "Selamat sore,"; else -> "Selamat malam,"
        }
        b.tvFrom.text = vm.from.name
        b.tvTo.text = vm.to.name
        b.cardRoute.setOnClickListener { main.open(SearchFragment()) }
        b.btnSearch.setOnClickListener { main.open(SearchFragment()) }
        b.tvName.text = main.store.readProfile().name
        b.avatarProfile.text = b.tvName.text.firstOrNull()?.uppercase() ?: "N"
        b.avatarProfile.contentDescription = "Buka Profil"
        b.avatarProfile.setOnClickListener { main.resetTo(ProfileFragment()) }
        b.notificationButton.setOnClickListener { main.open(NotificationsFragment()) }
        updateNotificationBadge()
        setupLanguageButton()
        renderCategories()

        renderPromoImages()
        b.promoNewUser.setOnClickListener { openPromoDetail("new_user") }
        b.promoMudik.setOnClickListener { openPromoDetail("mudik") }
        b.promoWeekend.setOnClickListener { openPromoDetail("weekend") }

        listOf(
            "Yogyakarta" to R.drawable.city_yogyakarta,
            "Surabaya" to R.drawable.city_surabaya,
            "Malang" to R.drawable.city_malang
        ).forEach { (name, image) ->
            val destination = stations.first { it.city == name }

            val price = schedules(Service.INTERCITY, stations.first(), destination, LocalDate.now().plusDays(1))
                .minOfOrNull { it.price } ?: return@forEach
            val item = ItemPopularBinding.inflate(layoutInflater, b.popularRow, false)
            item.banner.setImageResource(image)
            item.tvName.text = name
            item.tvPrice.text = "mulai ${rupiah(price)}"
            item.root.setOnClickListener {
                vm.selectService(Service.INTERCITY)
                vm.from = stations.first()
                vm.to = destination
                main.open(SearchFragment())
            }
            b.popularRow.addView(item.root)
        }
    }

    override fun onResume() {
        super.onResume()
        if (isAdded && _viewBindingAvailable()) {
            updateNotificationBadge()
            renderPromoImages()
        }
    }

    private fun _viewBindingAvailable(): Boolean = runCatching { b.root }.isSuccess

    private fun renderPromoImages() {
        PromoCatalog.find("new_user")?.let { b.promoNewUser.setImageResource(PromoCatalog.imageFor(it, main.store.language)) }
        PromoCatalog.find("mudik")?.let { b.promoMudik.setImageResource(PromoCatalog.imageFor(it, main.store.language)) }
        PromoCatalog.find("weekend")?.let { b.promoWeekend.setImageResource(PromoCatalog.imageFor(it, main.store.language)) }
    }

    private fun openPromoDetail(promoId: String) {
        main.open(PromoDetailFragment().apply {
            arguments = android.os.Bundle().apply { putString("promo_id", promoId) }
        })
    }

    private fun setupLanguageButton() {
        val english = main.store.language == "en"
        b.ivFlag.setImageResource(if (english) R.drawable.flag_en else R.drawable.flag_id)
        b.tvLanguage.text = if (english) "EN" else "ID"
        b.btnLanguageHome.contentDescription =
            if (english) "Change language to Indonesian" else "Ganti bahasa ke Inggris"
        b.btnLanguageHome.setOnClickListener {
            main.store.language = if (english) "id" else "en"
            main.recreate()
        }
    }

    private fun updateNotificationBadge() {
        val unread = main.store.unreadNotificationCount()
        b.tvNotificationBadge.visibility = if (unread > 0) android.view.View.VISIBLE else android.view.View.GONE
        b.tvNotificationBadge.text = if (unread > 9) "9+" else unread.toString()
    }

    private fun renderCategories() {
        val ctx = requireContext()
        b.catRow.removeAllViews()
        Service.entries.forEach { service ->
            val selected = service == vm.service
            val item = ItemCategoryBinding.inflate(layoutInflater, b.catRow, false)
            item.root.isSelected = selected
            item.box.background = GradientDrawable().apply {
                cornerRadius = ctx.dp(16).toFloat()
                if (selected) setStroke(ctx.dp(2), ContextCompat.getColor(ctx, R.color.navy))
            }
            item.icon.setImageResource(service.logoRes)
            item.label.text = LanguageManager.text(service.label, main.store.language)
            item.label.setTypeface(null, if (selected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
            item.root.setOnClickListener {
                vm.selectService(service)
                b.tvFrom.text = vm.from.name
                b.tvTo.text = vm.to.name
                renderCategories()
            }
            b.catRow.addView(item.root)
        }
        LanguageManager.apply(b.root, main.store.language)
    }
}

class SearchFragment : BaseFragment<FragmentSearchBinding>(FragmentSearchBinding::inflate) {
    private val dateFmt get() = DateTimeFormatter.ofPattern("EEE, d MMM", LanguageManager.dateLocale)

    override fun init() {
        b.header.setup("Cari tiket", "${vm.service.label} · Pilih rute dan tanggal", { main.back() }, service = vm.service)
        b.tripRow.setChips(listOf("Sekali jalan", "Pulang pergi"), if (vm.roundTrip) "Pulang pergi" else "Sekali jalan") {
            vm.roundTrip = it == "Pulang pergi"
            refresh()
        }

        b.rowFrom.setOnClickListener { pickStation("Stasiun asal") { vm.from = it; refresh() } }
        b.rowTo.setOnClickListener { pickStation("Stasiun tujuan") { vm.to = it; refresh() } }
        b.btnSwap.setOnClickListener { vm.swap(); refresh() }

        b.tileDate.setOnClickListener {
            pickDate(vm.date, LocalDate.now()) {
                vm.date = it
                if (vm.returnDate?.isBefore(it) != false) vm.returnDate = null
                refresh()
            }
        }
        b.btnReturnDate.setOnClickListener {
            val earliest = vm.date
            pickDate(vm.returnDate ?: earliest, earliest) { vm.returnDate = it; refresh() }
        }
        b.tilePax.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Jumlah penumpang")
                .setItems(arrayOf("1 orang", "2 orang", "3 orang", "4 orang")) { _, i ->
                    vm.setPassengerCount(i + 1); refresh()
                }.show()
        }
        b.classRow.setChips(listOf("Semua", "Ekonomi", "Bisnis", "Eksekutif"), vm.kelas) { vm.kelas = it }
        renderRecent()
        b.btnSearch.setOnClickListener {
            val error = when {
                vm.from == vm.to -> "Pilih stasiun asal dan tujuan yang berbeda"
                vm.date.isBefore(LocalDate.now()) -> "Tanggal berangkat sudah lewat"
                vm.passengers !in 1..4 -> "Pilih 1 sampai 4 penumpang"
                vm.kelas !in listOf("Semua", "Ekonomi", "Bisnis", "Eksekutif") -> "Pilih kelas perjalanan"
                vm.roundTrip && vm.returnDate?.isBefore(vm.date) != false -> "Pilih tanggal pulang"
                else -> null
            }
            if (error != null) toast(error)
            else {
                vm.clearBooking()
                main.store.addRecentSearch(RecentSearch(vm.from, vm.to, vm.date))
                main.open(ResultsFragment())
            }
        }
        refresh()
    }

    private fun refresh() {
        b.tvFrom.text = vm.from.label
        b.tvTo.text = vm.to.label
        b.tvDate.text = vm.date.format(dateFmt)
        b.tvPax.text = "${vm.passengers} orang"
        b.btnReturnDate.visibility = if (vm.roundTrip) android.view.View.VISIBLE else android.view.View.GONE
        b.btnReturnDate.text = vm.returnDate?.let { "Pulang: ${it.format(dateFmt)}" } ?: "Pilih tanggal pulang"
        LanguageManager.apply(b.root, main.store.language)
    }

    private fun pickDate(current: LocalDate, minimum: LocalDate, onPick: (LocalDate) -> Unit) {
        val date = maxOf(current, minimum)
        DatePickerDialog(requireContext(), { _, y, m, d -> onPick(LocalDate.of(y, m + 1, d)) },
            date.year, date.monthValue - 1, date.dayOfMonth).apply {
            datePicker.minDate = minimum.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
            show()
        }
    }

    private fun renderRecent() {
        val recent = main.store.readRecentSearches().filter {
            it.from in vm.service.options && it.to in vm.service.options
        }
        b.tvRecentTitle.visibility = if (recent.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
        b.recentList.removeAllViews()
        recent.forEach { search ->
            val item = ItemRecentBinding.inflate(layoutInflater, b.recentList, false)
            val date = maxOf(search.date, LocalDate.now())
            item.tvRecent.text = "${search.from.name} → ${search.to.name} · ${date.format(dateFmt)}"
            item.root.setOnClickListener {
                vm.from = search.from
                vm.to = search.to
                vm.date = date
                if (vm.returnDate?.isBefore(date) != false) vm.returnDate = null
                refresh()
            }
            b.recentList.addView(item.root)
        }
    }

    private fun pickStation(title: String, onPick: (Station) -> Unit) {
        val ctx = requireContext()
        val language = main.store.language
        val search = EditText(ctx).apply {
            hint = LanguageManager.text("Cari nama, kode, atau kota", language)
            setSingleLine()
        }
        val list = ListView(ctx)
        var shown = vm.service.options
        fun filter(query: String) {
            shown = vm.service.options.filter {
                it.name.contains(query, true) || it.code.contains(query, true) || it.city.contains(query, true)
            }
            list.adapter = ArrayAdapter(ctx, android.R.layout.simple_list_item_1, shown.map { it.label })
        }
        filter("")
        search.doAfterTextChanged { filter(it.toString().trim()) }
        val content = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(ctx.dp(20), ctx.dp(8), ctx.dp(20), 0)
            addView(search)
            addView(list, LinearLayout.LayoutParams(-1, ctx.dp(320)))
        }
        val dialog = MaterialAlertDialogBuilder(ctx)
            .setTitle(LanguageManager.text(title, language))
            .setView(content)
            .setNegativeButton(LanguageManager.text("Tutup", language), null)
            .show()
        list.setOnItemClickListener { _, _, position, _ ->
            onPick(shown[position])
            dialog.dismiss()
        }
    }
}
