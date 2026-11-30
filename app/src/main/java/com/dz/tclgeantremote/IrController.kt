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
            Toast.makeText(context, "مستشعر IR غير متوفر", Toast.LENGTH_SHORT).show()
            return
        }
        TCL_CMD[key]?.let { cmd ->
            val invCmd = cmd.inv() and 0xFF
            val codeF = (0xF shl 20) or (cmd shl 12) or (0x0 shl 8) or invCmd
            transmitRca(codeF)
        }
    }

    fun sendGeant(setIndex: Int, key: String) {
        if (!hasIrEmitter()) return
        GEANT_SETS[setIndex][key]?.let { code ->
            transmitNec(code, false)
            transmitNec(code, true)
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

    private fun transmitNec(code: Long, lsbFirst: Boolean) {
        val pulses = ArrayList<Int>()
        pulses.add(9000)
        pulses.add(4500)

        for (i in 0..31) {
            pulses.add(560)
            val bitIndex = if (lsbFirst) i else (31 - i)
            val bit = (code shr bitIndex) and 1L
            pulses.add(if (bit == 1L) 1690 else 560)
        }
        pulses.add(560)
        irManager?.transmit(38000, pulses.toIntArray())
    }

    companion object {
        val TCL_CMD = mapOf(
            "POWER" to 0x2A, "MUTE" to 0x3F, "SOURCE" to 0x5C, "SETTINGS" to 0x0E,
            "VOICE" to 0x89, "INFO" to 0xC3, "UP" to 0xA6, "DOWN" to 0xA7,
            "LEFT" to 0xA9, "RIGHT" to 0xA8, "OK" to 0x0B, "BACK" to 0xD8,
            "HOME" to 0xF7, "MENU" to 0x1C, "VOL_UP" to 0xD0, "VOL_DOWN" to 0xD1,
            "CH_UP" to 0xD2, "CH_DOWN" to 0xD3, "NETFLIX" to 0x72, "PRIME" to 0x74,
            "YOUTUBE" to 0x73, "TCL_CH" to 0x75, "GUARD" to 0x76, "MEDIA" to 0x77
        )

        val GEANT_SETS: List<Map<String, Long>> = listOf(
            // Set 1: كود Géant 2000 HD / 2500 HD الرسمي (0x01FE)
            mapOf(
                "POWER" to 0x01FE48B7L, "MUTE" to 0x01FE58A7L, "INFO" to 0x01FE7887L,
                "RED" to 0x01FE807FL, "GREEN" to 0x01FE40BFL, "YELLOW" to 0x01FEC03FL, "BLUE" to 0x01FE20DFL,
                "UP" to 0x01FE609FL, "DOWN" to 0x01FEE01FL, "LEFT" to 0x01FE10EFL, "RIGHT" to 0x01FE906FL, "OK" to 0x01FE50AFL,
                "MENU" to 0x01FED827L, "EXIT" to 0x01FE38C7L, "VOL_UP" to 0x01FE906FL, "VOL_DOWN" to 0x01FE10EFL,
                "CH_UP" to 0x01FE609FL, "CH_DOWN" to 0x01FEE01FL, "0" to 0x01FE00FFL, "1" to 0x01FE8877L,
                "2" to 0x01FE48B7L, "3" to 0x01FEC837L, "4" to 0x01FE28D7L, "5" to 0x01FEA857L,
                "6" to 0x01FE6897L, "7" to 0x01FEE817L, "8" to 0x01FE18E7L, "9" to 0x01FE9867L,
                "FAV" to 0x01FEF00FL, "TV_RADIO" to 0x01FEB04FL
            ),
            // Set 2: كود Géant 2000 HD Plus / Hybrid (0x00FF)
            mapOf(
                "POWER" to 0x00FF48B7L, "MUTE" to 0x00FF58A7L, "INFO" to 0x00FF7887L,
                "RED" to 0x00FF807FL, "GREEN" to 0x00FF40BFL, "YELLOW" to 0x00FFC03FL, "BLUE" to 0x00FF20DFL,
                "UP" to 0x00FF609FL, "DOWN" to 0x00FFE01FL, "LEFT" to 0x00FF10EFL, "RIGHT" to 0x00FF906FL, "OK" to 0x00FF50AFL,
                "MENU" to 0x00FFD827L, "EXIT" to 0x00FF38C7L, "VOL_UP" to 0x00FF906FL, "VOL_DOWN" to 0x00FF10EFL,
                "CH_UP" to 0x00FF609FL, "CH_DOWN" to 0x00FFE01FL, "0" to 0x00FF00FFL, "1" to 0x00FF8877L,
                "2" to 0x00FF48B7L, "3" to 0x00FFC837L, "4" to 0x00FF28D7L, "5" to 0x00FFA857L,
                "6" to 0x00FF6897L, "7" to 0x00FFE817L, "8" to 0x00FF18E7L, "9" to 0x00FF9867L,
                "FAV" to 0x00FFF00FL, "TV_RADIO" to 0x00FFB04FL
            ),
            // Set 3: كود Géant 2000 / Starsat 2000 (0x08F7)
            mapOf(
                "POWER" to 0x08F702FDL, "MUTE" to 0x08F742BDL, "INFO" to 0x08F7E21DL,
                "RED" to 0x08F76897L, "GREEN" to 0x08F79867L, "YELLOW" to 0x08F7B04FL, "BLUE" to 0x08F730CFL,
                "UP" to 0x08F718E7L, "DOWN" to 0x08F74AB5L, "LEFT" to 0x08F710EFL, "RIGHT" to 0x08F75AA5L, "OK" to 0x08F738C7L,
                "MENU" to 0x08F7A25DL, "EXIT" to 0x08F722DDL, "VOL_UP" to 0x08F7906FL, "VOL_DOWN" to 0x08F7E01FL,
                "CH_UP" to 0x08F7629DL, "CH_DOWN" to 0x08F7A857L, "0" to 0x08F76897L, "1" to 0x08F730CFL,
                "2" to 0x08F718E7L, "3" to 0x08F77A85L, "4" to 0x08F710EFL, "5" to 0x08F738C7L,
                "6" to 0x08F75AA5L, "7" to 0x08F742BDL, "8" to 0x08F74AB5L, "9" to 0x08F752ADL,
                "FAV" to 0x08F700FFL, "TV_RADIO" to 0x08F7807FL
            )
        )
    }
}
