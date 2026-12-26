package com.example.kainusa

import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.kainusa.databinding.FragmentNotificationsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class NotificationsFragment : BaseFragment<FragmentNotificationsBinding>(FragmentNotificationsBinding::inflate) {
    override fun init() {
        b.header.setup(
            "Notifikasi",
            "Promo dan pembaruan untukmu",
            { main.back() }
        )

        b.btnMarkAllRead.setOnClickListener {
            main.store.markAllNotificationsRead()
            renderNotifications()
            toast("Semua notifikasi ditandai sudah dibaca")
        }
        renderNotifications()
    }

    private fun renderNotifications() {
        val ctx = requireContext()
        val readIds = main.store.readReadNotificationIds()
        b.notificationContainer.removeAllViews()

        if (NotificationCatalog.items.isEmpty()) {
            b.tvEmpty.visibility = View.VISIBLE
            b.btnMarkAllRead.visibility = View.GONE
            return
        }

        b.tvEmpty.visibility = View.GONE
        b.btnMarkAllRead.visibility = if (main.store.unreadNotificationCount() > 0) View.VISIBLE else View.GONE

        NotificationCatalog.items.forEach { item ->
            val isRead = item.id in readIds
            val card = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(ctx.dp(16), ctx.dp(14), ctx.dp(16), ctx.dp(14))
                setBackgroundResource(R.drawable.bg_card)
                elevation = ctx.dp(2).toFloat()
                isClickable = true
                isFocusable = true
            }

            val topRow = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val category = TextView(ctx).apply {
                text = LanguageManager.text(item.category, main.store.language)
                textSize = 12f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(ctx, R.color.blue))
            }
            topRow.addView(category, LinearLayout.LayoutParams(0, -2, 1f))

            if (!isRead) {
                val badge = TextView(ctx).apply {
                    text = LanguageManager.text("Baru", main.store.language)
                    textSize = 11f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(ctx, R.color.red_fg))
                    setPadding(ctx.dp(8), ctx.dp(4), ctx.dp(8), ctx.dp(4))
                    setBackgroundResource(R.drawable.bg_pill)
                    backgroundTintList = ContextCompat.getColorStateList(ctx, R.color.peach)
                }
                topRow.addView(badge)
            }

            val title = TextView(ctx).apply {
                text = LanguageManager.text(item.title, main.store.language)
                textSize = 16f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(ctx, R.color.navy))
                setPadding(0, ctx.dp(8), 0, ctx.dp(4))
            }
            val message = TextView(ctx).apply {
                text = LanguageManager.text(item.message, main.store.language)
                textSize = 14f
                setTextColor(ContextCompat.getColor(ctx, R.color.muted))
            }
            val time = TextView(ctx).apply {
                text = LanguageManager.text(item.timeLabel, main.store.language)
                textSize = 12f
                setTextColor(ContextCompat.getColor(ctx, R.color.muted))
                setPadding(0, ctx.dp(10), 0, 0)
            }

            card.addView(topRow)
            card.addView(title)
            card.addView(message)
            card.addView(time)
            card.setOnClickListener {
                main.store.markNotificationRead(item.id)
                MaterialAlertDialogBuilder(ctx)
                    .setTitle(LanguageManager.text(item.title, main.store.language))
                    .setMessage(LanguageManager.text(item.message, main.store.language))
                    .setPositiveButton(if (main.store.language == "en") "Close" else "Tutup", null)
                    .show()
                renderNotifications()
            }

            b.notificationContainer.addView(
                card,
                LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = ctx.dp(12) }
            )
        }
        LanguageManager.apply(b.root, main.store.language)
    }
}
