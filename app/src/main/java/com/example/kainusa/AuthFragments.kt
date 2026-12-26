package com.example.kainusa

import android.app.DatePickerDialog
import android.content.DialogInterface
import android.view.View
import android.widget.LinearLayout
import android.widget.EditText
import android.text.InputFilter
import android.text.InputType
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.kainusa.databinding.DialogEditProfileBinding
import com.example.kainusa.databinding.DialogChangePasswordBinding
import com.example.kainusa.databinding.FragmentLoginBinding
import com.example.kainusa.databinding.FragmentProfileBinding
import com.example.kainusa.databinding.FragmentSplashBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class SplashFragment : BaseFragment<FragmentSplashBinding>(FragmentSplashBinding::inflate) {
    private val pages = listOf(
        OnboardingPage(
            R.drawable.ic_train,
            "Jelajah Nusantara",
            "Temukan perjalanan kereta dan jelajahi berbagai kota di Indonesia bersama KAInusa."
        ),
        OnboardingPage(
            R.drawable.ic_ticket,
            "Pilih Perjalananmu",
            "Tentukan stasiun asal, tujuan, tanggal, kelas, dan kursi sesuai kebutuhanmu."
        ),
        OnboardingPage(
            R.drawable.ic_location,
            "Tiket dalam Genggaman",
            "Pesan perjalanan dengan mudah dan simpan informasi tiketmu dalam satu aplikasi."
        )
    )

    private val pageCallback = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            updatePageControls(position)
        }
    }

    override fun init() {
        b.pager.adapter = OnboardingAdapter(pages)
        b.pager.isUserInputEnabled = true
        b.pager.registerOnPageChangeCallback(pageCallback)
        renderDots(0)

        b.btnSkip.setOnClickListener { finishOnboarding() }
        b.btnNext.setOnClickListener {
            val current = b.pager.currentItem
            if (current < pages.lastIndex) {
                b.pager.setCurrentItem(current + 1, true)
            } else {
                finishOnboarding()
            }
        }
    }

    private fun updatePageControls(position: Int) {
        renderDots(position)
        b.btnNext.text = if (position == pages.lastIndex) "Mulai Sekarang" else "Lanjut"
        b.btnSkip.visibility = if (position == pages.lastIndex) View.INVISIBLE else View.VISIBLE
        LanguageManager.apply(b.root, main.store.language)
    }

    private fun renderDots(selectedPosition: Int) {
        b.layoutDots.removeAllViews()
        pages.indices.forEach { index ->
            val dot = View(requireContext()).apply {
                setBackgroundResource(
                    if (index == selectedPosition) R.drawable.bg_pill else R.drawable.bg_circle
                )
                backgroundTintList = ContextCompat.getColorStateList(
                    requireContext(),
                    if (index == selectedPosition) R.color.orange else R.color.white_40
                )
                contentDescription = "Halaman ${index + 1} dari ${pages.size}"
            }
            val width = if (index == selectedPosition) 26 else 8
            b.layoutDots.addView(dot, LinearLayout.LayoutParams(
                requireContext().dp(width), requireContext().dp(8)
            ).apply {
                marginStart = requireContext().dp(4)
                marginEnd = requireContext().dp(4)
            })
        }
    }

    private fun finishOnboarding() {
        if (isAdded && !parentFragmentManager.isStateSaved) {

            main.resetTo(LoginFragment())
        }
    }

    override fun onDestroyView() {
        b.pager.unregisterOnPageChangeCallback(pageCallback)
        super.onDestroyView()
    }
}

class LoginFragment : BaseFragment<FragmentLoginBinding>(FragmentLoginBinding::inflate) {
    private var registering = false
    private var selectedBirthDateIso = ""

    override fun init() {
        b.logo.text = logo()
        b.etBirthDate.setOnClickListener { showBirthDatePicker() }
        setMode(false)
        b.btnRegister.setOnClickListener { setMode(!registering) }
        b.btnForgot.setOnClickListener { resetPassword() }
    }

