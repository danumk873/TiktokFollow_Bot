package com.autoengage

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var whitelistInput: EditText
    private lateinit var delayInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("autoengage", Context.MODE_PRIVATE)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        layout.addView(TextView(this).apply {
            text = "AutoEngage — Otomasi Interaksi TikTok"
            textSize = 18f
        })

        layout.addView(TextView(this).apply {
            text = "Whitelist username (pisahkan dengan koma, tanpa @):"
            textSize = 14f
        })

        whitelistInput = EditText(this).apply {
            hint = "user1,user2,user3"
            setText(prefs.getString("whitelist", ""))
        }
        layout.addView(whitelistInput)

        layout.addView(TextView(this).apply {
            text = "Jeda aksi minimum (ms):"
            textSize = 14f
        })

        delayInput = EditText(this).apply {
            hint = "4000"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(prefs.getInt("delay", 4000).toString())
        }
        layout.addView(delayInput)

        layout.addView(Button(this).apply {
            text = "Simpan Pengaturan"
            setOnClickListener {
                val wl = whitelistInput.text.toString().trim().lowercase()
                val delay = delayInput.text.toString().toIntOrNull() ?: 4000
                prefs.edit()
                    .putString("whitelist", wl)
                    .putInt("delay", delay)
                    .apply()
                Toast.makeText(this@MainActivity, "Tersimpan", Toast.LENGTH_SHORT).show()
            }
        })

        layout.addView(Button(this).apply {
            text = "Buka Aksesibilitas"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        })

        layout.addView(TextView(this).apply {
            text = "Aktifkan AutoEngage di menu Accessibility, lalu buka TikTok."
            textSize = 13f
        })

        setContentView(layout)
    }
}
