package com.example.kainusa

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.kainusa.databinding.ItemOrderBinding
import com.example.kainusa.databinding.ItemTrainBinding
import java.time.format.DateTimeFormatter

class TrainAdapter(
    private val items: List<Train>,
    private val from: String,
    private val to: String,
    private val passengers: Int,
    private val onPick: (Train) -> Unit
) : RecyclerView.Adapter<TrainAdapter.VH>() {

    class VH(val b: ItemTrainBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(p: ViewGroup, t: Int) =
        VH(ItemTrainBinding.inflate(LayoutInflater.from(p.context), p, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, i: Int) {
        val t = items[i]
        with(h.b) {
            val language = h.itemView.context.getSharedPreferences("kainusa_demo", android.content.Context.MODE_PRIVATE)
                .getString("language", "id") ?: "id"
            tvName.text = "${t.name} · ${t.number.removeSuffix("-R")}"
            when (t.kelas) {
                "Eksekutif" -> tvClass.pill(LanguageManager.text(t.kelas, language), R.color.orange_bg, R.color.orange_fg)
                "Ekonomi premium" -> tvClass.pill(LanguageManager.text(t.kelas, language), R.color.blue_bg, R.color.navy)
                else -> tvClass.pill(LanguageManager.text(t.kelas, language), R.color.gray_bg, R.color.gray_fg)
            }
            tvDepart.text = t.depart; tvArrive.text = t.arriveLabel
            tvFrom.text = from; tvTo.text = to
            tvDuration.text = if (language == "en") t.duration.replace("j", "h") else t.duration
            val soldOut = t.seatsLeft < passengers
            val seatsLabel = LanguageManager.text(
                if (t.seatsLeft == 0) "Habis" else "Sisa ${t.seatsLeft} kursi", language)
            if (t.seatsLeft <= 5 || soldOut) tvSeats.pill(seatsLabel, R.color.red_bg, R.color.red_fg)
            else tvSeats.pill(seatsLabel, R.color.green_bg, R.color.green_fg)
            tvPrice.text = rupiah(t.price)
            btnPick.isEnabled = !soldOut
            btnPick.setOnClickListener { onPick(t) }
            LanguageManager.apply(root, language)
        }
    }
}

class OrderAdapter(private val onClick: (Order) -> Unit) : RecyclerView.Adapter<OrderAdapter.VH>() {

    class VH(val b: ItemOrderBinding) : RecyclerView.ViewHolder(b.root)

    var items: List<Order> = emptyList()
        set(v) { field = v; notifyDataSetChanged() }

    private val fmt = DateTimeFormatter.ofPattern("d MMM yyyy", LanguageManager.dateLocale)

    override fun onCreateViewHolder(p: ViewGroup, t: Int) =
        VH(ItemOrderBinding.inflate(LayoutInflater.from(p.context), p, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, i: Int) {
        val o = items[i]
        with(h.b) {
            val language = h.itemView.context.getSharedPreferences("kainusa_demo", android.content.Context.MODE_PRIVATE)
                .getString("language", "id") ?: "id"
            serviceIcon.setImageResource(orderService(o.service).logoRes)
            tvName.text = o.trainName
            tvRoute.text = "${o.from.name} → ${o.to.name}"
            val status = LanguageManager.text(o.status.label, language)
            when (o.status) {
                OrderStatus.LUNAS -> tvStatus.pill(status, R.color.green_bg, R.color.green_fg)
                OrderStatus.MENUNGGU -> tvStatus.pill(status, R.color.orange_bg, R.color.orange_fg)
                OrderStatus.SELESAI, OrderStatus.KEDALUWARSA ->
                    tvStatus.pill(status, R.color.gray_bg, R.color.gray_fg)
                OrderStatus.DIBATALKAN -> tvStatus.pill(status, R.color.red_bg, R.color.red_fg)
            }
            tvInfo.text = "${o.date.format(fmt)} · ${o.code}"
            tvTotal.text = rupiah(o.total)
            root.setOnClickListener { onClick(o) }
            LanguageManager.apply(root, language)
        }
    }
}
