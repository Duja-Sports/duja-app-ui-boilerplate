package com.duja.uiboilerplate.feature.youtube

import android.app.Activity
import android.app.Dialog
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import com.duja.uiboilerplate.core.ui.SheetKit
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * StreamUrlDialog shell rebuilt in Kotlin, layout only.
 * Strategy: 3 mode panels (Linked / YouTube RTMP / Custom) switched by the
 * radio bar — portrait = horizontal 3-way bar, landscape = vertical rail.
 * SAVE in RTMP modes shows the old "Save Empty URL?" confirm (keys empty in
 * preview); Linked SAVE just dismisses. No URL saving this phase.
 * Window: portrait 95%x88%, landscape 94%x94%.
 */
object StreamUrlSheet {

    enum class Mode(val labelPortrait: String, val label: String, val tint: Int, val rightTitle: String) {
        LINKED("YouTube\nLinked", "YouTube Linked", 0xFF00BCD4.toInt(), "LINKED YOUTUBE STREAMING"),
        YT_RTMP("YouTube\nRTMP", "YouTube RTMP", 0xFF4CAF50.toInt(), "YOUTUBE RTMP STREAMING"),
        CUSTOM("Custom\nRTMP", "Custom RTMP", 0xFFFFA726.toInt(), "CUSTOM RTMP / RTMPS")
    }

