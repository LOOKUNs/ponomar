package com.tihiyponomar.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.tihiyponomar.app.R
import com.tihiyponomar.app.data.Prefs
import com.tihiyponomar.app.databinding.ActivityLogBinding
import com.tihiyponomar.app.model.ServiceLogEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLogBinding
    private lateinit var prefs: Prefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = Prefs(this)

        binding.rvLogs.layoutManager = LinearLayoutManager(this)
        refresh()

        binding.btnClear.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Очистить журнал?")
                .setMessage("Все записи будут удалены навсегда.")
                .setPositiveButton("Да, нахуй") { _, _ ->
                    prefs.clearLogs()
                    refresh()
                    Toast.makeText(this, "Журнал очищен", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
    }

    private fun refresh() {
        val logs = prefs.getLogs()
        if (logs.isEmpty()) {
            binding.rvLogs.visibility = View.GONE
            binding.tvEmpty.visibility = View.VISIBLE
        } else {
            binding.rvLogs.visibility = View.VISIBLE
            binding.tvEmpty.visibility = View.GONE
            binding.rvLogs.adapter = LogAdapter(logs)
        }
    }

    private class LogAdapter(private val items: List<ServiceLogEntry>) :
        RecyclerView.Adapter<LogAdapter.VH>() {

        private val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

        class VH(view: View) : RecyclerView.ViewHolder(view) {
            val title: TextView = view.findViewById(R.id.tvLogTitle)
            val meta: TextView = view.findViewById(R.id.tvLogMeta)
            val note: TextView = view.findViewById(R.id.tvLogNote)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_log, parent, false)
            return VH(view)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.title.text = item.serviceType.title
            holder.meta.text = "${item.role.title} • ${sdf.format(Date(item.date))} • ${item.completedSteps}/${item.totalSteps}"
            if (item.note.isNotBlank()) {
                holder.note.visibility = View.VISIBLE
                holder.note.text = item.note
            } else {
                holder.note.visibility = View.GONE
            }
        }

        override fun getItemCount() = items.size
    }
}
