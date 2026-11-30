package com.dz.tclgeantremote

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var ir: IrController
    private var geantSetIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ir = IrController(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
        }

        val tabsBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(16, 16, 16, 16)
        }

        val tabTcl = createBtn("تلفاز TCL", "#E53935", 0, 130, 1f)
        val tabGeant = createBtn("Géant M4", "#333333", 0, 130, 1f)
        tabsBar.addView(tabTcl)
        tabsBar.addView(tabGeant)
        root.addView(tabsBar)

        val tclScroll = ScrollView(this)
        val tclBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(30, 40, 30, 40)
        }

        tclBox.addView(row(
            tclBtn("POWER", "POWER", "#D32F2F", 240, 140),
            tclBtn("INPUT", "SOURCE", "#2C2C2C", 240, 140),
            tclBtn("MUTE", "MUTE", "#2C2C2C", 240, 140)
        ))

        tclBox.addView(space(40))
        tclBox.addView(tclBtn("▲", "UP", "#333333", 200, 150))
        tclBox.addView(row(
            tclBtn("◀", "LEFT", "#333333", 180, 160),
            tclBtn("OK", "OK", "#424242", 210, 180),
            tclBtn("▶", "RIGHT", "#333333", 180, 160)
        ))
        tclBox.addView(tclBtn("▼", "DOWN", "#333333", 200, 150))

        tclBox.addView(space(40))
        tclBox.addView(row(
            tclBtn("BACK", "BACK", "#2C2C2C", 240, 135),
            tclBtn("HOME", "HOME", "#2C2C2C", 240, 135),
            tclBtn("MENU", "MENU", "#2C2C2C", 240, 135)
        ))

        tclBox.addView(space(30))
        tclBox.addView(row(
            tclBtn("VOL+", "VOL_UP", "#2C2C2C", 185, 135),
            tclBtn("VOL-", "VOL_DOWN", "#2C2C2C", 185, 135),
            tclBtn("CH+", "CH_UP", "#2C2C2C", 185, 135),
            tclBtn("CH-", "CH_DOWN", "#2C2C2C", 185, 135)
        ))

        tclBox.addView(space(40))
        tclBox.addView(row(
            tclBtn("NETFLIX", "NETFLIX", "#B71C1C", 360, 140),
            tclBtn("YouTube", "YOUTUBE", "#E53935", 360, 140)
        ))
        tclScroll.addView(tclBox)
        root.addView(tclScroll)

        val geantScroll = ScrollView(this).apply { visibility = View.GONE }
        val geantBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 24, 24, 40)
        }

        val btnSet = createBtn("كود الجيون: Set 1 (اضغط للتبديل)", "#263238", 850, 120, 0f)
        btnSet.setOnClickListener {
            geantSetIndex = (geantSetIndex + 1) % IrController.GEANT_SETS.size
            btnSet.text = "كود الجيون: Set ${geantSetIndex + 1} (اضغط للتبديل)"
        }
        geantBox.addView(btnSet)
        geantBox.addView(space(20))

        geantBox.addView(row(
            gBtn("POWER", "POWER", "#D32F2F", 240, 125),
            gBtn("INFO", "INFO", "#2C2C2C", 240, 125),
            gBtn("MUTE", "MUTE", "#2C2C2C", 240, 125)
        ))

        geantBox.addView(space(16))
        geantBox.addView(row(
            gBtn("", "RED", "#E53935", 180, 100),
            gBtn("", "GREEN", "#43A047", 180, 100),
            gBtn("", "YELLOW", "#FDD835", 180, 100),
            gBtn("", "BLUE", "#1E88E5", 180, 100)
        ))

        geantBox.addView(space(20))
        geantBox.addView(gBtn("▲", "UP", "#333333", 170, 125))
        geantBox.addView(row(
            gBtn("MENU", "MENU", "#2C2C2C", 180, 130),
            gBtn("◀", "LEFT", "#333333", 150, 140),
            gBtn("OK", "OK", "#424242", 170, 150),
            gBtn("▶", "RIGHT", "#333333", 150, 140),
            gBtn("EXIT", "EXIT", "#2C2C2C", 180, 130)
        ))
        geantBox.addView(gBtn("▼", "DOWN", "#333333", 170, 125))

        geantBox.addView(space(20))
        geantBox.addView(row(
            gBtn("VOL+", "VOL_UP", "#2C2C2C", 185, 115),
            gBtn("VOL-", "VOL_DOWN", "#2C2C2C", 185, 115),
            gBtn("CH+", "CH_UP", "#2C2C2C", 185, 115),
            gBtn("CH-", "CH_DOWN", "#2C2C2C", 185, 115)
        ))

        geantBox.addView(space(20))
        val grid = GridLayout(this).apply { columnCount = 3 }
        val nums = listOf("1","2","3","4","5","6","7","8","9","FAV","0","TV/R")
        val keys = listOf("1","2","3","4","5","6","7","8","9","FAV","0","TV_RADIO")
        for (i in nums.indices) {
            grid.addView(gBtn(nums[i], keys[i], "#262626", 245, 120))
        }
        geantBox.addView(grid)
        geantScroll.addView(geantBox)
        root.addView(geantScroll)

        tabTcl.setOnClickListener {
            tclScroll.visibility = View.VISIBLE
            geantScroll.visibility = View.GONE
            tabTcl.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E53935"))
            tabGeant.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#333333"))
        }

        tabGeant.setOnClickListener {
            tclScroll.visibility = View.GONE
            geantScroll.visibility = View.VISIBLE
            tabGeant.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#1E88E5"))
            tabTcl.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#333333"))
        }

        setContentView(root)
    }

    private fun createBtn(label: String, colorHex: String, w: Int, h: Int, weight: Float): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            backgroundTintList = ColorStateList.valueOf(Color.parseColor(colorHex))
            layoutParams = LinearLayout.LayoutParams(w, h, weight).apply { setMargins(8, 8, 8, 8) }
        }
    }

    private fun tclBtn(label: String, key: String, colorHex: String, w: Int, h: Int): Button {
        return createBtn(label, colorHex, w, h, 0f).apply {
            setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                IrController.TCL_CODES[key]?.let { code -> ir.sendNecHex(code) }
            }
        }
    }

    private fun gBtn(label: String, key: String, colorHex: String, w: Int, h: Int): Button {
        return createBtn(label, colorHex, w, h, 0f).apply {
            setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                IrController.GEANT_SETS[geantSetIndex][key]?.let { code -> ir.sendNecHex(code) }
            }
        }
    }

    private fun row(vararg views: View): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            views.forEach { addView(it) }
        }
    }

    private fun space(h: Int): View = View(this).apply { layoutParams = LinearLayout.LayoutParams(10, h) }
}
