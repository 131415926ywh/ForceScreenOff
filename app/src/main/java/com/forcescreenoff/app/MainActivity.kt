package com.forcescreenoff.app

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.Window
import android.widget.NumberPicker
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.forcescreenoff.app.databinding.ActivityMainBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: AppPrefs
    private val presetMinutes = listOf(1, 3, 5, 10)
    private var isUpdatingCustomInput = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = AppPrefs(this)
        setupPermissionRows()
        setupTimeoutControls()
        setupQuietPeriodControls()
        renderTimeoutState()
        renderQuietPeriodState()
    }

    override fun onResume() {
        super.onResume()
        refreshAccessibilityStatus()
    }

    private fun setupPermissionRows() {
        binding.rowAccessibility.setOnClickListener {
            if (SystemIntentHelper.isAccessibilityEnabled(this)) {
                SystemIntentHelper.openAccessibilitySettings(this)
            } else {
                showAccessibilityGuideDialog()
            }
        }
        binding.rowAutoStart.setOnClickListener {
            SystemIntentHelper.openAutoStartSettings(this)
        }
        binding.rowBatteryStrategy.setOnClickListener {
            SystemIntentHelper.openBatteryStrategySettings(this)
        }
    }

    private fun refreshAccessibilityStatus() {
        val enabled = SystemIntentHelper.isAccessibilityEnabled(this)
        if (enabled) {
            binding.tvStatusBadge.text = "守护中"
            binding.tvStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.ios_green))
            binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_active)

            binding.tvAccessibilityAction.text = "已开启"
            binding.tvAccessibilityAction.setTextColor(ContextCompat.getColor(this, R.color.ios_green))
            binding.tvAccessibilitySub.text = "全局无操作自动锁屏已生效"
        } else {
            binding.tvStatusBadge.text = "未开启"
            binding.tvStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.ios_red))
            binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_inactive)

            binding.tvAccessibilityAction.text = "去开启"
            binding.tvAccessibilityAction.setTextColor(ContextCompat.getColor(this, R.color.ios_blue))
            binding.tvAccessibilitySub.text = "实现超时自动锁屏的核心权限"
        }
    }

    private fun showAccessibilityGuideDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_accessibility_guide)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.88).toInt(),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )

        dialog.findViewById<TextView>(R.id.btnGoAccessibility).setOnClickListener {
            dialog.dismiss()
            SystemIntentHelper.openAccessibilitySettings(this)
        }
        dialog.findViewById<TextView>(R.id.btnCancelGuide).setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun setupTimeoutControls() {
        val buttons = listOf(
            binding.btnPreset1 to 1,
            binding.btnPreset3 to 3,
            binding.btnPreset5 to 5,
            binding.btnPreset10 to 10
        )
        buttons.forEach { (btn, min) ->
            btn.setOnClickListener {
                prefs.idleTimeoutMinutes = min
                isUpdatingCustomInput = true
                binding.etCustomMinutes.text.clear()
                binding.etCustomMinutes.clearFocus()
                isUpdatingCustomInput = false
                renderTimeoutState()
                ForceScreenOffService.notifyConfigChanged()
            }
        }

        binding.etCustomMinutes.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                if (isUpdatingCustomInput) return
                val value = s?.toString()?.trim()?.toIntOrNull()
                if (value != null && value > 0) {
                    prefs.idleTimeoutMinutes = value
                    renderPresetHighlights(-1)
                    ForceScreenOffService.notifyConfigChanged()
                }
            }
        })
    }

    private fun renderTimeoutState() {
        val current = prefs.idleTimeoutMinutes
        if (current in presetMinutes) {
            renderPresetHighlights(current)
            isUpdatingCustomInput = true
            binding.etCustomMinutes.text.clear()
            isUpdatingCustomInput = false
        } else {
            renderPresetHighlights(-1)
            isUpdatingCustomInput = true
            binding.etCustomMinutes.setText(current.toString())
            isUpdatingCustomInput = false
        }
    }

    private fun renderPresetHighlights(selectedMinutes: Int) {
        val pairs = listOf(
            binding.btnPreset1 to 1,
            binding.btnPreset3 to 3,
            binding.btnPreset5 to 5,
            binding.btnPreset10 to 10
        )
        val white = ContextCompat.getColor(this, R.color.white)
        val primary = ContextCompat.getColor(this, R.color.ios_text_primary)
        pairs.forEach { (btn, min) ->
            if (min == selectedMinutes) {
                btn.setBackgroundResource(R.drawable.bg_preset_selected)
                btn.setTextColor(white)
            } else {
                btn.setBackgroundResource(R.drawable.bg_preset_unselected)
                btn.setTextColor(primary)
            }
        }
    }

    private fun setupQuietPeriodControls() {
        binding.btnModeAllDay.setOnClickListener { setGuardMode(AppPrefs.MODE_ALL_DAY) }
        binding.btnModeRange.setOnClickListener { setGuardMode(AppPrefs.MODE_RANGE) }
        binding.btnModeOff.setOnClickListener { setGuardMode(AppPrefs.MODE_OFF) }

        binding.tvStartTime.setOnClickListener {
            showTimeWheelPicker(isStart = true)
        }
        binding.tvEndTime.setOnClickListener {
            showTimeWheelPicker(isStart = false)
        }
    }

    private fun setGuardMode(mode: Int) {
        prefs.guardMode = mode
        renderQuietPeriodState()
        ForceScreenOffService.notifyConfigChanged()
    }

    private fun renderQuietPeriodState() {
        val mode = prefs.guardMode
        val startText = prefs.formatMinutes(prefs.quietStartMinutes)
        val endText = prefs.formatMinutes(prefs.quietEndMinutes)

        renderModeHighlights(mode)
        binding.tvStartTime.text = startText
        binding.tvEndTime.text = endText
        binding.layoutQuietTimeRow.visibility = if (mode == AppPrefs.MODE_RANGE) View.VISIBLE else View.GONE
        binding.tvQuietSummary.text = when (mode) {
            AppPrefs.MODE_RANGE -> "$startText 至 $endText 不自动息屏"
            AppPrefs.MODE_OFF -> "自动息屏已关闭"
            else -> "无触摸即息屏，全天生效"
        }
    }

    private fun renderModeHighlights(mode: Int) {
        val selected = R.drawable.bg_preset_selected
        val unselected = R.drawable.bg_preset_unselected
        val white = ContextCompat.getColor(this, R.color.white)
        val primary = ContextCompat.getColor(this, R.color.ios_text_primary)
        binding.btnModeAllDay.setBackgroundResource(if (mode == AppPrefs.MODE_ALL_DAY) selected else unselected)
        binding.btnModeAllDay.setTextColor(if (mode == AppPrefs.MODE_ALL_DAY) white else primary)
        binding.btnModeRange.setBackgroundResource(if (mode == AppPrefs.MODE_RANGE) selected else unselected)
        binding.btnModeRange.setTextColor(if (mode == AppPrefs.MODE_RANGE) white else primary)
        binding.btnModeOff.setBackgroundResource(if (mode == AppPrefs.MODE_OFF) selected else unselected)
        binding.btnModeOff.setTextColor(if (mode == AppPrefs.MODE_OFF) white else primary)
    }

    private fun showTimeWheelPicker(isStart: Boolean) {
        val targetPill = if (isStart) binding.tvStartTime else binding.tvEndTime
        targetPill.setBackgroundResource(R.drawable.bg_time_pill_active)

        val dialog = BottomSheetDialog(this, R.style.IosBottomSheetDialog)
        val view = layoutInflater.inflate(R.layout.dialog_time_picker, null)
        dialog.setContentView(view)

        val tvTitle = view.findViewById<TextView>(R.id.tvPickerTitle)
        val npHour = view.findViewById<NumberPicker>(R.id.npHour)
        val npMinute = view.findViewById<NumberPicker>(R.id.npMinute)

        tvTitle.text = if (isStart) "选择开始时间" else "选择结束时间"

        val currentTotal = if (isStart) prefs.quietStartMinutes else prefs.quietEndMinutes
        npHour.minValue = 0
        npHour.maxValue = 23
        npHour.setFormatter { String.format("%02d", it) }
        npHour.value = currentTotal / 60

        npMinute.minValue = 0
        npMinute.maxValue = 59
        npMinute.setFormatter { String.format("%02d", it) }
        npMinute.value = currentTotal % 60

        view.findViewById<TextView>(R.id.btnPickerCancel).setOnClickListener {
            dialog.dismiss()
        }
        view.findViewById<TextView>(R.id.btnPickerConfirm).setOnClickListener {
            val selected = npHour.value * 60 + npMinute.value
            if (isStart) {
                prefs.quietStartMinutes = selected
                if (prefs.quietEndMinutes <= selected) {
                    prefs.quietEndMinutes = (selected + 60).coerceAtMost(23 * 60 + 59)
                    Toast.makeText(this, "结束时间已自动调整为晚于开始时间", Toast.LENGTH_SHORT).show()
                }
            } else {
                if (selected <= prefs.quietStartMinutes) {
                    prefs.quietEndMinutes = (prefs.quietStartMinutes + 60).coerceAtMost(23 * 60 + 59)
                    Toast.makeText(this, "结束时间需晚于开始时间，已自动校正", Toast.LENGTH_SHORT).show()
                } else {
                    prefs.quietEndMinutes = selected
                }
            }
            renderQuietPeriodState()
            ForceScreenOffService.notifyConfigChanged()
            dialog.dismiss()
        }

        dialog.setOnDismissListener {
            targetPill.setBackgroundResource(R.drawable.bg_time_pill)
        }
        dialog.show()
    }
}
