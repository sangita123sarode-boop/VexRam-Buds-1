package com.vexram.buds

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 13, 20)
    private val panel = Color.rgb(24, 30, 42)
    private val accent = Color.rgb(72, 210, 160)
    private lateinit var audio: AudioManager
    private lateinit var volumeText: TextView
    private lateinit var deviceText: TextView
    private val requestCode = 77

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        audio = getSystemService(AUDIO_SERVICE) as AudioManager
        buildUi()
        refreshDevice()
    }

    private fun buildUi() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(bg)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 28)
        }
        scroll.addView(layout)

        val brand = TextView(this).apply {
            text = "VexRam Buds"
            textSize = 29f
            setTextColor(Color.WHITE)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        layout.addView(brand)
        layout.addView(label("SMART AUDIO CONTROL  •  VERSION 1.0", 11, accent))
        layout.addView(space(20))

        val deviceCard = card()
        deviceCard.addView(label("YOUR EARBUDS", 12, accent))
        deviceText = label("Checking paired Bluetooth devices…", 17, Color.WHITE)
        deviceCard.addView(deviceText)
        deviceCard.addView(space(10))
        deviceCard.addView(actionButton("Bluetooth settings / Pair earbuds") {
            startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
        })
        deviceCard.addView(actionButton("Refresh connection status") { refreshDevice() })
        layout.addView(deviceCard)
        layout.addView(space(14))

        val volumeCard = card()
        volumeCard.addView(label("PHONE MEDIA VOLUME", 12, accent))
        volumeText = label("", 18, Color.WHITE)
        volumeCard.addView(volumeText)
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val current = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        val seek = SeekBar(this).apply {
            this.max = max
            progress = current
            progressTintList = android.content.res.ColorStateList.valueOf(accent)
            thumbTintList = android.content.res.ColorStateList.valueOf(accent)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, p, 0)
                    updateVolume(p, max)
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        volumeCard.addView(seek)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(actionButton("− 10%") { changeVolume(-10) }, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(actionButton("+ 10%") { changeVolume(10) }, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(actionButton("Mute") { audio.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0); refreshVolume() },
            LinearLayout.LayoutParams(0, -2, 1f))
        volumeCard.addView(row)
        layout.addView(volumeCard)
        updateVolume(current, max)
        layout.addView(space(14))

        val tools = card()
        tools.addView(label("AUDIO TOOLS", 12, accent))
        tools.addView(actionButton("Open system sound / equalizer settings") {
            val intent = Intent(Settings.ACTION_SOUND_SETTINGS)
            try { startActivity(intent) } catch (_: Exception) {
                Toast.makeText(this, "Sound settings are not available on this phone.", Toast.LENGTH_SHORT).show()
            }
        })
        tools.addView(actionButton("Find supported audio effects") {
            Toast.makeText(this, "Audio effects depend on your phone, music player and earbuds. This app does not fake unsupported controls.", Toast.LENGTH_LONG).show()
        })
        layout.addView(tools)
        layout.addView(space(14))

        val note = card()
        note.addView(label("ABOUT NORD BUDS 2R", 12, accent))
        note.addView(label(
            "This app can control your phone's media volume and open Bluetooth pairing. Earbud battery, touch remapping, ANC and firmware controls require OnePlus-supported access; they are not exposed through standard Android Bluetooth APIs on every phone.",
            14, Color.LTGRAY
        ))
        layout.addView(note)
        layout.addView(space(18))
        layout.addView(label("Made with ❤️ for your audio setup", 12, Color.GRAY))
        setContentView(scroll)
    }

    private fun refreshDevice() {
        if (Build.VERSION.SDK_INT >= 31 &&
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT), requestCode)
            deviceText.text = "Bluetooth permission needed to check paired devices."
            return
        }
        try {
            val adapter = BluetoothAdapter.getDefaultAdapter()
            if (adapter == null) {
                deviceText.text = "Bluetooth is not available on this phone."
                return
            }
            if (!adapter.isEnabled) {
                deviceText.text = "Bluetooth is off. Turn it on and pair your earbuds."
                return
            }
            val matches = adapter.bondedDevices?.filter {
                it.name?.contains("Nord", true) == true ||
                it.name?.contains("OnePlus", true) == true
            } ?: emptyList()
            deviceText.text = if (matches.isNotEmpty()) {
                "Paired: " + matches.joinToString { it.name ?: "OnePlus earbuds" } +
                    "\nOpen Bluetooth settings to connect or disconnect."
            } else {
                "Nord Buds not found in paired devices. Pair them in Bluetooth settings first."
            }
        } catch (_: SecurityException) {
            deviceText.text = "Bluetooth permission was not granted."
        }
    }

    private fun changeVolume(percent: Int) {
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val now = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        val delta = kotlin.math.round(max * percent / 100f).toInt().coerceAtLeast(1)
        val next = (now + delta).coerceIn(0, max)
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
        refreshVolume()
    }

    private fun refreshVolume() {
        updateVolume(audio.getStreamVolume(AudioManager.STREAM_MUSIC),
            audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC))
    }

    private fun updateVolume(value: Int, max: Int) {
        val pct = if (max == 0) 0 else value * 100 / max
        volumeText.text = "$pct%  ($value / $max)"
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(16, 16, 16, 16)
        setBackgroundColor(panel)
    }
    private fun label(text: String, size: Int, color: Int) = TextView(this).apply {
        this.text = text
        textSize = size.toFloat()
        setTextColor(color)
        setPadding(0, 4, 0, 8)
    }
    private fun space(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, h) }
    private fun actionButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(43, 67, 73)))
        setOnClickListener { action() }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == this.requestCode) refreshDevice()
    }
}