    fun show(
        act: Activity,
        mode: Mode = Mode.YT_RTMP,
        linkedState: LinkedPanel.LinkedState = LinkedPanel.LinkedState.GUEST
    ): Dialog {
        val c = act
        val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        var current = mode
        var dlg: Dialog? = null
        // Rebuild holder: radio listener is defined before buildRoot() below.
        val rebuild = object { var fn: () -> Unit = {} }

        fun save() {
            if (current == Mode.LINKED) {
                dlg?.dismiss()
            } else {
                SheetKit.confirm(
                    act, "Save Empty URL?",
                    "You are about to save an empty stream URL. This means you won't be able to go live until you configure a URL.\n\nDo you want to continue?",
                    positive = "OK", negative = "Cancel"
                ) { dlg?.dismiss() }
            }
        }

        fun saveButton(fullWidth: Boolean): TextView = TextView(c).apply {
            text = "SAVE"
            setTextColor(Color.BLACK)
            textSize = if (landscape) 15f else 14f
            typeface = UiTheme.ROBOTO_BOLD
            gravity = Gravity.CENTER
            background = UiTheme.roundedBg(c, UiTheme.SHEET_GREEN, 10)
            if (landscape) setPadding(UiTheme.dp(c, 16), UiTheme.dp(c, 12), UiTheme.dp(c, 16), UiTheme.dp(c, 12))
            else setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 11), UiTheme.dp(c, 14), UiTheme.dp(c, 11))
            layoutParams = if (fullWidth) LinearLayout.LayoutParams(-1, -2)
                           else LinearLayout.LayoutParams(0, -2, 1f)
            isClickable = true
            setOnClickListener { save() }
        }

        fun cancelButton(fullWidth: Boolean): TextView = TextView(c).apply {
            text = "CANCEL"
            setTextColor(UiTheme.SHEET_TEXT_SEC)
            textSize = if (landscape) 12f else 14f
            gravity = Gravity.CENTER
            background = UiTheme.roundedBg(c, 0x22FFFFFF, 10, 0x38FFFFFF, 1)
            if (landscape) setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 8), UiTheme.dp(c, 14), UiTheme.dp(c, 8))
            else setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 11), UiTheme.dp(c, 14), UiTheme.dp(c, 11))
            layoutParams = if (fullWidth) LinearLayout.LayoutParams(-2, -2)
                           else LinearLayout.LayoutParams(0, -2, 1f)
            isClickable = true
            setOnClickListener { dlg?.dismiss() }
        }

        fun radioBar(): View {
            // Landscape: vertical full-width rows in the left rail.
            // Portrait (user: like the old top screenshot, NOT vertical):
            // horizontal 3-column bar, custom columns (circle + 2-line label)
            // so labels fit at 11.5sp without mid-word wrapping.
            val container = LinearLayout(c).apply {
                background = UiTheme.roundedBg(c, 0x15FFFFFF, 10)
                val p = 6
                setPadding(UiTheme.dp(c, p), UiTheme.dp(c, p), UiTheme.dp(c, p), UiTheme.dp(c, p))
            }
            fun select(m: Mode) {
                if (m != current) {
                    current = m
                    rebuild.fn()
                }
            }
            if (landscape) {
                val group = RadioGroup(c).apply {
                    orientation = LinearLayout.VERTICAL
                }
                Mode.entries.forEach { m ->
                    group.addView(RadioButton(c).apply {
                        tag = m
                        text = m.label
                        setTextColor(0xEEFFFFFF.toInt())
                        buttonTintList = ColorStateList.valueOf(m.tint)
                        textSize = 14f
                        maxLines = 1
                        ellipsize = TextUtils.TruncateAt.END
                        setPadding(UiTheme.dp(c, 8), UiTheme.dp(c, 7), UiTheme.dp(c, 4), UiTheme.dp(c, 7))
                        layoutParams = RadioGroup.LayoutParams(-1, -2)
                        isChecked = m == current
                    })
                }
                group.setOnCheckedChangeListener { rg, _ ->
                    for (i in 0 until rg.childCount) {
                        val rb = rg.getChildAt(i) as? RadioButton ?: continue
                        if (rb.isChecked) {
                            (rb.tag as? Mode)?.let { select(it) }
                            break
                        }
                    }
                }
                container.addView(group)
            } else {
                val row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
                Mode.entries.forEach { m ->
                    val radio = RadioButton(c).apply {
                        buttonTintList = ColorStateList.valueOf(m.tint)
                        setPadding(0, 0, 0, 0)
                        minimumWidth = 0
                        isChecked = m == current
                        isFocusable = false
                        layoutParams = LinearLayout.LayoutParams(
                            UiTheme.dp(c, 26), UiTheme.dp(c, 26)
                        )
                    }
                    val labelView = TextView(c).apply {
                        text = m.labelPortrait
                        setTextColor(0xEEFFFFFF.toInt())
                        textSize = 11.5f
                        setLineSpacing(0f, 0.95f)
                        maxLines = 2
                        layoutParams = LinearLayout.LayoutParams(-2, -2).apply {
                            marginStart = UiTheme.dp(c, 4)
                        }
                    }
                    row.addView(LinearLayout(c).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL or Gravity.CENTER_HORIZONTAL
                        setPadding(UiTheme.dp(c, 4), UiTheme.dp(c, 4), UiTheme.dp(c, 4), UiTheme.dp(c, 4))
                        addView(radio)
                        addView(labelView)
                        layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                        isClickable = true
                        setOnClickListener { select(m) }
                    })
                }
                container.addView(row, LinearLayout.LayoutParams(-1, -2))
            }
            return container
        }

        fun panel(): View = when (current) {
            Mode.LINKED -> LinkedPanel.build(c, linkedState) {
                ScheduleProgressSheet.show(act, ScheduleProgressSheet.State.SUCCESS)
            }
            Mode.YT_RTMP -> YtRtmpPanel.build(c)
            Mode.CUSTOM -> CustomPanel.build(c)
        }

        fun rightPanel(withCancel: Boolean): View {
            val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            val header = LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(
                    UiTheme.dp(c, 12),
                    UiTheme.dp(c, if (landscape) 2 else 10),
                    UiTheme.dp(c, 4), UiTheme.dp(c, 6)
                )
                addView(TextView(c).apply {
                    text = current.rightTitle
                    setTextColor(Color.WHITE)
                    textSize = if (landscape) 14f else 13f
                    typeface = UiTheme.ROBOTO_BOLD
                    letterSpacing = 0.08f
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                })
                if (withCancel) addView(cancelButton(fullWidth = true))
            }
            col.addView(header)
            col.addView(SheetKit.divider(c))
            val scroll = ScrollView(c).apply {
                isFillViewport = true
                val body = panel().apply {
                    setPadding(UiTheme.dp(c, 12), UiTheme.dp(c, 8), UiTheme.dp(c, 12), UiTheme.dp(c, 8))
                }
                addView(body, android.view.ViewGroup.LayoutParams(-1, -2))
            }
            col.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
            return col
        }

        fun buildRoot(): View {
            val root = SheetKit.sheetRoot(c, padDp = if (landscape) 12 else 10, horizontal = landscape)
            if (landscape) {
                val left = LinearLayout(c).apply {
                    orientation = LinearLayout.VERTICAL
                    addView(SheetKit.title(c, "STREAM URL").apply {
                        setPadding(0, 0, 0, UiTheme.dp(c, 10))
                    })
                    addView(radioBar())
                    addView(View(c).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) })
                    addView(saveButton(fullWidth = true))
                }
                root.addView(left, LinearLayout.LayoutParams(0, -1, 0.31f))
                root.addView(View(c).apply {
                    setBackgroundColor(0x18FFFFFF)
                    layoutParams = LinearLayout.LayoutParams(UiTheme.dp(c, 1), -1).apply {
                        marginStart = UiTheme.dp(c, 4); marginEnd = UiTheme.dp(c, 4)
                    }
                })
                root.addView(rightPanel(withCancel = true), LinearLayout.LayoutParams(0, -1, 0.69f))
            } else {
                val left = LinearLayout(c).apply {
                    orientation = LinearLayout.VERTICAL
                    addView(SheetKit.title(c, "STREAM URL").apply {
                        setPadding(0, 0, 0, UiTheme.dp(c, 6))
                    })
                    addView(radioBar())
                }
                root.addView(left, LinearLayout.LayoutParams(-1, -2))
                root.addView(View(c).apply {
                    setBackgroundColor(0x18FFFFFF)
                    layoutParams = LinearLayout.LayoutParams(-1, UiTheme.dp(c, 1)).apply {
                        marginStart = UiTheme.dp(c, 4); marginEnd = UiTheme.dp(c, 4)
                        topMargin = UiTheme.dp(c, 6)
                    }
                })
                root.addView(rightPanel(withCancel = false), LinearLayout.LayoutParams(-1, 0, 1f))
                root.addView(SheetKit.divider(c))
                val bottomBar = LinearLayout(c).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(UiTheme.dp(c, 6), UiTheme.dp(c, 10), UiTheme.dp(c, 6), UiTheme.dp(c, 4))
                    addView(cancelButton(fullWidth = false))
                    addView(saveButton(fullWidth = false).apply {
                        layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { marginStart = UiTheme.dp(c, 10) }
                    })
                }
                root.addView(bottomBar)
            }
            return root
        }

        val (wR, hR) = if (landscape) 0.94f to 0.94f else 0.95f to 0.88f
        // show() needs a root first; build then swap ref (dlg captured by closures)
        rebuild.fn = { dlg?.setContentView(buildRoot()) }
        val root0 = buildRoot()
        val shown = SheetKit.show(act, root0, wR, hR)
        dlg = shown
        return shown
    }
}
