package com.example.kainusa

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.viewbinding.ViewBinding

abstract class BaseFragment<VB : ViewBinding>(
    private val inflate: (LayoutInflater, ViewGroup?, Boolean) -> VB
) : Fragment() {

    private var _b: VB? = null
    protected val b get() = _b!!
    protected val vm: BookingViewModel by activityViewModels()
    protected val main get() = requireActivity() as MainActivity

    open val showNav = false
    open val tabId = R.id.nav_home

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        init()
        LanguageManager.apply(b.root, main.store.language)
        view.viewTreeObserver.addOnPreDrawListener(translator)
    }

    private val translator = android.view.ViewTreeObserver.OnPreDrawListener {
        _b?.root?.let { LanguageManager.apply(it, main.store.language) }
        true
    }

    abstract fun init()

    override fun onResume() {
        super.onResume()
        main.setNav(showNav, tabId)
        _b?.root?.let { LanguageManager.apply(it, main.store.language) }
    }

    override fun onDestroyView() {
        _b?.root?.viewTreeObserver?.removeOnPreDrawListener(translator)
        super.onDestroyView()
        _b = null
    }
}