    private fun resetPassword() {
        val ctx = requireContext()
        val language = main.store.language
        fun field(hintText: String, type: Int) = EditText(ctx).apply {
            hint = LanguageManager.text(hintText, language)
            inputType = type
        }
        val email = field("Email akun", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        email.setText(b.etEmail.text)
        val phone = field("Nomor HP saat mendaftar", InputType.TYPE_CLASS_PHONE)
        var birth = ""
        val birthField = field("Tanggal lahir", InputType.TYPE_NULL).apply { isFocusable = false }
        birthField.setOnClickListener {
            DatePickerDialog(ctx, { _, y, m, d ->
                birth = LocalDate.of(y, m + 1, d).toString()
                birthField.setText(birth)
            }, 2000, 0, 1).apply { datePicker.maxDate = System.currentTimeMillis(); show() }
        }
        val password = field("Kata sandi baru", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        val form = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(ctx.dp(24), ctx.dp(8), ctx.dp(24), 0)
            listOf(email, phone, birthField, password).forEach { addView(it) }
        }
        val dialog = MaterialAlertDialogBuilder(ctx)
            .setTitle(LanguageManager.text("Atur ulang kata sandi", language))
            .setView(form)
            .setNegativeButton(LanguageManager.text("Batal", language), null)
            .setPositiveButton(LanguageManager.text("Simpan", language), null)
            .show()
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val address = email.text.toString().trim().lowercase(Locale.ROOT)
            val number = phone.text.toString().trim().filterNot { it in " -()" }
            if (password.text.length < 6) {
                password.error = LanguageManager.text("Kata sandi minimal 6 karakter", language)
            } else if (main.store.resetPassword(address, number, birth, password.text.toString())) {
                dialog.dismiss()
                toast("Kata sandi berhasil diubah")
            } else toast("Data tidak cocok dengan akun terdaftar")
        }
    }

    private fun setMode(register: Boolean) {
        registering = register
        b.tvAuthTitle.text = if (register) "Buat akun KAInusa" else "Masuk"
        b.btnLogin.text = if (register) "Daftar" else "Masuk"
        b.btnRegister.text = if (register) "Sudah punya akun? Masuk" else "Belum punya akun? Daftar sekarang"
        b.btnForgot.visibility = if (register) View.GONE else View.VISIBLE
        b.tvNameLabel.visibility = if (register) View.VISIBLE else View.GONE
        b.etName.visibility = if (register) View.VISIBLE else View.GONE
        b.tvNikLabel.visibility = if (register) View.VISIBLE else View.GONE
        b.etNik.visibility = if (register) View.VISIBLE else View.GONE
        b.tvPhoneLabel.visibility = if (register) View.VISIBLE else View.GONE
        b.etPhone.visibility = if (register) View.VISIBLE else View.GONE
        b.tvBirthDateLabel.visibility = if (register) View.VISIBLE else View.GONE
        b.etBirthDate.visibility = if (register) View.VISIBLE else View.GONE
        b.tvConfirmPassLabel.visibility = if (register) View.VISIBLE else View.GONE
        b.etConfirmPass.visibility = if (register) View.VISIBLE else View.GONE
        b.etEmail.error = null
        b.etPass.error = null
        b.etName.error = null
        b.etPhone.error = null
        b.etNik.error = null
        b.etBirthDate.error = null
        b.etConfirmPass.error = null
        b.btnLogin.setOnClickListener { submit(registering) }
        LanguageManager.apply(b.root, main.store.language)
    }

