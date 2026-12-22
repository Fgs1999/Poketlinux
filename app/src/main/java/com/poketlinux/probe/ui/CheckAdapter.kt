package com.poketlinux.probe.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.poketlinux.probe.databinding.ItemCheckBinding
import com.poketlinux.probe.model.CheckResult

class CheckAdapter : RecyclerView.Adapter<CheckAdapter.VH>() {
    private val items = mutableListOf<CheckResult>()

    fun submit(list: List<CheckResult>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemCheckBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    class VH(private val b: ItemCheckBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(c: CheckResult) {
            b.title.text = c.title
            b.value.text = c.value
            b.status.text = c.status.label
            b.method.text = "metodo: ${c.method}"
            if (c.error.isNullOrBlank()) {
                b.error.visibility = android.view.View.GONE
            } else {
                b.error.visibility = android.view.View.VISIBLE
                b.error.text = c.error
            }
        }
    }
}
