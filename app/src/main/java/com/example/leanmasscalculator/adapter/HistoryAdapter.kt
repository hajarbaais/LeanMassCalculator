package com.example.leanmasscalculator.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.leanmasscalculator.R
import com.example.leanmasscalculator.model.LbmRecord
import com.example.leanmasscalculator.utils.Config

class HistoryAdapter(
    private val records: MutableList<LbmRecord>,
    private val onDelete: (LbmRecord, Int) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView    = view.findViewById(R.id.tvDate)
        val tvLbm: TextView     = view.findViewById(R.id.tvLbm)
        val tvSexe: TextView    = view.findViewById(R.id.tvSexe)
        val ivStatut: ImageView = view.findViewById(R.id.ivStatut)
        val btnDelete: Button   = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_record, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val record = records[position]
        val seuil  = if (record.sexe == "Homme") Config.LBM_MIN_HOMME else Config.LBM_MIN_FEMME

        holder.tvDate.text  = record.date
        holder.tvLbm.text   = String.format("LBM : %.2f kg", record.lbm)
        holder.tvSexe.text  = "${record.sexe} | ${record.poids}kg | ${record.taille}cm"

        if (record.lbm >= seuil) {
            holder.ivStatut.setImageResource(android.R.drawable.checkbox_on_background)
        } else {
            holder.ivStatut.setImageResource(android.R.drawable.ic_dialog_alert)
        }

        holder.btnDelete.setOnClickListener {
            onDelete(record, holder.adapterPosition)
        }
    }

    override fun getItemCount() = records.size
}