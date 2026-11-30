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
        TCL_RCA_CODES[key]?.let { code24 ->
            transmitRca(code24)
        }
    }

    fun sendGeant(setIndex: Int, key: String) {
        if (!hasIrEmitter()) return
        GEANT_SETS[setIndex][key]?.let { code ->
            transmitNecWithRepeat(code)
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

    private fun transmitNecWithRepeat(code: Long) {
        val pulses = ArrayList<Int>()
        pulses.add(9000)
        pulses.add(4500)

        for (i in 31 downTo 0) {
            pulses.add(560)
            val bit = (code shr i) and 1L
            pulses.add(if (bit == 1L) 1690 else 560)
        }
        pulses.add(560)
        pulses.addAll(listOf(40000, 9000, 2250, 560))
        irManager?.transmit(38000, pulses.toIntArray())
    }

    companion object {
        val TCL_RCA_CODES = mapOf(
            "POWER" to 0xF2A0D5,
            "SOURCE" to 0xF5C0A3,
            "SETTINGS" to 0xF0E0F1,
            "VOICE" to 0xF89076,
            "INFO" to 0xFC303C,
            "UP" to 0xFA6059,
            "DOWN" to 0xFA7058,
            "LEFT" to 0xFA9056,
            "RIGHT" to 0xFA8057,
            "OK" to 0xF0B0F4,
            "BACK" to 0xFD8027,
            "HOME" to 0xFF7008,
            "MENU" to 0xF1C0E3,
            "VOL_UP" to 0xFD002F,
            "VOL_DOWN" to 0xFD102E,
            "MUTE" to 0xF3F0C0,
            "CH_UP" to 0xFD202D,
            "CH_DOWN" to 0xFD302C,
            "NETFLIX" to 0xF7208D,
            "PRIME" to 0xF7408B,
            "YOUTUBE" to 0xF7308C,
            "TCL_CH" to 0xF7508A,
            "GUARD" to 0xF76089,
            "MEDIA" to 0xF77088
        )

        val GEANT_SETS: List<Map<String, Long>> = listOf(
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
            mapOf(
                "POWER" to 0x04FB18E7L, "MUTE" to 0x04FB58A7L, "INFO" to 0x04FBB04FL,
                "RED" to 0x04FB8877L, "GREEN" to 0x04FBC837L, "YELLOW" to 0x04FB28D7L, "BLUE" to 0x04FBA857L,
                "UP" to 0x04FB609FL, "DOWN" to 0x04FBE01FL, "LEFT" to 0x04FB10EFL, "RIGHT" to 0x04FB906FL, "OK" to 0x04FB50AFL,
                "MENU" to 0x04FBD02FL, "EXIT" to 0x04FB30CFL, "VOL_UP" to 0x04FB906FL, "VOL_DOWN" to 0x04FB10EFL,
                "CH_UP" to 0x04FB609FL, "CH_DOWN" to 0x04FBE01FL, "0" to 0x04FB00FFL, "1" to 0x04FB807FL,
                "2" to 0x04FB40BFL, "3" to 0x04FBC03FL, "4" to 0x04FB20DFL, "5" to 0x04FBA05FL,
                "6" to 0x04FB609FL, "7" to 0x04FBE01FL, "8" to 0x04FB10EFL, "9" to 0x04FB906FL,
                "FAV" to 0x04FBF00FL, "TV_RADIO" to 0x04FB7887L
            ),
            mapOf(
                "POWER" to 0x08F702FDL, "MUTE" to 0x08F742BDL, "INFO" to 0x08F7E21DL,
                "RED" to 0x08F76897L, "GREEN" to 0x08F79867L, "YELLOW" to 0x08F7B04FL, "BLUE" to 0x08F730CFL,
                "UP" to 0x08F718E7L, "DOWN" to 0x08F74AB5L, "LEFT" to 0x08F710EFL, "RIGHT" to 0x08F75AA5L, "OK" to 0x08F738C7L,
                "MENU" to 0x08F7A25DL, "EXIT" to 0x08F722DDL, "VOL_UP" to 0x08F7906FL, "VOL_DOWN" to 0x08F7E01FL,
                "CH_UP" to 0x08F7629DL, "CH_DOWN" to 0x08F7A857L, "0" to 0x08F76897L, "1" to 0x08F730CFL,
                "2" to 0x08F718E7L, "3" to 0x08F77A85L, "4" to 0x08F710EFL, "5" to 0x08F738C7L,
                "6" to 0x08F75AA5L, "7" to 0x08F742BDL, "8" to 0x08F74AB5L, "9" to 0x08F752ADL,
                "FAV" to 0x08F700FFL, "TV_RADIO" to 0x08F7807FL
            ),
            mapOf(
                "POWER" to 0x40BF48B7L, "MUTE" to 0x40BF08F7L, "INFO" to 0x40BFB04FL,
                "RED" to 0x40BF8877L, "GREEN" to 0x40BFC837L, "YELLOW" to 0x40BF28D7L, "BLUE" to 0x40BFA857L,
                "UP" to 0x40BF609FL, "DOWN" to 0x40BFE01FL, "LEFT" to 0x40BF10EFL, "RIGHT" to 0x40BF906FL, "OK" to 0x40BF50AFL,
                "MENU" to 0x40BFD02FL, "EXIT" to 0x40BF30CFL, "VOL_UP" to 0x40BF906FL, "VOL_DOWN" to 0x40BF10EFL,
                "CH_UP" to 0x40BF609FL, "CH_DOWN" to 0x40BFE01FL, "0" to 0x40BF00FFL, "1" to 0x40BF807FL,
                "2" to 0x40BF40BFL, "3" to 0x40BFC03FL, "4" to 0x40BF20DFL, "5" to 0x40BFA05FL,
                "6" to 0x40BF609FL, "7" to 0x40BFE01FL, "8" to 0x40BF10EFL, "9" to 0x40BF906FL,
                "FAV" to 0x40BFF00FL, "TV_RADIO" to 0x40BF7887L
            )
        )
    }
}
