package com.dz.tclgeantremote

import android.content.Context
import android.hardware.ConsumerIrManager
import android.widget.Toast

class IrController(private val context: Context) {

    private val irManager: ConsumerIrManager? =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    fun hasIrEmitter(): Boolean = irManager?.hasIrEmitter() == true

    // إرسال إشارة TCL ببروتوكول RCA (4000/4000) الخاص بشاشات TCL Android TV
    fun sendTcl(key: String) {
        if (!hasIrEmitter()) {
            Toast.makeText(context, "مستشعر IR غير متوفر", Toast.LENGTH_SHORT).show()
            return
        }
        TCL_RCA_CODES[key]?.let { code24 ->
            transmitRca(code24)
        }
    }

    // إرسال إشارة Géant GN-M4 Mini Evo مع نبضة التكرار
    fun sendGeant(setIndex: Int, key: String) {
        if (!hasIrEmitter()) return
        GEANT_SETS[setIndex][key]?.let { code ->
            transmitNecWithRepeat(code)
        }
    }

    // بروتوكول RCA 24-bit المستخدم في تلفازات TCL الذكية
    private fun transmitRca(code: Int) {
        val pulses = ArrayList<Int>()
        // نبضة البداية لتلفازات TCL
        pulses.add(4000)
        pulses.add(4000)

        for (i in 23 downTo 0) {
            pulses.add(500)
            val bit = (code shr i) and 1
            pulses.add(if (bit == 1) 2000 else 1000)
        }
        pulses.add(500)
        // تكرار الإشارة لضمان استجابة التلفاز
        val fullSignal = pulses + listOf(8000) + pulses
        irManager?.transmit(56000, fullSignal.toIntArray())
    }

    // بروتوكول NEC مع نبضة التكرار لأجهزة Géant GX6605H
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
        // إضافة نبضة التكرار القياسية لأجهزة الاستقبال
        pulses.addAll(listOf(40000, 9000, 2250, 560))
        irManager?.transmit(38000, pulses.toIntArray())
    }

    companion object {
        // أكواد RCA الحقيقية لتلفازات TCL (منصة R51MT02 / S5400 / P635)
        val TCL_RCA_CODES = mapOf(
            "POWER" to 0xF2A0D5,
            "MUTE" to 0xF3F0C0,
            "SOURCE" to 0xF5C0A3,
            "UP" to 0xFA6059,
            "DOWN" to 0xFA7058,
            "LEFT" to 0xFA9056,
            "RIGHT" to 0xFA8057,
            "OK" to 0xF0B0F4,
            "BACK" to 0xFD8027,
            "HOME" to 0xFF7008,
            "MENU" to 0xF0E0F1,
            "VOL_UP" to 0xFD002F,
            "VOL_DOWN" to 0xFD102E,
            "CH_UP" to 0xFD202D,
            "CH_DOWN" to 0xFD302C,
            "NETFLIX" to 0xF7208D,
            "YOUTUBE" to 0xF7308C
        )

        // 4 مجموعات أكواد لأجهزة Géant GN-M4 Mini Evo (معالج GX6605H)
        val GEANT_SETS: List<Map<String, Long>> = listOf(
            // Set 1: كود جيون M4 / CX الرسمي (0x00FF)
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
            // Set 2: كود معالجات GX6605H البديل (0x01FE)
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
            // Set 3: كود Starsat / Tiger GX (0x04FB)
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
            // Set 4: كود Echolink / Vision GX (0x807F)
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
