package com.example.kainusa

import com.example.kainusa.databinding.FragmentPromoDetailBinding

class PromoDetailFragment : BaseFragment<FragmentPromoDetailBinding>(FragmentPromoDetailBinding::inflate) {
    override fun init() {
        val promo = PromoCatalog.find(arguments?.getString("promo_id"))
        if (promo == null) {
            main.back()
            return
        }
        b.header.setup(
            LanguageManager.text("Detail promo", main.store.language),
            LanguageManager.text(promo.title, main.store.language),
            { main.back() }
        )
        b.ivPromo.setImageResource(PromoCatalog.imageFor(promo, main.store.language))
        b.ivPromo.contentDescription = LanguageManager.text(promo.title, main.store.language)
        b.tvPromoTitle.text = LanguageManager.text(promo.title, main.store.language)
        b.tvPromoDiscount.text = "${promo.percent}% OFF · ${if (main.store.language == "en") "Max." else "Maks."} ${rupiah(promo.maxDiscount)}"
        b.tvPromoDescription.text = LanguageManager.text(promo.description, main.store.language)
        b.tvPromoCode.text = promo.code
        b.tvMinimum.text = "${LanguageManager.text("Minimum harga tiket", main.store.language)} ${rupiah(promo.minSpend)}"
        b.tvPromoTerms.text = promo.terms.joinToString("\n") { "• ${LanguageManager.text(it, main.store.language)}" }
        b.tvPromoUsage.text = promo.usageSteps.mapIndexed { index, step ->
            "${index + 1}. ${LanguageManager.text(step, main.store.language)}"
        }.joinToString("\n\n")
        b.tvUseNote.text = LanguageManager.text(
            "Promo tidak diterapkan dari halaman ini. Pilih promo yang memenuhi syarat pada halaman pembayaran.",
            main.store.language
        )
        b.btnPromoBack.setOnClickListener { main.back() }
        LanguageManager.apply(b.root, main.store.language)
    }
}
