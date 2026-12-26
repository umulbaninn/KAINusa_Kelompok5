package com.example.kainusa

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import com.example.kainusa.databinding.ViewHeaderBinding

fun androidx.fragment.app.Fragment.toast(message: String) {
    val language = requireContext().getSharedPreferences("kainusa_demo", Context.MODE_PRIVATE)
        .getString("language", "id") ?: "id"
    val displayMessage = LanguageManager.text(message, language)
    android.widget.Toast.makeText(requireContext(), displayMessage, android.widget.Toast.LENGTH_SHORT).show()
}

fun Context.dp(v: Int) = (v * resources.displayMetrics.density).toInt()

fun logo(): CharSequence = SpannableStringBuilder("KAInusa").apply {
    setSpan(ForegroundColorSpan(Color.WHITE), 0, 3, 0)
    setSpan(ForegroundColorSpan(0xFFFF8A1F.toInt()), 3, 7, 0)
}

fun TextView.pill(text: String, @ColorRes bg: Int, @ColorRes fg: Int) {
    this.text = text
    setBackgroundResource(R.drawable.bg_pill)
    backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, bg))
    setTextColor(ContextCompat.getColor(context, fg))
}

fun LinearLayout.setChips(options: List<String>, selected: String, onPick: (String) -> Unit) {
    removeAllViews()
    options.forEach { o ->
        val language = context.getSharedPreferences("kainusa_demo", Context.MODE_PRIVATE)
            .getString("language", "id") ?: "id"
        val chip = TextView(context).apply {
            text = LanguageManager.text(o, language)
            textSize = 14f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(context.dp(18), context.dp(10), context.dp(18), context.dp(10))
            setBackgroundResource(R.drawable.bg_chip)
            setTextColor(ContextCompat.getColorStateList(context, R.color.chip_text))
            isSelected = o == selected
            setOnClickListener { onPick(o); setChips(options, o, onPick) }
        }
        addView(chip, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = context.dp(8) })
    }
}

val Service.logoRes: Int
    get() = when (this) {
        Service.INTERCITY -> R.drawable.logo_antar_kota
        Service.LOCAL -> R.drawable.logo_lokal
        Service.COMMUTER -> R.drawable.logo_komuter
        Service.LRT -> R.drawable.logo_lrt
        Service.AIRPORT -> R.drawable.logo_bandara
    }

fun orderService(label: String): Service =
    Service.entries.firstOrNull { it.label == label } ?: Service.INTERCITY

fun ViewHeaderBinding.setup(
    title: String, subtitle: String?, onBack: (() -> Unit)? = null, stepNo: Int? = null,
    service: Service? = null
) {
    serviceIcon.visibility = if (service == null) View.GONE else View.VISIBLE
    service?.let {
        serviceIcon.setImageResource(it.logoRes)
        serviceIcon.contentDescription = it.label
    }
    tvTitle.text = title
    tvSubtitle.text = subtitle
    tvSubtitle.visibility = if (subtitle == null) View.GONE else View.VISIBLE
    btnBack.visibility = if (onBack == null) View.GONE else View.VISIBLE
    onBack?.let { f -> btnBack.setOnClickListener { f() } }
    if (stepNo != null) { step.visibility = View.VISIBLE; step.setStep(stepNo) }
}

class StepBar @JvmOverloads constructor(c: Context, a: AttributeSet? = null) : LinearLayout(c, a) {
    init { orientation = HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }

    fun setStep(current: Int) {
        removeAllViews()
        listOf("Kursi", "Data", "Bayar", "Tiket").forEachIndexed { i, label ->
            val n = i + 1
            val circle = TextView(context).apply {
                gravity = Gravity.CENTER
                textSize = 12f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                when {
                    n < current -> {
                        text = "✓"
                        setBackgroundResource(R.drawable.bg_circle)
                        setTextColor(ContextCompat.getColor(context, R.color.blue))
                    }
                    n == current -> {
                        text = "$n"
                        setBackgroundResource(R.drawable.bg_circle)
                        backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.orange))
                        setTextColor(ContextCompat.getColor(context, R.color.navy))
                    }
                    else -> {
                        text = "$n"
                        setBackgroundResource(R.drawable.bg_circle_outline)
                        setTextColor(Color.WHITE)
                    }
                }
            }
            addView(circle, LayoutParams(context.dp(24), context.dp(24)))
            addView(TextView(context).apply {
                text = label; textSize = 12f; setTextColor(Color.WHITE)
            }, LayoutParams(-2, -2).apply { marginStart = context.dp(4) })
            if (i < 3) addView(View(context).apply { setBackgroundColor(0x80FFFFFF.toInt()) },
                LayoutParams(0, context.dp(2), 1f).apply {
                    marginStart = context.dp(6); marginEnd = context.dp(6)
                })
        }
    }
}

class QrView @JvmOverloads constructor(c: Context, a: AttributeSet? = null) : View(c, a) {
    private var matrix: com.google.zxing.common.BitMatrix? = null
    private val paint = Paint()

    var code: String = ""
        set(value) {
            field = value
            matrix = if (value.isEmpty()) null else com.google.zxing.qrcode.QRCodeWriter()
                .encode(value, com.google.zxing.BarcodeFormat.QR_CODE, 0, 0)
            contentDescription = if (value.isEmpty()) null else "QR kode booking $value"
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        val qr = matrix ?: return
        val size = minOf(width, height).toFloat()
        val cell = size / qr.width
        val left = (width - size) / 2
        val top = (height - size) / 2
        paint.color = Color.WHITE
        canvas.drawRect(left, top, left + size, top + size, paint)
        paint.color = Color.BLACK
        for (y in 0 until qr.height) {
            for (x in 0 until qr.width) {
                if (qr.get(x, y)) {
                    canvas.drawRect(left + x * cell, top + y * cell,
                        left + (x + 1) * cell, top + (y + 1) * cell, paint)
                }
            }
        }
    }
}
