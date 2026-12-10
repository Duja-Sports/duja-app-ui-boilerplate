package com.duja.uiboilerplate.core.ui

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Builder pattern — shared sheet chrome replacing StyledAlertDialog.
 * Palette: bg #FF101025, surface #15FFFFFF, surfaceMed #22FFFFFF,
 * textSec #AAFFFFFF, textDim #77FFFFFF, green #4CAF50, orange #FF9800.
 * Message dialog: pad 20/20/20/12, title 16 bold, msg 13 #AA ls1.25,
 * buttons (negative, neutral, positive) END-aligned, bg #22 radius10.
 * Items dialog: pad12, title 15 bold, items 14 white pad12, divider #10.
 * Layout only in this phase — callbacks dismiss/show, no logic.
 */
object SheetKit {

    const val DIVIDER_COLOR = 0x18FFFFFF.toInt()

    fun show(
        act: Activity, root: View, widthRatio: Float,
        heightRatio: Float? = null, cancelable: Boolean = true
    ): Dialog {
        val dlg = Dialog(act, com.duja.uiboilerplate.R.style.DujaSheetDialog)
        dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        // Fixed-height sheets must fill the window exactly; any leftover decor
        // area renders as a black line overhanging the dialog top.
        if (heightRatio != null) {
            root.layoutParams = android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        dlg.setContentView(root)
        dlg.setCancelable(cancelable)
        dlg.setCanceledOnTouchOutside(cancelable)
        val dm = act.resources.displayMetrics
        // Old dialogs sized against available area (minus system bars), not
        // full display height — 95% of full height clips under the status bar.
        val availH = dm.heightPixels - statusBarHeight(act) - navBarHeight(act)
        dlg.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            // Kill decor chrome that renders as a black line overhanging the
            // dialog top in landscape (window elevation shadow / decor bg).
            decorView.background = ColorDrawable(Color.TRANSPARENT)
            decorView.elevation = 0f
            decorView.stateListAnimator = null
            // No decor insets: the default fits-system-windows padding leaves a
            // black strip above fixed-height dialog content in landscape.
            // availH sizing below already keeps tall sheets clear of the bars.
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                setDecorFitsSystemWindows(false)
            }
            // Hide PhoneWindow decor scrims (statusBarBackground is a thin
            // full-width View at the window top rendering as a black line
            // overhanging fixed-height dialogs in landscape). Applied now
            // and again post-show, since PhoneWindow may add/reshow it when
            // window insets are dispatched.
            hideDecorScrims(decorView)
            decorView.post { hideDecorScrims(decorView) }
            decorView.postDelayed({ hideDecorScrims(decorView) }, 120)
            attributes = attributes.apply {
                statusBarColor = Color.TRANSPARENT
                navigationBarColor = Color.TRANSPARENT
            }
            // NOTE: do NOT setDecorFitsSystemWindows(true) — it adds a
            // status-bar inset inside the window, rendering as a black band
            // overhanging the dialog top (seen in landscape captures).
            // availH sizing below already keeps tall sheets clear of the bars.
            setLayout(
                (dm.widthPixels * widthRatio).toInt(),
                if (heightRatio == null) WindowManager.LayoutParams.WRAP_CONTENT
                else (availH * heightRatio).toInt()
            )
            setGravity(Gravity.CENTER)
        }
        dlg.show()
        return dlg
    }

    private fun barHeight(act: Activity, name: String): Int {
        val id = act.resources.getIdentifier(name, "dimen", "android")
        return if (id > 0) act.resources.getDimensionPixelSize(id) else 0
    }

    private fun statusBarHeight(act: Activity): Int = barHeight(act, "status_bar_height")
    private fun navBarHeight(act: Activity): Int =
        // Landscape gesture-nav inset is ~0; subtracting the portrait nav-bar
        // dimen shrinks landscape windows and clips bottom content.
        if (act.resources.configuration.orientation ==
            android.content.res.Configuration.ORIENTATION_LANDSCAPE) 0
        else barHeight(act, "navigation_bar_height")

    /** Hide PhoneWindow decor scrims/divider by resource entry name (recursive). */
    private fun hideDecorScrims(root: View) {
        if (root.id != View.NO_ID) {
            val entry = try {
                root.resources.getResourceEntryName(root.id)
            } catch (e: Exception) {
                null
            }
            if (entry == "statusBarBackground" || entry == "navigationBarBackground" || entry == "titleDivider") {
                root.visibility = View.GONE
                return
            }
            if (root.id == android.R.id.content) {
                // Decor content parent: clear inset padding/black bg strip.
                root.background = null
                root.setPadding(0, 0, 0, 0)
            }
        }
        if (root is android.view.ViewGroup) {
            for (i in 0 until root.childCount) hideDecorScrims(root.getChildAt(i))
        }
    }

    fun sheetRoot(c: Context, padDp: Int = 16, horizontal: Boolean = false): LinearLayout =
        LinearLayout(c).apply {
            orientation = if (horizontal) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            background = UiTheme.roundedBg(c, UiTheme.SHEET_BG, 16)
            setPadding(UiTheme.dp(c, padDp), UiTheme.dp(c, padDp), UiTheme.dp(c, padDp), UiTheme.dp(c, padDp))
        }

    fun title(c: Context, text: String, sp: Float = 14f, letterSpacing: Float = 0.10f): TextView =
        TextView(c).apply {
            this.text = text
            setTextColor(Color.WHITE)
            textSize = sp
            typeface = UiTheme.ROBOTO_BOLD
            this.letterSpacing = letterSpacing
        }

    fun divider(c: Context, bottomMarginDp: Int = 0, topMarginDp: Int = 0): View = View(c).apply {
        setBackgroundColor(DIVIDER_COLOR)
        layoutParams = LinearLayout.LayoutParams(-1, UiTheme.dp(c, 1)).apply {
            bottomMargin = UiTheme.dp(c, bottomMarginDp)
            topMargin = UiTheme.dp(c, topMarginDp)
        }
    }

    /** StyledAlert-style text button on surfaceMed (Cancel-family defaults). */
    fun sheetButton(
        c: Context, text: String, textColor: Int = UiTheme.SHEET_TEXT_SEC,
        bg: Int = UiTheme.SURFACE_MED, sp: Float = 13f, bold: Boolean = false,
        padHDp: Int = 16, padVDp: Int = 10, onClick: (() -> Unit)? = null
    ): TextView = TextView(c).apply {
        this.text = text
        setTextColor(textColor)
        textSize = sp
        if (bold) typeface = UiTheme.ROBOTO_BOLD
        gravity = Gravity.CENTER
        background = UiTheme.roundedBg(c, bg, 10)
        setPadding(UiTheme.dp(c, padHDp), UiTheme.dp(c, padVDp), UiTheme.dp(c, padHDp), UiTheme.dp(c, padVDp))
        isClickable = true
        isFocusable = true
        if (onClick != null) setOnClickListener { onClick() }
    }

    /** Small top-right CANCEL pill (11-12sp, #AA text). */
    fun cancelPill(c: Context, text: String = "CANCEL", onClick: () -> Unit): TextView =
        sheetButton(c, text, UiTheme.SHEET_TEXT_SEC, UiTheme.SURFACE_MED, sp = 12f, padHDp = 16, padVDp = 9, onClick = onClick)

    /**
     * Canonical sheet header (Match/Club style): title left (weight 1) +
     * CANCEL pill top-right — 11sp #AA text on #22FFFFFF radius 8, pad 14/9.
     */
    fun headerTitleCancel(
        c: Context, titleText: String, titleSp: Float = 14f, pillText: String = "CANCEL",
        onCancel: () -> Unit
    ): LinearLayout = LinearLayout(c).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        addView(title(c, titleText, titleSp).apply {
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        })
        addView(TextView(c).apply {
            text = pillText
            setTextColor(UiTheme.SHEET_TEXT_SEC)
            textSize = 11f
            gravity = Gravity.CENTER
            background = UiTheme.roundedBg(c, 0x22FFFFFF, 8)
            setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 9), UiTheme.dp(c, 14), UiTheme.dp(c, 9))
            isClickable = true
            setOnClickListener { onCancel() }
        })
    }

    /** Green saved/current banner (Club/Match): ✓ text on #1A4CAF50, radius8. */
    fun greenBanner(c: Context, text: String): TextView = TextView(c).apply {
        this.text = text
        setTextColor(UiTheme.SHEET_GREEN)
        textSize = 12f
        typeface = UiTheme.ROBOTO_BOLD
        background = UiTheme.roundedBg(c, 0x1A4CAF50, 8)
        setPadding(UiTheme.dp(c, 10), UiTheme.dp(c, 10), UiTheme.dp(c, 10), UiTheme.dp(c, 10))
    }

    /** List row (Match/Club/BLE results): 13sp white condensed, pad12. */
    fun listRow(c: Context, text: String, onClick: (() -> Unit)? = null): TextView = TextView(c).apply {
        this.text = text
        setTextColor(Color.WHITE)
        textSize = 13f
        typeface = UiTheme.ROBOTO_CONDENSED
        gravity = Gravity.CENTER_VERTICAL
        setPadding(UiTheme.dp(c, 12), UiTheme.dp(c, 12), UiTheme.dp(c, 12), UiTheme.dp(c, 12))
        if (onClick != null) {
            isClickable = true
            setOnClickListener { onClick() }
        }
    }

    /**
     * StyledAlertDialog message dialog replica. Button order left->right is
     * always negative, neutral, positive (old StyledAlertDialog contract).
     */
    fun confirm(
        act: Activity, title: String?, message: String?,
        positive: String, negative: String, neutral: String? = null,
        widthRatio: Float? = null, cancelable: Boolean = true,
        onPositive: () -> Unit = {}
    ): Dialog {
        val c = act
        val root = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            background = UiTheme.roundedBg(c, UiTheme.SHEET_BG, 16)
            setPadding(UiTheme.dp(c, 20), UiTheme.dp(c, 20), UiTheme.dp(c, 20), UiTheme.dp(c, 12))
        }
        if (title != null) root.addView(title(c, title, 16f, 0f).apply {
            setPadding(0, 0, 0, UiTheme.dp(c, 10))
        })
        if (message != null) root.addView(TextView(c).apply {
            text = message
            setTextColor(UiTheme.SHEET_TEXT_SEC)
            textSize = 13f
            setLineSpacing(0f, 1.25f)
            setPadding(0, 0, 0, UiTheme.dp(c, 16))
        })
        var dlgRef: Dialog? = null
        val row = LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
        }
        fun styledBtn(text: String, color: Int, bold: Boolean): TextView =
            sheetButton(c, text, color, UiTheme.SURFACE_MED, 13f, bold) {
                dlgRef?.dismiss()
            }.apply {
                layoutParams = LinearLayout.LayoutParams(-2, -2).apply { marginStart = UiTheme.dp(c, 6) }
            }
        row.addView(styledBtn(negative, UiTheme.SHEET_TEXT_SEC, false))
        if (neutral != null) row.addView(styledBtn(neutral, UiTheme.SHEET_ORANGE, false))
        row.addView(styledBtn(positive, UiTheme.SHEET_GREEN, true).apply {
            setOnClickListener { dlgRef?.dismiss(); onPositive() }
        })
        root.addView(row)
        // Auto width like old StyledAlertDialog: narrow in landscape (user: Exit/Error too big at 88%).
        val wR = widthRatio ?: if (act.resources.configuration.orientation ==
            android.content.res.Configuration.ORIENTATION_LANDSCAPE) 0.52f else 0.88f
        return show(act, root, wR, cancelable = cancelable).also { dlgRef = it }
    }

    /**
     * StyledAlertDialog items dialog replica (Menu / Theme picker / lists).
     * Negative "Cancel" sits below a separator, centred, dim — as in old code.
     */
    fun items(
        act: Activity, title: String?, items: List<String>,
        widthRatio: Float = 0.90f, negativeLabel: String? = "Cancel",
        topRightCancel: Boolean = false,
        onItem: (Int) -> Unit
    ): Dialog {
        val c = act
        val root = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            background = UiTheme.roundedBg(c, UiTheme.SHEET_BG, 16)
            val p = if (topRightCancel) 16 else 12
            setPadding(UiTheme.dp(c, p), UiTheme.dp(c, p), UiTheme.dp(c, p), UiTheme.dp(c, if (topRightCancel) 12 else 12))
        }
        var dlgRef: Dialog? = null
        if (topRightCancel) {
            // Match-style header: title left + CANCEL pill top-right, divider below.
            val header = LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                if (title != null) {
                    addView(title(c, title, 15f, 0f).apply {
                        layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                    })
                } else {
                    addView(View(c), LinearLayout.LayoutParams(0, -2, 1f))
                }
                addView(TextView(c).apply {
                    text = "CANCEL"
                    setTextColor(UiTheme.SHEET_TEXT_SEC)
                    textSize = 11f
                    gravity = Gravity.CENTER
                    background = UiTheme.roundedBg(c, 0x22FFFFFF, 8)
                    setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 9), UiTheme.dp(c, 14), UiTheme.dp(c, 9))
                    isClickable = true
                    setOnClickListener { dlgRef?.dismiss() }
                })
            }
            root.addView(header)
            root.addView(divider(c, bottomMarginDp = 8).apply {
                layoutParams = (layoutParams as LinearLayout.LayoutParams).apply {
                    topMargin = UiTheme.dp(c, 8)
                }
            })
        } else if (title != null) root.addView(title(c, title, 15f, 0f).apply {
            setPadding(UiTheme.dp(c, 8), UiTheme.dp(c, 4), UiTheme.dp(c, 8), UiTheme.dp(c, 12))
        })
        items.forEachIndexed { idx, label ->
            if (idx > 0) root.addView(View(c).apply {
                setBackgroundColor(0x10FFFFFF)
                layoutParams = LinearLayout.LayoutParams(-1, UiTheme.dp(c, 1)).apply {
                    marginStart = UiTheme.dp(c, 8); marginEnd = UiTheme.dp(c, 8)
                }
            })
            root.addView(TextView(c).apply {
                text = label
                setTextColor(Color.WHITE)
                textSize = 14f
                setPadding(UiTheme.dp(c, 12), UiTheme.dp(c, 12), UiTheme.dp(c, 12), UiTheme.dp(c, 12))
                background = UiTheme.roundedBg(c, Color.TRANSPARENT, 8)
                isClickable = true
                setOnClickListener {
                    dlgRef?.dismiss()
                    onItem(idx)
                }
            })
        }
        if (negativeLabel != null && !topRightCancel) {
            root.addView(divider(c, bottomMarginDp = 0).apply {
                layoutParams = (layoutParams as LinearLayout.LayoutParams).apply {
                    topMargin = UiTheme.dp(c, 8); bottomMargin = UiTheme.dp(c, 8)
                }
            })
            root.addView(TextView(c).apply {
                text = negativeLabel
                setTextColor(UiTheme.SHEET_TEXT_DIM)
                textSize = 13f
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(0, UiTheme.dp(c, 10), 0, UiTheme.dp(c, 6))
                isClickable = true
                setOnClickListener { dlgRef?.dismiss() }
            })
        }
        return show(act, root, widthRatio).also { dlgRef = it }
    }
}
