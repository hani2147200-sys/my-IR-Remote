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
            transmitNecClean(code)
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

    private fun transmitNecClean(code: Long) {
        val pulses = ArrayList<Int>()
        pulses.add(9000)
        pulses.add(4500)

        for (i in 31 downTo 0) {
            pulses.add(560)
            val bit = (code shr i) and 1L
            pulses.add(if (bit == 1L) 1690 else 560)
        }
        pulses.add(560)
        irManager?.transmit(38000, pulses.toIntArray())
    }

    companion object {
        val TCL_CMD = mapOf(
            "POWER" to 0x2A,
            "MUTE" to 0x3F,
            "SOURCE" to 0x5C,
            "SETTINGS" to 0xF1,
            "VOICE" to 0x76,
            "INFO" to 0x3C,
            "UP" to 0x59,
            "DOWN" to 0x58,
            "LEFT" to 0x56,
            "RIGHT" to 0x57,
            "OK" to 0xF4,
            "BACK" to 0x27,
            "HOME" to 0x08,
            "MENU" to 0xE3,
            "VOL_UP" to 0x2F,
            "VOL_DOWN" to 0x2E,
            "CH_UP" to 0x2D,
            "CH_DOWN" to 0x2C,
            "NETFLIX" to 0x8D,
            "PRIME" to 0x8B,
            "YOUTUBE" to 0x8C,
            "TCL_CH" to 0x8A,
            "GUARD" to 0x89,
            "MEDIA" to 0x88
        )

        val GEANT_SETS: List<Map<String, Long>> = listOf(
            // Set 1: كود Géant 2000 HD / 2500 HD الأصلي (0x00FF12ED)
            mapOf(
                "POWER" to 0x00FF12EDL, "MUTE" to 0x00FF1AE5L, "INFO" to 0x00FF52ADL,
                "RED" to 0x00FF6897L, "GREEN" to 0x00FF9867L, "YELLOW" to 0x00FFB04FL, "BLUE" to 0x00FF30CFL,
                "UP" to 0x00FF06F9L, "DOWN" to 0x00FF8679L, "LEFT" to 0x00FF46B9L, "RIGHT" to 0x00FFC639L, "OK" to 0x00FF26D9L,
                "MENU" to 0x00FFA25DL, "EXIT" to 0x00FF22DDL, "VOL_UP" to 0x00FFC639L, "VOL_DOWN" to 0x00FF46B9L,
                "CH_UP" to 0x00FF06F9L, "CH_DOWN" to 0x00FF8679L, "0" to 0x00FF00FFL, "1" to 0x00FF807FL,
                "2" to 0x00FF40BFL, "3" to 0x00FFC03FL, "4" to 0x00FF20DFL, "5" to 0x00FFA05FL,
                "6" to 0x00FF609FL, "7" to 0x00FFE01FL, "8" to 0x00FF10EFL, "9" to 0x00FF906FL,
                "FAV" to 0x00FFE21DL, "TV_RADIO" to 0x00FF629DL
            ),
            // Set 2: كود Géant 2000 HD Plus / M4 Mini (0x807F02FD)
            mapOf(
                "POWER" to 0x807F02FDL, "MUTE" to 0x807F42BDL, "INFO" to 0x807FE21DL,
                "RED" to 0x807F6897L, "GREEN" to 0x807F9867L, "YELLOW" to 0x807FB04FL, "BLUE" to 0x807F30CFL,
                "UP" to 0x807F18E7L, "DOWN" to 0x807F4AB5L, "LEFT" to 0x807F10EFL, "RIGHT" to 0x807F5AA5L, "OK" to 0x807F38C7L,
                "MENU" to 0x807FA25DL, "EXIT" to 0x807F22DDL, "VOL_UP" to 0x807F906FL, "VOL_DOWN" to 0x807FE01FL,
                "CH_UP" to 0x807F629DL, "CH_DOWN" to 0x807FA857L, "0" to 0x807F00FFL, "1" to 0x807F30CFL,
                "2" to 0x807F18E7L, "3" to 0x807F7A85L, "4" to 0x807F10EFL, "5" to 0x807F38C7L,
                "6" to 0x807F5AA5L, "7" to 0x807F42BDL, "8" to 0x807F4AB5L, "9" to 0x807F52ADL,
                "FAV" to 0x807FF00FL, "TV_RADIO" to 0x807F7887L
            ),
            // Set 3: كود معالجات Ali / GX البديل (0x04FB02FD)
            mapOf(
                "POWER" to 0x04FB02FDL, "MUTE" to 0x04FB42BDL, "INFO" to 0x04FBE21DL,
                "RED" to 0x04FB6897L, "GREEN" to 0x04FB9867L, "YELLOW" to 0x04FBB04FL, "BLUE" to 0x04FB30CFL,
                "UP" to 0x04FB18E7L, "DOWN" to 0x04FB4AB5L, "LEFT" to 0x04FB10EFL, "RIGHT" to 0x04FB5AA5L, "OK" to 0x04FB38C7L,
                "MENU" to 0x04FBA25DL, "EXIT" to 0x04FB22DDL, "VOL_UP" to 0x04FB906FL, "VOL_DOWN" to 0x04FBE01FL,
                "CH_UP" to 0x04FB629DL, "CH_DOWN" to 0x04FBA857L, "0" to 0x04FB00FFL, "1" to 0x04FB30CFL,
                "2" to 0x04FB18E7L, "3" to 0x04FB7A85L, "4" to 0x04FB10EFL, "5" to 0x04FB38C7L,
                "6" to 0x04FB5AA5L, "7" to 0x04FB42BDL, "8" to 0x04FB4AB5L, "9" to 0x04FB52ADL,
                "FAV" to 0x04FBF00FL, "TV_RADIO" to 0x04FB7887L
            )
        )
    }
}
