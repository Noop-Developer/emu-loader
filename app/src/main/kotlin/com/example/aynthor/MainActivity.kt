package com.example.aynthor

import android.content.Intent
import android.content.res.Resources
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Filter
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {
    private lateinit var settingsManager: SettingsManager
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EmulatorAdapter
    private lateinit var tvHeaderCount: TextView
    private lateinit var dropdownConsoleFilter: AutoCompleteTextView
    private var lastColorTheme: String = ""
    private var currentFilteredList = emulatorList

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
        lastColorTheme = settingsManager.colorTheme
        setTheme(settingsManager.getColorThemeResId())

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvHeaderCount = findViewById(R.id.tv_header_count)
        tvHeaderCount.text = getString(R.string.emulators_available, emulatorList.size)

        val btnSettings = findViewById<ImageButton>(R.id.btn_settings)
        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        val btnInstallAll = findViewById<MaterialButton>(R.id.btn_install_all)
        val btnBatchUpdate = findViewById<MaterialButton>(R.id.btn_batch_update)
        dropdownConsoleFilter = findViewById(R.id.dropdown_console_filter)

        // Setup Console Filter Dropdown
        val consoles = mutableListOf(getString(R.string.console_all))
        consoles.addAll(emulatorList.map { it.console }.distinct())

        val consoleAdapter = object : ArrayAdapter<String>(this, android.R.layout.simple_dropdown_item_1line, consoles) {
            override fun getFilter(): Filter {
                return object : Filter() {
                    override fun performFiltering(constraint: CharSequence?): FilterResults {
                        val results = FilterResults()
                        results.values = consoles
                        results.count = consoles.size
                        return results
                    }
                    override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                        notifyDataSetChanged()
                    }
                }
            }
        }
        dropdownConsoleFilter.setAdapter(consoleAdapter)
        dropdownConsoleFilter.setText(getString(R.string.console_all), false)

        dropdownConsoleFilter.setOnItemClickListener { _, _, position, _ ->
            val selectedConsole = consoles[position]
            currentFilteredList = if (selectedConsole == getString(R.string.console_all)) {
                emulatorList
            } else {
                emulatorList.filter { it.console == selectedConsole }
            }
            adapter.updateList(currentFilteredList)
            if (currentFilteredList.isNotEmpty()) {
                showDetailFragment(currentFilteredList[0])
            }
        }

        btnInstallAll.setOnClickListener {
            val missingRecommended = currentFilteredList.filter { !it.installed && it.isRecommended }
            if (missingRecommended.isNotEmpty()) {
                Toast.makeText(this, R.string.toast_installing_all, Toast.LENGTH_SHORT).show()
                missingRecommended.forEach { it.installed = true }
                adapter.notifyDataSetChanged()

                supportFragmentManager.findFragmentById(R.id.emulator_detail)?.let { frag ->
                    if (frag is EmulatorDetailFragment) {
                        frag.getCurrentEmulator()?.let { showDetailFragment(it) }
                    }
                }

                if (settingsManager.soundAlertsEnabled) {
                    NotificationHelper(this).notifyDownloadComplete(
                        "All Missing Recommended Emulators",
                        settingsManager.notificationsEnabled,
                        true,
                    )
                }
            } else {
                Toast.makeText(this, R.string.toast_all_installed, Toast.LENGTH_SHORT).show()
            }
        }

        btnBatchUpdate.setOnClickListener {
            val installed = currentFilteredList.filter { it.installed }
            if (installed.isNotEmpty()) {
                Toast.makeText(this, R.string.toast_batch_updating, Toast.LENGTH_SHORT).show()
                if (settingsManager.soundAlertsEnabled) {
                    NotificationHelper(this).notifyDownloadComplete(
                        "Installed Emulators",
                        settingsManager.notificationsEnabled,
                        true,
                    )
                }
            } else {
                Toast.makeText(this, R.string.toast_none_installed, Toast.LENGTH_SHORT).show()
            }
        }

        recyclerView = findViewById(R.id.emulator_list)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = EmulatorAdapter(currentFilteredList) { emulator ->
            showDetailFragment(emulator)
        }
        recyclerView.adapter = adapter

        if (savedInstanceState == null && currentFilteredList.isNotEmpty()) {
            showDetailFragment(currentFilteredList[0])
        }
    }

    override fun onResume() {
        super.onResume()
        if (settingsManager.colorTheme != lastColorTheme) {
            recreate()
        }
    }

    private fun showDetailFragment(emulator: Emulator) {
        val fragment = EmulatorDetailFragment.newInstance(emulator).apply {
            onDownloadComplete = {
                adapter.notifyDataSetChanged()
            }
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.emulator_detail, fragment)
            .commit()
    }
}

class EmulatorAdapter(
    private var emulators: List<Emulator>,
    private val onItemClick: (Emulator) -> Unit,
) : RecyclerView.Adapter<EmulatorAdapter.ViewHolder>() {

    fun updateList(newList: List<Emulator>) {
        emulators = newList
        notifyDataSetChanged()
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.emulator_name)
        val consoleTextView: TextView = itemView.findViewById(R.id.emulator_console)
        val installedTextView: TextView = itemView.findViewById(R.id.installed_status)
        val statusDot: View = itemView.findViewById(R.id.status_dot)
        val tvBadge: TextView = itemView.findViewById(R.id.tv_badge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.emulator_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val emulator = emulators[position]
        val context = holder.itemView.context
        holder.nameTextView.text = emulator.name
        holder.consoleTextView.text = emulator.console
        holder.installedTextView.text =
            context.getString(
                if (emulator.installed) R.string.status_installed_short else R.string.status_not_installed_short,
            )

        if (emulator.isRecommended) {
            holder.tvBadge.text = context.getString(R.string.badge_recommended)
            holder.tvBadge.setTextColor(Color.parseColor("#FFD700"))
            holder.tvBadge.visibility = View.VISIBLE
        } else {
            holder.tvBadge.text = context.getString(R.string.badge_alternative)
            holder.tvBadge.setTextColor(Color.parseColor("#B0BEC5"))
            holder.tvBadge.visibility = View.VISIBLE
        }

        if (emulator.installed) {
            holder.statusDot.setBackgroundResource(R.drawable.ic_check_circle)
            holder.statusDot.visibility = View.VISIBLE
        } else {
            holder.statusDot.setBackgroundResource(R.drawable.ic_check_circle)
            holder.statusDot.visibility = View.INVISIBLE
        }

        holder.itemView.setOnClickListener {
            onItemClick(emulator)
        }
    }

    override fun getItemCount(): Int = emulators.size
}
