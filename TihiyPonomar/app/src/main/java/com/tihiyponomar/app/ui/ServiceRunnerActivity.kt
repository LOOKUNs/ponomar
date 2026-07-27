package com.tihiyponomar.app.ui

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.tihiyponomar.app.data.Prefs
import com.tihiyponomar.app.data.ServiceRepository
import com.tihiyponomar.app.databinding.ActivityServiceRunnerBinding
import com.tihiyponomar.app.model.Role
import com.tihiyponomar.app.model.ServiceLogEntry
import com.tihiyponomar.app.model.ServiceStep
import com.tihiyponomar.app.model.ServiceType

class ServiceRunnerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityServiceRunnerBinding
    private lateinit var prefs: Prefs
    private lateinit var steps: List<ServiceStep>
    private lateinit var serviceType: ServiceType
    private lateinit var role: Role

    private var currentIndex = 0
    private var vibrator: Vibrator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityServiceRunnerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Экран не гаснет
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        prefs = Prefs(this)

        val typeName = intent.getStringExtra("type") ?: ServiceType.LITURGY.name
        val roleName = intent.getStringExtra("role") ?: Role.ALTAR.name

        serviceType = ServiceType.valueOf(typeName)
        role = Role.valueOf(roleName)

        steps = ServiceRepository.getSteps(serviceType, role)

        if (steps.isEmpty()) {
            Toast.makeText(this, "Нет шагов для этой комбинации", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Вибратор
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        binding.tvServiceInfo.text = "${serviceType.title} • ${role.title}"

        binding.btnNext.setOnClickListener { nextStep() }
        binding.btnPrev.setOnClickListener { prevStep() }

        showStep(0)
    }

    private fun showStep(index: Int) {
        if (index < 0 || index >= steps.size) return
        currentIndex = index
        val step = steps[index]

        binding.tvStepTitle.text = step.title
        binding.tvStepDesc.text = step.description

        if (step.tip != null) {
            binding.tvTip.visibility = View.VISIBLE
            binding.tvTip.text = "💡 ${step.tip}"
        } else {
            binding.tvTip.visibility = View.GONE
        }

        binding.tvProgress.text = "${index + 1} / ${steps.size}"
        binding.progressBar.max = steps.size
        binding.progressBar.progress = index + 1

        // Вибрация
        if (prefs.vibrationEnabled) {
            vibrate(if (step.critical) 180 else 60)
        }

        // Кнопки
        binding.btnPrev.isEnabled = index > 0
        binding.btnNext.text = if (index == steps.size - 1) "Закончить" else "Дальше"
    }

    private fun nextStep() {
        if (currentIndex >= steps.size - 1) {
            finishService()
        } else {
            showStep(currentIndex + 1)
        }
    }

    private fun prevStep() {
        if (currentIndex > 0) {
            showStep(currentIndex - 1)
        }
    }

    private fun finishService() {
        val input = android.widget.EditText(this).apply {
            hint = "Заметка (необязательно)"
            setTextColor(0xFFE8E8E8.toInt())
            setHintTextColor(0xFFAAAAAA.toInt())
        }

        AlertDialog.Builder(this)
            .setTitle("Служба окончена")
            .setMessage("Сохранить в журнал?")
            .setView(input)
            .setPositiveButton("Сохранить") { _, _ ->
                val note = input.text.toString().trim()
                val entry = ServiceLogEntry(
                    serviceType = serviceType,
                    role = role,
                    note = note,
                    completedSteps = steps.size,
                    totalSteps = steps.size
                )
                prefs.addLog(entry)
                Toast.makeText(this, "Записано", Toast.LENGTH_SHORT).show()
                finish()
            }
            .setNegativeButton("Не надо") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }

    private fun vibrate(ms: Long) {
        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                it.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                it.vibrate(ms)
            }
        }
    }

    // Громкость = следующий / предыдущий шаг (чтобы не смотреть на экран)
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> {
                nextStep()
                true
            }
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                prevStep()
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }

    override fun onBackPressed() {
        AlertDialog.Builder(this)
            .setTitle("Выйти?")
            .setMessage("Служба ещё не закончена. Точно выйти?")
            .setPositiveButton("Выйти") { _, _ -> super.onBackPressed() }
            .setNegativeButton("Остаться", null)
            .show()
    }
}
