package com.tihiyponomar.app.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tihiyponomar.app.data.Prefs
import com.tihiyponomar.app.databinding.ActivitySelectServiceBinding
import com.tihiyponomar.app.model.Role
import com.tihiyponomar.app.model.ServiceType

class SelectServiceActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySelectServiceBinding
    private lateinit var prefs: Prefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelectServiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = Prefs(this)

        // Восстанавливаем последние выборы
        when (prefs.lastServiceType) {
            ServiceType.LITURGY -> binding.rbLiturgy.isChecked = true
            ServiceType.HIERARCHICAL -> binding.rbHierarchical.isChecked = true
            ServiceType.VESPERS -> binding.rbVespers.isChecked = true
            ServiceType.PANIKHIDA -> binding.rbPanikhida.isChecked = true
        }
        when (prefs.lastRole) {
            Role.ALTAR -> binding.rbAltar.isChecked = true
            Role.BELL -> binding.rbBell.isChecked = true
            Role.PROSPHORA -> binding.rbProsphora.isChecked = true
            Role.NOVICE -> binding.rbNovice.isChecked = true
        }

        binding.btnGo.setOnClickListener {
            val type = when {
                binding.rbLiturgy.isChecked -> ServiceType.LITURGY
                binding.rbHierarchical.isChecked -> ServiceType.HIERARCHICAL
                binding.rbVespers.isChecked -> ServiceType.VESPERS
                binding.rbPanikhida.isChecked -> ServiceType.PANIKHIDA
                else -> null
            }

            val role = when {
                binding.rbAltar.isChecked -> Role.ALTAR
                binding.rbBell.isChecked -> Role.BELL
                binding.rbProsphora.isChecked -> Role.PROSPHORA
                binding.rbNovice.isChecked -> Role.NOVICE
                else -> null
            }

            if (type == null || role == null) {
                Toast.makeText(this, "Выбери тип и роль, бля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.lastServiceType = type
            prefs.lastRole = role

            val intent = Intent(this, ServiceRunnerActivity::class.java).apply {
                putExtra("type", type.name)
                putExtra("role", role.name)
            }
            startActivity(intent)
            finish()
        }
    }
}
