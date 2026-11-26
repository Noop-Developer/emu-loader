package com.example.aynthor

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class EmulatorDetailFragment : Fragment() {
    companion object {
        private const val ARG_EMULATOR = "emulator"

        fun newInstance(emulator: Emulator): EmulatorDetailFragment {
            val fragment = EmulatorDetailFragment()
            val args = Bundle().apply {
                putSerializable(ARG_EMULATOR, emulator)
            }
            fragment.arguments = args
            return fragment
        }
    }

    var onDownloadComplete: (() -> Unit)? = null

    private var emulator: Emulator? = null
    private lateinit var settingsManager: SettingsManager
    private lateinit var notificationHelper: NotificationHelper

    fun getCurrentEmulator(): Emulator? = emulator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settingsManager = SettingsManager(requireContext())
        notificationHelper = NotificationHelper(requireContext())

        arguments?.let { args ->
            emulator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                args.getSerializable(ARG_EMULATOR, Emulator::class.java)
            } else {
                @Suppress("DEPRECATION")
                args.getSerializable(ARG_EMULATOR) as? Emulator
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val view = inflater.inflate(R.layout.emulator_detail, container, false)

        val currentEmulator = emulator
        if (currentEmulator != null) {
            val tvName = view.findViewById<TextView>(R.id.detail_name)
            val tvConsole = view.findViewById<TextView>(R.id.detail_console)
            val tvDescription = view.findViewById<TextView>(R.id.detail_description)
            val tvVersion = view.findViewById<TextView>(R.id.detail_version)
            val tvInstalled = view.findViewById<TextView>(R.id.detail_installed)
            val progressBar = view.findViewById<ProgressBar>(R.id.download_progress_bar)
            val installButton = view.findViewById<MaterialButton>(R.id.install_button)
            val updateButton = view.findViewById<MaterialButton>(R.id.update_button)

            tvName.text = currentEmulator.name
            tvConsole.text = currentEmulator.console
            tvDescription.text = currentEmulator.description
            tvVersion.text = getString(R.string.detail_version, currentEmulator.version)
            tvInstalled.text = getString(
                if (currentEmulator.installed) R.string.status_installed else R.string.status_not_installed,
            )
            installButton.text = if (currentEmulator.installed) "Reinstall" else "Download & Install"

            installButton.setOnClickListener {
                installButton.isEnabled = false
                progressBar.visibility = View.VISIBLE
                Toast.makeText(context, getString(R.string.toast_installing, currentEmulator.name), Toast.LENGTH_SHORT).show()

                val contextRef = requireContext().applicationContext
                GlobalScope.launch(Dispatchers.Main) {
                    val success = GithubApkDownloader.downloadAndInstall(contextRef, currentEmulator.name, currentEmulator.downloadUrl)

                    progressBar.visibility = View.GONE
                    installButton.isEnabled = true

                    if (success) {
                        currentEmulator.installed = true
                        tvInstalled.text = getString(R.string.status_installed)
                        installButton.text = "Reinstall"

                        onDownloadComplete?.invoke()

                        notificationHelper.notifyDownloadComplete(
                            currentEmulator.name,
                            settingsManager.notificationsEnabled,
                            settingsManager.soundAlertsEnabled,
                        )
                    } else {
                        Toast.makeText(contextRef, "Failed to download/install ${currentEmulator.name}", Toast.LENGTH_LONG).show()
                    }
                }
            }

            updateButton.setOnClickListener {
                Toast.makeText(
                    context,
                    getString(R.string.toast_checking_updates, currentEmulator.name),
                    Toast.LENGTH_SHORT,
                ).show()

                val contextRef = requireContext().applicationContext
                GlobalScope.launch(Dispatchers.Main) {
                    val success = GithubApkDownloader.downloadAndInstall(contextRef, currentEmulator.name, currentEmulator.downloadUrl)
                    if (success) {
                        Toast.makeText(contextRef, "${currentEmulator.name} update installer launched", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        return view
    }
}
