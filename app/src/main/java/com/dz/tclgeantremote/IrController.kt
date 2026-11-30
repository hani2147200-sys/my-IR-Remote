package com.dz.tclgeantremote

import android.content.Context
import android.hardware.ConsumerIrManager
import android.widget.Toast

class IrController(private val context: Context) {

    private val irManager: ConsumerIrManager? =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    fun hasIrEmitter(): Boolean = irManager?.hasIrEmitter() == true

    fun sendTcl(key: String) {
        if (!hasIrEmitter()) {
            Toast.makeText(context, "مستشعر IR غير متوفر في هذا الهاتف", Toast.LENGTH_SHORT).show()
            return
        }
        TCL_CMD[key]?.let { cmd ->
            val invCmd = cmd.inv() and 0xFF
            val codeF = (0xF shl 20) or (cmd shl 12) or (0x0 shl 8) or invCmd
            transmitRca(codeF)
        }
    }

    private fun transmitRca(code: Int) {
        val pulses = ArrayList<Int>()
        pulses.add(3680)
        pulses.add(3680)

        for (i in 23 downTo 0) {
            pulses.add(460)
            val bit = (code shr i) and 1
            pulses.add(if (bit == 1) 1840 else 920)
        }
        pulses.add(460)
        val fullSignal = pulses + listOf(7360) + pulses
        irManager?.transmit(38700, fullSignal.toIntArray())
    }

    companion object {
        val TCL_CMD = mapOf(
            "POWER" to 0x2A,
            "SOURCE" to 0xA3,
            "SETTINGS" to 0xCF,
            "INFO" to 0x3C,
            "VOICE" to 0x5C,
            "MENU" to 0xEC,
            "UP" to 0x59,
            "DOWN" to 0x58,
            "LEFT" to 0x56,
            "RIGHT" to 0x57,
            "OK" to 0xF4,
            "BACK" to 0x27,
            "HOME" to 0x08,
            "MUTE" to 0x3F,
            "VOL_UP" to 0x2F,
            "VOL_DOWN" to 0x2E,
            "CH_UP" to 0x2D,
            "CH_DOWN" to 0x2C,
            "NETFLIX" to 0xEF,
            "PRIME" to 0xC1,
            "GUARD" to 0x7C,
            "MEDIA" to 0xFD,
            "YOUTUBE" to 0xE2,
            "TCL_CH" to 0xE3
        )
    }
}
