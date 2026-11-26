package com.example.aynthor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsDialogFragment : BottomSheetDialogFragment() {

    var onSettingsChanged: (() -> Unit)? = null

    private lateinit var settingsManager: SettingsManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.dialog_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        settingsManager = SettingsManager(requireContext())

        val rgThemeMode = view.findViewById<RadioGroup>(R.id.rg_theme_mode)
        val rgColorTheme = view.findViewById<RadioGroup>(R.id.rg_color_theme)
        val switchNotifications = view.findViewById<SwitchMaterial>(R.id.switch_notifications)
        val switchSound = view.findViewById<SwitchMaterial>(R.id.switch_sound)
        val btnSave = view.findViewById<Button>(R.id.btn_save_settings)

        // Set initial values
        when (settingsManager.themeMode) {
            SettingsManager.THEME_MODE_LIGHT -> view.findViewById<RadioButton>(R.id.rb_theme_light).isChecked = true
            SettingsManager.THEME_MODE_DARK -> view.findViewById<RadioButton>(R.id.rb_theme_dark).isChecked = true
            else -> view.findViewById<RadioButton>(R.id.rb_theme_system).isChecked = true
        }

        when (settingsManager.colorTheme) {
            SettingsManager.COLOR_THEME_CRIMSON -> view.findViewById<RadioButton>(R.id.rb_color_crimson).isChecked = true
            SettingsManager.COLOR_THEME_FOREST -> view.findViewById<RadioButton>(R.id.rb_color_forest).isChecked = true
            else -> view.findViewById<RadioButton>(R.id.rb_color_default).isChecked = true
        }

        switchNotifications.isChecked = settingsManager.notificationsEnabled
        switchSound.isChecked = settingsManager.soundAlertsEnabled

        // Listeners
        rgThemeMode.setOnCheckedChangeListener { _, checkedId ->
            val newMode = when (checkedId) {
                R.id.rb_theme_light -> SettingsManager.THEME_MODE_LIGHT
                R.id.rb_theme_dark -> SettingsManager.THEME_MODE_DARK
                else -> SettingsManager.THEME_MODE_SYSTEM
            }
            if (settingsManager.themeMode != newMode) {
                settingsManager.themeMode = newMode
                settingsManager.applyThemeMode()
                onSettingsChanged?.invoke()
            }
        }

        rgColorTheme.setOnCheckedChangeListener { _, checkedId ->
            val newColor = when (checkedId) {
                R.id.rb_color_crimson -> SettingsManager.COLOR_THEME_CRIMSON
                R.id.rb_color_forest -> SettingsManager.COLOR_THEME_FOREST
                else -> SettingsManager.COLOR_THEME_DEFAULT
            }
            if (settingsManager.colorTheme != newColor) {
                settingsManager.colorTheme = newColor
                onSettingsChanged?.invoke()
            }
        }

        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            settingsManager.notificationsEnabled = isChecked
        }

        switchSound.setOnCheckedChangeListener { _, isChecked ->
            settingsManager.soundAlertsEnabled = isChecked
        }

        btnSave.setOnClickListener {
            dismiss()
        }
    }

    companion object {
        const val TAG = "SettingsDialogFragment"
        fun newInstance(): SettingsDialogFragment = SettingsDialogFragment()
    }
}
