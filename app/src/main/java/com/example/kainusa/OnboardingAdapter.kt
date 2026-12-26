package com.example.kainusa

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.kainusa.databinding.ItemOnboardingPageBinding

data class OnboardingPage(
    val icon: Int,
    val title: String,
    val description: String
)

class OnboardingAdapter(
    private val pages: List<OnboardingPage>
) : RecyclerView.Adapter<OnboardingAdapter.PageViewHolder>() {

    class PageViewHolder(val binding: ItemOnboardingPageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val binding = ItemOnboardingPageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        val page = pages[position]
        with(holder.binding) {
            val language = holder.itemView.context.getSharedPreferences("kainusa_demo", android.content.Context.MODE_PRIVATE)
                .getString("language", "id") ?: "id"
            tvBrand.text = logo()
            ivIllustration.setImageResource(page.icon)
            tvTitle.text = LanguageManager.text(page.title, language)
            tvDescription.text = LanguageManager.text(page.description, language)
        }
    }

    override fun getItemCount(): Int = pages.size
}
