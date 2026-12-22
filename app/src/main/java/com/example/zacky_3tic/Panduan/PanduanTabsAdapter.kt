package com.example.zacky_3tic.Panduan

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class PanduanTabsAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> PanduanVideoFragment()
            1 -> PanduanBeritaFragment()
            2 -> PanduanJurnalFragment()
            else -> throw IllegalStateException("Posisi tidak valid")
        }
    }
}
