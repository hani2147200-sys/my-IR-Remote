package com.dz.tclgeantremote

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var ir: IrController
    private var geantSetIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ir = IrController(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0D0F12"))
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val tabsBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#181B20"))
            setPadding(24, 24, 24, 24)
        }

        val tabTcl = pillBtn("TCL TV", "#E53935", "#FFFFFF", 0, 115, 30f, 1f)
        val tabGeant = pillBtn("GÉANT M4", "#252930", "#9EA7B3", 0, 115, 30f, 1f)
        tabsBar.addView(tabTcl)
        tabsBar.addView(tabGeant)
        root.addView(tabsBar)

        val tclScroll = ScrollView(this)
        val tclOuter = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(30, 24, 30, 40)
        }

        val tclBody = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(36, 44, 36, 44)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1E2229"))
                cornerRadius = 90f
                setStroke(4, Color.parseColor("#383E4A"))
            }
            layoutParams = LinearLayout.LayoutParams(680, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        tclBody.addView(row(
            tclRound("⏻", "POWER", "#D32F2F", "#FFFFFF", 130),
            spaceW(50),
            tclRound("📥", "SOURCE", "#2C313A", "#FFFFFF", 130),
            spaceW(50),
            tclRound("⚙", "SETTINGS", "#2C313A", "#FFFFFF", 130)
        ))

        tclBody.addView(spaceH(28))

        tclBody.addView(row(
            tclRound("ⓘ", "INFO", "#2C313A", "#FFFFFF", 115),
            spaceW(45),
            tclRound("🎤", "VOICE", "#374151", "#60A5FA", 145),
            spaceW(45),
            tclRound("☰", "MENU", "#2C313A", "#FFFFFF", 115)
        ))

        tclBody.addView(spaceH(32))

        val dpadRing = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#2A2F38"))
                shape = GradientDrawable.OVAL
                setStroke(6, Color.parseColor("#4B5563"))
            }
            layoutParams = LinearLayout.LayoutParams(470, 470)
        }
        dpadRing.addView(tclRound("▲", "UP", "#00000000", "#E5E7EB", 125))
        dpadRing.addView(row(
            tclRound("◀", "LEFT", "#00000000", "#E5E7EB", 125),
            tclRound("OK", "OK", "#181B20", "#FFFFFF", 165),
            tclRound("▶", "RIGHT", "#00000000", "#E5E7EB", 125)
        ))
        dpadRing.addView(tclRound("▼", "DOWN", "#00000000", "#E5E7EB", 125))
        tclBody.addView(dpadRing)

        tclBody.addView(spaceH(32))

        tclBody.addView(row(
            tclRound("←", "BACK", "#2C313A", "#FFFFFF", 135),
            spaceW(45),
            tclRound("⌂", "HOME", "#2C313A", "#FFFFFF", 135),
            spaceW(45),
            tclRound("🔇", "MUTE", "#2C313A", "#FFFFFF", 135)
        ))

        tclBody.addView(spaceH(32))

        tclBody.addView(row(
            LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#2C313A"))
                    cornerRadius = 60f
                }
                addView(tclPill("VOL +", "VOL_UP", "#00000000", "#FFFFFF", 170, 115, 45f))
                addView(tclPill("VOL -", "VOL_DOWN", "#00000000", "#FFFFFF", 170, 115, 45f))
            },
            spaceW(120),
            LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#2C313A"))
                    cornerRadius = 60f
                }
                addView(tclPill("CH ▲", "CH_UP", "#00000000", "#FFFFFF", 170, 115, 45f))
                addView(tclPill("CH ▼", "CH_DOWN", "#00000000", "#FFFFFF", 170, 115, 45f))
            }
        ))

        tclBody.addView(spaceH(36))

        tclBody.addView(row(
            tclPill("NETFLIX", "NETFLIX", "#F3F4F6", "#E50914", 275, 88, 44f),
            spaceW(20),
            tclPill("prime video", "PRIME", "#F3F4F6", "#00A8E1", 275, 88, 44f)
        ))
        tclBody.addView(spaceH(16))
        tclBody.addView(row(
            tclPill("Guard", "GUARD", "#F3F4F6", "#10B981", 275, 88, 44f),
            spaceW(20),
            tclPill("Media", "MEDIA", "#F3F4F6", "#3B82F6", 275, 88, 44f)
        ))
        tclBody.addView(spaceH(16))
        tclBody.addView(row(
            tclPill("YouTube", "YOUTUBE", "#F3F4F6", "#FF0000", 275, 88, 44f),
            spaceW(20),
            tclPill("TCL", "TCL_CH", "#F3F4F6", "#DC2626", 275, 88, 44f)
        ))

        tclOuter.addView(tclBody)
        tclScroll.addView(tclOuter)
        root.addView(tclScroll)

        val geantScroll = ScrollView(this).apply { visibility = View.GONE }
        val geantOuter = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 20, 24, 40)
        }

        val btnSet = pillBtn("كود الجيون: Set 1 (اضغط لتجربة التالي)", "#1E293B", "#38BDF8", 680, 100, 25f, 0f)
        btnSet.setOnClickListener {
            geantSetIndex = (geantSetIndex + 1) % IrController.GEANT_SETS.size
            btnSet.text = "كود الجيون: Set ${geantSetIndex + 1} (اضغط لتجربة التالي)"
        }
        geantOuter.addView(btnSet)
        geantOuter.addView(spaceH(16))

        val geantBody = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(30, 36, 30, 36)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#181A1F"))
                cornerRadius = 70f
                setStroke(4, Color.parseColor("#32363F"))
            }
            layoutParams = LinearLayout.LayoutParams(680, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        geantBody.addView(row(
            gPill("⏻", "POWER", "#D32F2F", "#FFFFFF", 160, 100, 50f),
            spaceW(30),
            gPill("INFO", "INFO", "#2A2E37", "#FFFFFF", 160, 100, 50f),
            spaceW(30),
            gPill("MUTE", "MUTE", "#2A2E37", "#FFFFFF", 160, 100, 50f)
        ))
        geantBody.addView(spaceH(18))

        geantBody.addView(row(
            gPill("", "RED", "#E53935", "#FFFFFF", 130, 75, 25f),
            spaceW(16),
            gPill("", "GREEN", "#43A047", "#FFFFFF", 130, 75, 25f),
            spaceW(16),
            gPill("", "YELLOW", "#FDD835", "#000000", 130, 75, 25f),
            spaceW(16),
            gPill("", "BLUE", "#1E88E5", "#FFFFFF", 130, 75, 25f)
        ))
        geantBody.addView(spaceH(22))

        geantBody.addView(gPill("▲", "UP", "#2A2E37", "#FFFFFF", 140, 105, 35f))
        geantBody.addView(row(
            gPill("MENU", "MENU", "#2A2E37", "#FFFFFF", 145, 110, 35f),
            spaceW(12),
            gPill("◀", "LEFT", "#2A2E37", "#FFFFFF", 125, 110, 35f),
            spaceW(8),
            gPill("OK", "OK", "#374151", "#FFFFFF", 140, 120, 60f),
            spaceW(8),
            gPill("▶", "RIGHT", "#2A2E37", "#FFFFFF", 125, 110, 35f),
            spaceW(12),
            gPill("EXIT", "EXIT", "#2A2E37", "#FFFFFF", 145, 110, 35f)
        ))
        geantBody.addView(gPill("▼", "DOWN", "#2A2E37", "#FFFFFF", 140, 105, 35f))
        geantBody.addView(spaceH(22))

        geantBody.addView(row(
            gPill("VOL+", "VOL_UP", "#2A2E37", "#FFFFFF", 135, 95, 30f),
            spaceW(12),
            gPill("VOL-", "VOL_DOWN", "#2A2E37", "#FFFFFF", 135, 95, 30f),
            spaceW(24),
            gPill("CH+", "CH_UP", "#2A2E37", "#FFFFFF", 135, 95, 30f),
            spaceW(12),
            gPill("CH-", "CH_DOWN", "#2A2E37", "#FFFFFF", 135, 95, 30f)
        ))
        geantBody.addView(spaceH(22))

        val grid = GridLayout(this).apply { columnCount = 3 }
        val nums = listOf("1","2","3","4","5","6","7","8","9","FAV","0","TV/R")
        val keys = listOf("1","2","3","4","5","6","7","8","9","FAV","0","TV_RADIO")
                for (i in nums.indices) {
            val btn = gPill(nums[i], keys[i], "#23272F", "#FFFFFF", 185, 100, 28f)
            btn.layoutParams = GridLayout.LayoutParams().apply {
                width = 185
                height = 100
                setMargins(10, 10, 10, 10)
            }
            grid.addView(btn)
                }
                
        geantBody.addView(grid)
        geantOuter.addView(geantBody)
        geantScroll.addView(geantOuter)
        root.addView(geantScroll)

        tabTcl.setOnClickListener {
            tclScroll.visibility = View.VISIBLE
            geantScroll.visibility = View.GONE
            setPillColor(tabTcl, "#E53935", "#FFFFFF", 30f)
            setPillColor(tabGeant, "#252930", "#9EA7B3", 30f)
        }

        tabGeant.setOnClickListener {
            tclScroll.visibility = View.GONE
            geantScroll.visibility = View.VISIBLE
            setPillColor(tabGeant, "#1E88E5", "#FFFFFF", 30f)
                        setPillColor(tabTcl, "#252930", "#9EA7B3", 30f)
        }

        setContentView(root)
    }

    private fun pillBtn(label: String, bgHex: String, txtHex: String, w: Int, h: Int, radius: Float, weight: Float): TextView {
        return TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setPillColor(this, bgHex, txtHex, radius)
            layoutParams = LinearLayout.LayoutParams(w, h, weight).apply { setMargins(8, 4, 8, 4) }
        }
    }

    private fun setPillColor(tv: TextView, bgHex: String, txtHex: String, radius: Float) {
        tv.setTextColor(Color.parseColor(txtHex))
        tv.background = GradientDrawable().apply {
            setColor(Color.parseColor(bgHex))
            cornerRadius = radius
        }
    }

    private fun tclRound(label: String, key: String, bgHex: String, txtHex: String, size: Int): TextView {
        return pillBtn(label, bgHex, txtHex, size, size, size / 2f, 0f).apply {
            textSize = 18f
            setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                ir.sendTcl(key)
            }
        }
    }

    private fun tclPill(label: String, key: String, bgHex: String, txtHex: String, w: Int, h: Int, r: Float): TextView {
        return pillBtn(label, bgHex, txtHex, w, h, r, 0f).apply {
            setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                ir.sendTcl(key)
            }
        }
    }

    private fun gPill(label: String, key: String, bgHex: String, txtHex: String, w: Int, h: Int, r: Float): TextView {
        return pillBtn(label, bgHex, txtHex, w, h, r, 0f).apply {
            setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                ir.sendGeant(geantSetIndex, key)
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

    private fun spaceH(h: Int): View = View(this).apply { layoutParams = LinearLayout.LayoutParams(10, h) }
    private fun spaceW(w: Int): View = View(this).apply { layoutParams = LinearLayout.LayoutParams(w, 10) }
}

            
