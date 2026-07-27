package com.tihiyponomar.app.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.tihiyponomar.app.data.Prefs
import com.tihiyponomar.app.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: Prefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = Prefs(this)

        binding.btnStart.setOnClickListener {
            startActivity(Intent(this, SelectServiceActivity::class.java))
        }

        binding.btnLog.setOnClickListener {
            startActivity(Intent(this, LogActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val logs = prefs.getLogs()
        if (logs.isNotEmpty()) {
            val last = logs.first()
            val sdf = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault())
            binding.tvLast.text = "Последняя: ${last.serviceType.title} • ${sdf.format(Date(last.date))}"
        } else {
            binding.tvLast.text = "Пока ни одной службы не записано"
        }
    }
}
