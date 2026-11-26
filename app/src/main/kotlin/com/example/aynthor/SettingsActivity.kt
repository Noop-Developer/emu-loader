package com.example.aynthor

import android.content.res.Resources
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Filter
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.Slider
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsActivity : AppCompatActivity() {

    private lateinit var settingsManager: SettingsManager

    private val colorOptions = listOf(
        "Default Purple" to SettingsManager.COLOR_THEME_DEFAULT,
        "Smooth Crimson" to SettingsManager.COLOR_THEME_CRIMSON,
        "Forest Green" to SettingsManager.COLOR_THEME_FOREST,
        "Electric Blue" to SettingsManager.COLOR_THEME_BLUE,
        "Sunset Orange" to SettingsManager.COLOR_THEME_ORANGE,
        "Hot Pink" to SettingsManager.COLOR_THEME_PINK,
        "Neon Cyan" to SettingsManager.COLOR_THEME_CYAN,
        "Golden Amber" to SettingsManager.COLOR_THEME_AMBER,
        "Deep Violet" to SettingsManager.COLOR_THEME_VIOLET,
        "Lime Green" to SettingsManager.COLOR_THEME_LIME,
    )

    override fun getResources(): Resources {
        val res = super.getResources()
        val config = res.configuration
        try {
            val scale = SettingsManager(this).uiScale
            if (config.fontScale != scale) {
                config.fontScale = scale
                res.updateConfiguration(config, res.displayMetrics)
            }
        } catch (_: Exception) {}
        return res
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        settingsManager = SettingsManager(this)
        settingsManager.applyThemeMode()
        setTheme(settingsManager.getColorThemeResId())

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val toolbar = findViewById<MaterialToolbar>(R.id.settings_toolbar)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val rgThemeMode = findViewById<RadioGroup>(R.id.rg_theme_mode)
        val dropdownColorTheme = findViewById<AutoCompleteTextView>(R.id.dropdown_color_theme)
        val sliderUiScale = findViewById<Slider>(R.id.slider_ui_scale)
        val tvUiScaleValue = findViewById<TextView>(R.id.tv_ui_scale_value)
        val btnClearCache = findViewById<MaterialButton>(R.id.btn_clear_cache)
        val switchNotifications = findViewById<SwitchMaterial>(R.id.switch_notifications)
        val switchSound = findViewById<SwitchMaterial>(R.id.switch_sound)

        btnClearCache.setOnClickListener {
            val clearedBytes = settingsManager.clearCache(this)
            val clearedKb = clearedBytes / 1024
            Toast.makeText(this, getString(R.string.cache_cleared, clearedKb), Toast.LENGTH_SHORT).show()
        }

        // UI Scale Slider
        val currentScalePercent = (settingsManager.uiScale * 100f).coerceIn(20f, 200f)
        sliderUiScale.value = currentScalePercent
        tvUiScaleValue.text = getString(R.string.ui_scale_title, currentScalePercent.toInt())

        sliderUiScale.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                tvUiScaleValue.text = getString(R.string.ui_scale_title, value.toInt())
                settingsManager.uiScale = value / 100f
            }
        }
        sliderUiScale.addOnSliderTouchListener(object : Slider.OnSliderTouchListener {
            override fun onStartTrackingTouch(slider: Slider) {}
            override fun onStopTrackingTouch(slider: Slider) {
                recreate()
            }
        })

        // Populate color theme dropdown (combobox) with a non-filtering adapter
        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_dropdown_item_1line, colorOptions.map { it.first }) {
            override fun getFilter(): Filter {
                return object : Filter() {
                    override fun performFiltering(constraint: CharSequence?): FilterResults {
                        val results = FilterResults()
                        results.values = colorOptions.map { it.first }
                        results.count = colorOptions.size
                        return results
                    }
                    override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                        notifyDataSetChanged()
                    }
                }
            }
        }
        dropdownColorTheme.setAdapter(adapter)

        val currentColorKey = settingsManager.colorTheme
        val currentIndex = colorOptions.indexOfFirst { it.second == currentColorKey }.coerceAtLeast(0)
        dropdownColorTheme.setText(colorOptions[currentIndex].first, false)

        dropdownColorTheme.setOnClickListener {
            dropdownColorTheme.showDropDown()
        }

        dropdownColorTheme.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                dropdownColorTheme.showDropDown()
            }
        }

        dropdownColorTheme.setOnItemClickListener { _, _, position, _ ->
            val selectedKey = colorOptions[position].second
            if (settingsManager.colorTheme != selectedKey) {
                settingsManager.colorTheme = selectedKey
                recreate()
            }
        }

        // Set initial theme mode values
        when (settingsManager.themeMode) {
            SettingsManager.THEME_MODE_LIGHT -> findViewById<RadioButton>(R.id.rb_theme_light).isChecked = true
            SettingsManager.THEME_MODE_DARK -> findViewById<RadioButton>(R.id.rb_theme_dark).isChecked = true
            else -> findViewById<RadioButton>(R.id.rb_theme_system).isChecked = true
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
                recreate()
            }
        }

        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            settingsManager.notificationsEnabled = isChecked
        }

        switchSound.setOnCheckedChangeListener { _, isChecked ->
            settingsManager.soundAlertsEnabled = isChecked
        }
    }
}
