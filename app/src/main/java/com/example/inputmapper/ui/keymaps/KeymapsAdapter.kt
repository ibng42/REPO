package com.example.inputmapper.ui.keymaps

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.inputmapper.data.database.entity.KeymapEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KeymapsAdapter : RecyclerView.Adapter<KeymapsAdapter.VH>() {

    private val items = mutableListOf<KeymapEntity>()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    fun submit(list: List<KeymapEntity>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val tv = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return VH(tv)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.title.text = item.name
        holder.subtitle.text = "Updated ${dateFormat.format(Date(item.updatedAt))}"
    }

    override fun getItemCount(): Int = items.size

    class VH(view: android.view.View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(android.R.id.text1)
        val subtitle: TextView = view.findViewById(android.R.id.text2)
    }
}
