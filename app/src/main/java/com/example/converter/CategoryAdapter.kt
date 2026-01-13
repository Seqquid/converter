package com.example.converter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CategoryAdapter(private val ctx: Context, private val cats: List<UnitCategory>) :
    RecyclerView.Adapter<CategoryAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val nameView: TextView = view.findViewById(R.id.categoryName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_unit_category, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val cat = cats[position]
        holder.nameView.text = cat.name

        holder.itemView.setOnClickListener {
            val intent = Intent(ctx, ConverterActivity::class.java)
            intent.putExtra("category_id", cat.id)
            intent.putExtra("category_name", cat.name)
            ctx.startActivity(intent)
        }
    }

    override fun getItemCount() = cats.size
}