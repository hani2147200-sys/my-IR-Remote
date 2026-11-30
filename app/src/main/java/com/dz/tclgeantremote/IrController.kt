package com.dz.tclgeantremote

import android.content.Context
import android.hardware.ConsumerIrManager
import android.widget.Toast

class IrController(private val context: Context) {

    private val irManager: ConsumerIrManager? =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    fun hasIrEmitter(): Boolean {
        return irManager?.hasIrEmitter() == true
    }

    fun sendNecHex(hexCode: Long) {
        if (!hasIrEmitter()) {
            Toast.makeText(context, "مستشعر IR غير متوفر في الهاتف", Toast.LENGTH_SHORT).show()
            return
        }
        val pattern = hexToNecPattern(hexCode)
        irManager?.transmit(38000, pattern)
    }

    private fun hexToNecPattern(code: Long): IntArray {
        val pulses = ArrayList<Int>()
        pulses.add(9000)
        pulses.add(4500)

        for (i in 31 downTo 0) {
            pulses.add(560)
            val bit = (code shr i) and 1L
            if (bit == 1L) {
                pulses.add(1690)
            } else {
                pulses.add(560)
            }
        }
        pulses.add(560)
        return pulses.toIntArray()
    }

    companion object {
        val TCL_CODES = mapOf(
            "POWER" to 0x57E3E817L, "MUTE" to 0x57E3F00FL, "SOURCE" to 0x57E348B7L,
            "UP" to 0x57E39867L, "DOWN" to 0x57E3CC33L, "LEFT" to 0x57E37887L,
            "RIGHT" to 0x57E3B847L, "OK" to 0x57E358A7L, "BACK" to 0x57E36699L,
            "HOME" to 0x57E34AB5L, "MENU" to 0x57E38679L, "VOL_UP" to 0x57E3A857L,
            "VOL_DOWN" to 0x57E328D7L, "CH_UP" to 0x57E308F7L, "CH_DOWN" to 0x57E38877L,
            "NETFLIX" to 0x57E3C639L, "YOUTUBE" to 0x57E32AD5L
        )

        val GEANT_SETS: List<Map<String, Long>> = listOf(
            mapOf(
                "POWER" to 0x00FF02FDL, "MUTE" to 0x00FF42BDL, "INFO" to 0x00FFE21DL,
                "RED" to 0x00FF6897L, "GREEN" to 0x00FF9867L, "YELLOW" to 0x00FFB04FL, "BLUE" to 0x00FF30CFL,
                "UP" to 0x00FF18E7L, "DOWN" to 0x00FF4AB5L, "LEFT" to 0x00FF10EFL, "RIGHT" to 0x00FF5AA5L, "OK" to 0x00FF38C7L,
                "MENU" to 0x00FFA25DL, "EXIT" to 0x00FF22DDL, "VOL_UP" to 0x00FF906FL, "VOL_DOWN" to 0x00FFE01FL,
                "CH_UP" to 0x00FF629DL, "CH_DOWN" to 0x00FFA857L, "0" to 0x00FF6897L, "1" to 0x00FF30CFL,
                "2" to 0x00FF18E7L, "3" to 0x00FF7A85L, "4" to 0x00FF10EFL, "5" to 0x00FF38C7L,
                "6" to 0x00FF5AA5L, "7" to 0x00FF42BDL, "8" to 0x00FF4AB5L, "9" to 0x00FF52ADL,
                "FAV" to 0x00FF00FFL, "TV_RADIO" to 0x00FF807FL
            ),
            mapOf(
                "POWER" to 0x04FB48B7L, "MUTE" to 0x04FB08F7L, "INFO" to 0x04FBB04FL,
                "RED" to 0x04FB8877L, "GREEN" to 0x04FBC837L, "YELLOW" to 0x04FB28D7L, "BLUE" to 0x04FBA857L,
                "UP" to 0x04FB609FL, "DOWN" to 0x04FBE01FL, "LEFT" to 0x04FB10EFL, "RIGHT" to 0x04FB906FL, "OK" to 0x04FB50AFL,
                "MENU" to 0x04FBD02FL, "EXIT" to 0x04FB30CFL, "VOL_UP" to 0x04FB906FL, "VOL_DOWN" to 0x04FB10EFL,
                "CH_UP" to 0x04FB609FL, "CH_DOWN" to 0x04FBE01FL, "0" to 0x04FB00FFL, "1" to 0x04FB807FL,
                "2" to 0x04FB40BFL, "3" to 0x04FBC03FL, "4" to 0x04FB20DFL, "5" to 0x04FBA05FL,
                "6" to 0x04FB609FL, "7" to 0x04FBE01FL, "8" to 0x04FB10EFL, "9" to 0x04FB906FL,
                "FAV" to 0x04FBF00FL, "TV_RADIO" to 0x04FB7887L
            ),
            mapOf(
                "POWER" to 0x807F807FL, "MUTE" to 0x807F40BFL, "INFO" to 0x807FF807L,
                "RED" to 0x807F20DFL, "GREEN" to 0x807FA05FL, "YELLOW" to 0x807F609FL, "BLUE" to 0x807FE01FL,
                "UP" to 0x807F58A7L, "DOWN" to 0x807FD827L, "LEFT" to 0x807F9867L, "RIGHT" to 0x807F18E7L, "OK" to 0x807FB847L,
                "MENU" to 0x807F38C7L, "EXIT" to 0x807F7887L, "VOL_UP" to 0x807F18E7L, "VOL_DOWN" to 0x807F9867L,
                "CH_UP" to 0x807F58A7L, "CH_DOWN" to 0x807FD827L, "0" to 0x807F00FFL, "1" to 0x807F8877L,
                "2" to 0x807F48B7L, "3" to 0x807FC837L, "4" to 0x807F28D7L, "5" to 0x807FA857L,
                "6" to 0x807F6897L, "7" to 0x807FE817L, "8" to 0x807F10EFL, "9" to 0x807F906FL,
                "FAV" to 0x807F50AFL, "TV_RADIO" to 0x807FD02FL
            )
        )
    }
}
