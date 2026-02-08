package com.orenda.app_control

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import java.io.File

class LogAdapter(private var logs: List<TemperatureEntry>) :
    RecyclerView.Adapter<LogAdapter.LogViewHolder>() {

    class LogViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dateText: TextView = view.findViewById(R.id.textDate)
        val applianceText: TextView = view.findViewById(R.id.textAppliance)
        val tempText: TextView = view.findViewById(R.id.textTemperature)
        val employeeText: TextView = view.findViewById(R.id.textEmployee)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_log, parent, false)
        return LogViewHolder(view)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        val log = logs[position]
        holder.dateText.text = log.date
        holder.applianceText.text = log.applianceName
        
        if (!log.remarks.isNullOrEmpty()) {
            holder.tempText.text = log.remarks
        } else {
            holder.tempText.text = "${log.temperature} °C"
        }
        
        // Ако има снимка, добавяме иконка към името
        if (!log.imagePath.isNullOrEmpty()) {
            holder.applianceText.text = "📷 " + log.applianceName
            holder.itemView.setOnClickListener {
                showImageDialog(holder.itemView.context, log.imagePath)
            }
        } else {
            holder.itemView.setOnClickListener(null)
        }
        
        holder.employeeText.text = "Служител: ${log.employeeName}"
    }

    private fun showImageDialog(context: android.content.Context, path: String) {
        val file = File(path)
        if (!file.exists()) return

        val imageView = ImageView(context)
        val bitmap = BitmapFactory.decodeFile(path)
        imageView.setImageBitmap(bitmap)

        AlertDialog.Builder(context)
            .setTitle("Снимка на фактура")
            .setView(imageView)
            .setPositiveButton("Затвори", null)
            .show()
    }

    override fun getItemCount() = logs.size

    fun updateData(newLogs: List<TemperatureEntry>) {
        logs = newLogs
        notifyDataSetChanged()
    }
}
