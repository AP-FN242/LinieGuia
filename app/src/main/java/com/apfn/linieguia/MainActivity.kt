package com.apfn.linieguia

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("guia", MODE_PRIVATE)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val titulo = TextView(this).apply {
            text = "LinieGuia"
            textSize = 28f
            gravity = Gravity.CENTER
        }
        layout.addView(titulo)

        val info = TextView(this).apply {
            text = "Elige un color y activa la línea.\nPuedes arrastrarla sobre cualquier app."
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }
        layout.addView(info)

        val colores = listOf(
            "Rojo" to Color.RED,
            "Verde" to Color.GREEN,
            "Azul" to Color.BLUE,
            "Amarillo" to Color.YELLOW,
            "Negro" to Color.BLACK,
            "Blanco" to Color.WHITE
        )

        for ((nombre, color) in colores) {
            val boton = Button(this).apply {
                text = nombre
                setOnClickListener {
                    prefs.edit().putInt("color", color).apply()
                    Toast.makeText(this@MainActivity, "Color: $nombre", Toast.LENGTH_SHORT).show()
                    sendBroadcast(Intent("com.apfn.linieguia.CAMBIO_COLOR"))
                }
            }
            layout.addView(boton)
        }

        val activar = Button(this).apply {
            text = "ACTIVAR LÍNEA"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                    Toast.makeText(this@MainActivity, "Activa 'Mostrar sobre otras apps' y vuelve", Toast.LENGTH_LONG).show()
                } else {
                    startService(Intent(this@MainActivity, OverlayService::class.java))
                }
            }
        }
        layout.addView(activar)

        val detener = Button(this).apply {
            text = "DETENER LÍNEA"
            setOnClickListener {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
            }
        }
        layout.addView(detener)

        setContentView(layout)
    }
}
