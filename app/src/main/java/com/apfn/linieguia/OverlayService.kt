package com.apfn.linieguia

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var linea: View? = null
    private lateinit var params: WindowManager.LayoutParams

    private val receptor = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val color = getSharedPreferences("guia", MODE_PRIVATE)
                .getInt("color", Color.RED)
            linea?.setBackgroundColor(color)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val color = getSharedPreferences("guia", MODE_PRIVATE)
            .getInt("color", Color.RED)

        linea = View(this).apply {
            setBackgroundColor(color)
        }

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            8,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 500
        }

        var inicioY = 0
        var toqueY = 0f

        linea?.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    inicioY = params.y
                    toqueY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.y = inicioY + (event.rawY - toqueY).toInt()
                    windowManager.updateViewLayout(linea, params)
                    true
                }
                else -> false
            }
        }

        windowManager.addView(linea, params)

        val filtro = IntentFilter("com.apfn.linieguia.CAMBIO_COLOR")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receptor, filtro, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(receptor, filtro)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try { unregisterReceiver(receptor) } catch (e: Exception) {}
        linea?.let { windowManager.removeView(it) }
        linea = null
    }
}
