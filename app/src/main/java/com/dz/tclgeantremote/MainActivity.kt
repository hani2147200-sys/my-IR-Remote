package com.dz.tclgeantremote

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var ir: IrController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ir = IrController(this)

        findViewById<View>(R.id.remoteBody).background = roundedBox("#1E222B", 36f)
        findViewById<View>(R.id.dpadContainer).background = roundedBox("#262B36", 999f)
        findViewById<View>(R.id.volContainer).background = roundedBox("#282D38", 28f)
        findViewById<View>(R.id.chContainer).background = roundedBox("#282D38", 28f)

        listOf(
            R.id.btnSource, R.id.btnSettings, R.id.btnInfo,
            R.id.btnVoice, R.id.btnMenu, R.id.btnBack,
            R.id.btnHome, R.id.btnMute
        ).forEach { id ->
            findViewById<View>(id).background = roundedBox("#2C323F", 999f)
        }

        findViewById<View>(R.id.btnPower).background = roundedBox("#DC2626", 999f)
        findViewById<View>(R.id.btnOk).background = roundedBox("#181B22", 999f)

        listOf(
            R.id.btnNetflix, R.id.btnPrime, R.id.btnGuard,
            R.id.btnMedia, R.id.btnYoutube, R.id.btnTcl
        ).forEach { id ->
            findViewById<View>(id).background = roundedBox("#FFFFFF", 999f)
        }

        val keyMap = mapOf(
            R.id.btnPower to "POWER",
            R.id.btnSource to "SOURCE",
            R.id.btnSettings to "SETTINGS",
            R.id.btnInfo to "INFO",
            R.id.btnVoice to "VOICE",
            R.id.btnMenu to "MENU",
            R.id.btnUp to "UP",
            R.id.btnDown to "DOWN",
            R.id.btnLeft to "LEFT",
            R.id.btnRight to "RIGHT",
            R.id.btnOk to "OK",
            R.id.btnBack to "BACK",
            R.id.btnHome to "HOME",
            R.id.btnMute to "MUTE",
            R.id.btnVolUp to "VOL_UP",
            R.id.btnVolDown to "VOL_DOWN",
            R.id.btnChUp to "CH_UP",
            R.id.btnChDown to "CH_DOWN",
            R.id.btnNetflix to "NETFLIX",
            R.id.btnPrime to "PRIME",
            R.id.btnGuard to "GUARD",
            R.id.btnMedia to "MEDIA",
            R.id.btnYoutube to "YOUTUBE",
            R.id.btnTcl to "TCL_CH"
        )

        keyMap.forEach { (viewId, cmdKey) ->
            findViewById<View>(viewId).setOnClickListener { v ->
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                ir.sendTcl(cmdKey)
            }
        }
    }

    private fun roundedBox(hex: String, radiusDp: Float): GradientDrawable {
        val density = resources.displayMetrics.density
        return GradientDrawable().apply {
            setColor(Color.parseColor(hex))
            cornerRadius = radiusDp * density
        }
    }
}