    private fun showBirthDatePicker() {
        val initial = selectedBirthDateIso.takeIf { it.isNotBlank() }
            ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: LocalDate.of(2000, 1, 1)
        DatePickerDialog(requireContext(), { _, year, month, day ->
            val date = LocalDate.of(year, month + 1, day)
            selectedBirthDateIso = date.toString()
            b.etBirthDate.setText(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault())))
            b.etBirthDate.error = null
        }, initial.year, initial.monthValue - 1, initial.dayOfMonth).apply {
            datePicker.maxDate = System.currentTimeMillis()
            show()
        }
    }

    private fun submit(register: Boolean) {
        val name = b.etName.text.toString().trim()
        val email = b.etEmail.text.toString().trim().lowercase(Locale.ROOT)
        val phone = b.etPhone.text.toString().trim().filterNot { it in " -()" }
        val password = b.etPass.text.toString()
        val confirmPassword = b.etConfirmPass.text.toString()
        val nik = b.etNik.text.toString().trim()

        b.etName.error = null
        b.etEmail.error = null
        b.etPass.error = null
        b.etPhone.error = null
        b.etBirthDate.error = null
        b.etConfirmPass.error = null

        if (register) {
            when {
                name.isBlank() -> { b.etName.error = "Nama lengkap wajib diisi"; return }
                email.isBlank() -> { b.etEmail.error = "Email wajib diisi"; return }
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> { b.etEmail.error = "Format email tidak valid"; return }
                phone.isBlank() -> { b.etPhone.error = "Nomor HP wajib diisi"; return }
                !PHONE_PATTERN.matches(phone) -> { b.etPhone.error = "Gunakan 8–15 digit, boleh diawali +"; return }
                nik.isBlank() -> { b.etNik.error = "Nomor KTP wajib diisi"; return }
                !validNik(nik) -> { b.etNik.error = "Nomor KTP harus 16 digit"; return }
                main.store.nikUsed(nik) -> { b.etNik.error = "Nomor KTP sudah terdaftar pada akun lain"; return }
                selectedBirthDateIso.isBlank() -> { b.etBirthDate.error = "Tanggal lahir wajib dipilih"; return }
                password.isBlank() -> { b.etPass.error = "Kata sandi wajib diisi"; return }
                password.length < 6 -> { b.etPass.error = "Kata sandi minimal 6 karakter"; return }
                confirmPassword.isBlank() -> { b.etConfirmPass.error = "Konfirmasi kata sandi wajib diisi"; return }
                password != confirmPassword -> { b.etConfirmPass.error = "Konfirmasi kata sandi tidak sama"; return }
                main.store.emailExists(email) -> { b.etEmail.error = "Email sudah terdaftar atau tidak dapat digunakan"; return }
            }

            val saved = main.store.register(email, password, name, phone, selectedBirthDateIso, nik)
            if (saved) {
                toast(if (main.store.language == "en") "Account created successfully. Please log in." else "Akun berhasil dibuat. Silakan masuk.")
                b.etEmail.setText(email)
                b.etPass.text?.clear()
                b.etConfirmPass.text?.clear()
                b.etName.text?.clear()
                b.etPhone.text?.clear()
                b.etNik.text?.clear()
                b.etBirthDate.text?.clear()
                selectedBirthDateIso = ""
                setMode(false)
            } else {
                b.etEmail.error = if (main.store.language == "en") "This email is already registered" else "Email sudah terdaftar"
            }
            return
        }

        when {
            email.isBlank() -> b.etEmail.error = "Email wajib diisi"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> b.etEmail.error = "Format email tidak valid"
            password.isBlank() -> b.etPass.error = "Kata sandi wajib diisi"
            !main.store.matches(email, password) -> b.etPass.error = "Email atau kata sandi salah"
            else -> {
                main.store.signIn(email)
                vm.loadOrders(main.store)
                main.resetTo(HomeFragment())
            }
        }
    }

    companion object {
        private val PHONE_PATTERN = Regex("[+]?[0-9]{8,15}")
    }
}

class ProfileFragment : BaseFragment<FragmentProfileBinding>(FragmentProfileBinding::inflate) {
    private var activeDialog: androidx.appcompat.app.AlertDialog? = null
    private val paymentOptions = listOf(
        "BCA Virtual Account", "BRI Virtual Account", "BNI Virtual Account",
        "Mandiri Virtual Account", "Permata Virtual Account", "QRIS",
        "DANA", "OVO", "GoPay", "ShopeePay", "LinkAja"
    )

    override val showNav = true
    override val tabId = R.id.nav_profile

    override fun init() {
        b.header.setup("Profil", "Kelola akunmu")
        renderProfile()
        b.btnEdit.setOnClickListener { editProfile() }
        b.btnOrders.setOnClickListener { main.resetTo(HistoryFragment()) }
        b.btnChangePassword.setOnClickListener { changePassword() }
        b.btnPaymentMethods.setOnClickListener { managePaymentMethods() }
        b.btnLanguage.setOnClickListener { chooseLanguage() }
        b.btnLogout.setOnClickListener {
            val language = main.store.language
            activeDialog = MaterialAlertDialogBuilder(requireContext())
                .setTitle(if (language == "en") "Log out?" else "Keluar dari akun?")
                .setMessage(if (language == "en") "You will need to log in again to book tickets." else "Kamu perlu masuk kembali untuk memesan tiket.")
                .setNegativeButton(if (language == "en") "Cancel" else "Batal", null)
                .setPositiveButton(if (language == "en") "Log out" else "Keluar") { _, _ ->
                    main.store.signOut()
                    vm.clearBooking()
                    main.resetTo(LoginFragment())
                }
                .show()
        }
    }

