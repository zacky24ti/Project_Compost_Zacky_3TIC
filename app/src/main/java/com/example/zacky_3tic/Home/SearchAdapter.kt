package com.example.zacky_3tic.Home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.zacky_3tic.databinding.ItemSearchRecommendationBinding

class SearchAdapter(
    private val itemList: List<SearchItemModel>,
    private val onItemClick: (SearchItemModel) -> Unit
) : RecyclerView.Adapter<SearchAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemSearchRecommendationBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSearchRecommendationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = itemList[position]
        with(holder.binding) {
            tvSearchTitle.text = item.title
            tvSearchSubtitle.text = item.subtitle
            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount(): Int = itemList.size
}