    private fun renderProfile() {
        val profile = main.store.readProfile()
        val language = main.store.language
        b.tvName.text = profile.name
        b.avatar.text = profile.name.firstOrNull()?.uppercase() ?: "N"
        b.tvEmail.text = main.store.email.orEmpty()
        b.tvPhone.text = profile.phone.ifEmpty { if (language == "en") "Not provided" else "Belum diisi" }
        b.tvNik.text = if (profile.nik.isEmpty()) (if (language == "en") "Not set" else "Belum diisi")
            else "•••• •••• •••• " + profile.nik.takeLast(4)
        b.tvBirthDate.text = profile.birthDate.takeIf { it.isNotBlank() }?.let { formatBirthDate(it) }
            ?: if (language == "en") "Not set" else "Belum diisi"
        val saved = main.store.readSavedPaymentMethods()
        b.tvSavedMethods.text = if (saved.isEmpty()) {
            if (language == "en") "No saved methods" else "Belum ada metode tersimpan"
        } else saved.sorted().joinToString(" · ")
        b.btnLanguage.text = if (language == "en") "Language: English" else "Bahasa: Indonesia"
    }

    private fun editProfile() {
        val profile = main.store.readProfile()
        val language = main.store.language
        val form = DialogEditProfileBinding.inflate(layoutInflater)
        form.etName.setText(profile.name)
        form.etPhone.setText(profile.phone)
        form.etNik.setText(profile.nik)
        var selectedBirthDate = profile.birthDate
        form.tvBirthDatePicker.text = selectedBirthDate.takeIf { it.isNotBlank() }?.let { formatBirthDate(it) }
            ?: if (language == "en") "Select date of birth" else "Pilih tanggal lahir"
        form.tvBirthDatePicker.setOnClickListener {
            val initial = selectedBirthDate.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) }
                ?: LocalDate.of(2000, 1, 1)
            DatePickerDialog(requireContext(), { _, year, month, day ->
                selectedBirthDate = LocalDate.of(year, month + 1, day).toString()
                form.tvBirthDatePicker.text = formatBirthDate(selectedBirthDate)
            }, initial.year, initial.monthValue - 1, initial.dayOfMonth).apply {
                datePicker.maxDate = System.currentTimeMillis()
                show()
            }
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (language == "en") "Edit profile" else "Edit profil")
            .setView(form.root)
            .setNegativeButton(if (language == "en") "Cancel" else "Batal", null)
            .setPositiveButton(if (language == "en") "Save" else "Simpan", null)
            .show()
        LanguageManager.apply(form.root, language)
        activeDialog = dialog
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val name = form.etName.text.toString().trim()
            val phone = form.etPhone.text.toString().trim().filterNot { it in " -()" }
            val validPhone = phone.isEmpty() || PHONE_PATTERN.matches(phone)
            val nik = form.etNik.text.toString().trim()
            val nikTaken = nik.isNotEmpty() && validNik(nik) && main.store.nikUsed(nik, main.store.email)
            val validNikInput = (nik.isEmpty() || validNik(nik)) && !nikTaken
            form.etNik.error = when {
                nikTaken -> if (language == "en") "This ID number is already registered to another account" else "Nomor KTP sudah terdaftar pada akun lain"
                validNikInput -> null
                else -> if (language == "en") "ID number must be 16 digits" else "Nomor KTP harus 16 digit"
            }
            form.etName.error = if (name.isEmpty()) (if (language == "en") "Full name is required" else "Nama lengkap wajib diisi") else null
            form.etPhone.error = if (validPhone) null else (if (language == "en") "Use 8–15 digits; may start with +" else "Gunakan 8–15 digit, boleh diawali +")
            if (name.isNotEmpty() && validPhone && validNikInput) {
                if (main.store.saveProfile(AccountProfile(name, phone, selectedBirthDate, nik))) {
                    renderProfile()
                    dialog.dismiss()
                    toast(if (language == "en") "Profile saved" else "Profil tersimpan")
                } else {
                    toast(if (language == "en") "Could not save profile. Please try again." else "Profil belum bisa disimpan. Coba lagi.")
                }
            }
        }
    }

    private fun changePassword() {
        val language = main.store.language
        if (main.store.email == DemoStore.DEMO_EMAIL) {
            toast(if (language == "en") "The demo account password cannot be changed." else "Kata sandi akun demo tidak dapat diubah.")
            return
        }
        val form = DialogChangePasswordBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (language == "en") "Change password" else "Ganti kata sandi")
            .setView(form.root)
            .setNegativeButton(if (language == "en") "Cancel" else "Batal", null)
            .setPositiveButton(if (language == "en") "Save" else "Simpan", null)
            .show()
        LanguageManager.apply(form.root, language)
        activeDialog = dialog
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val current = form.etCurrentPassword.text.toString()
            val next = form.etNewPassword.text.toString()
            val confirm = form.etConfirmPassword.text.toString()
            form.etCurrentPassword.error = null
            form.etNewPassword.error = null
            form.etConfirmPassword.error = null
            when {
                current.isBlank() -> form.etCurrentPassword.error = if (language == "en") "Enter your current password" else "Masukkan kata sandi lama"
                next.length < 6 -> form.etNewPassword.error = if (language == "en") "Password must be at least 6 characters" else "Kata sandi minimal 6 karakter"
                next != confirm -> form.etConfirmPassword.error = if (language == "en") "Passwords do not match" else "Konfirmasi kata sandi tidak sama"
                !main.store.matches(main.store.email.orEmpty(), current) -> form.etCurrentPassword.error = if (language == "en") "Current password is incorrect" else "Kata sandi lama salah"
                main.store.changePassword(current, next) -> {
                    dialog.dismiss()
                    toast(if (language == "en") "Password changed successfully" else "Kata sandi berhasil diubah")
                }
                else -> toast(if (language == "en") "Password could not be changed. Try again." else "Kata sandi belum bisa diubah. Coba lagi.")
            }
        }
    }

    private fun managePaymentMethods() {
        val language = main.store.language
        val saved = main.store.readSavedPaymentMethods().toMutableSet()
        val labels = if (language == "en") paymentOptions.map { providerEnglish(it) }.toTypedArray() else paymentOptions.toTypedArray()
        val checked = BooleanArray(paymentOptions.size) { paymentOptions[it] in saved }
        activeDialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (language == "en") "My payment methods" else "Metode pembayaran saya")

            .setMultiChoiceItems(labels, checked) { _, which, isChecked ->
                if (isChecked) saved.add(paymentOptions[which]) else saved.remove(paymentOptions[which])
            }
            .setNegativeButton(if (language == "en") "Cancel" else "Batal", null)
            .setPositiveButton(if (language == "en") "Save" else "Simpan") { _, _ ->
                if (main.store.savePaymentMethods(saved)) {
                    renderProfile()
                    toast(if (language == "en") "Payment methods updated" else "Metode pembayaran berhasil diperbarui")
                }
            }
            .show()
    }

    private fun chooseLanguage() {
        val isEnglish = main.store.language == "en"
        val options = if (isEnglish) arrayOf("Indonesian", "English") else arrayOf("Bahasa Indonesia", "English")
        val selected = if (isEnglish) 1 else 0
        activeDialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (isEnglish) "Choose app language" else "Pilih bahasa aplikasi")
            .setSingleChoiceItems(options, selected) { dialog, which ->
                main.store.language = if (which == 1) "en" else "id"
                dialog.dismiss()
                main.recreate()
            }
            .setNegativeButton(if (isEnglish) "Cancel" else "Batal", null)
            .show()
    }

    private fun providerEnglish(value: String): String = when (value) {
        "BCA Virtual Account" -> "BCA Virtual Account"
        "BRI Virtual Account" -> "BRI Virtual Account"
        "BNI Virtual Account" -> "BNI Virtual Account"
        "Mandiri Virtual Account" -> "Mandiri Virtual Account"
        "Permata Virtual Account" -> "Permata Virtual Account"
        else -> value
    }

    private fun formatBirthDate(value: String): String = runCatching {
        val date = LocalDate.parse(value)
        val pattern = if (main.store.language == "en") "d MMMM yyyy" else "d MMMM yyyy"
        date.format(DateTimeFormatter.ofPattern(pattern, if (main.store.language == "en") Locale.ENGLISH else Locale("id", "ID")))
    }.getOrDefault(value)

    override fun onDestroyView() {
        activeDialog?.dismiss()
        activeDialog = null
        super.onDestroyView()
    }

    companion object {
        private val PHONE_PATTERN = Regex("[+]?[0-9]{8,15}")
    }
}
