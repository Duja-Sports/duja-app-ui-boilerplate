package com.duja.uiboilerplate.feature.account

import android.app.Activity
import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.duja.uiboilerplate.R
import com.duja.uiboilerplate.core.ui.SheetKit
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * AccountDetailsDialog rebuilt in Kotlin, layout only.
 * GUEST: no Email row, no SIGN OUT/DELETE. SIGNEDIN adds both (+ Email col).
 * DELETE chain (delete-confirm -> re-auth -> deleting spinner) is visual only:
 * labels verbatim incl. inverted "No. Do not delete my account" = safe/positive.
 *
 * One shared layout for portrait + landscape (same builder, tight uniform
 * spacing, wrap-content height — no fixed-height window / elastic spacer, so
 * there is no empty gap between content and buttons). CANCEL sits top-right
 * in the header (Match/Club style) in both orientations; the old bottom
 * CLOSE bar is gone. Only dp-based tweak: short landscape (<400dp tall)
 * shrinks title/label/value text and button padding so it still fits.
 */
object AccountSheet {

    enum class Variant { GUEST, SIGNEDIN }

    fun show(act: Activity, variant: Variant = Variant.GUEST): Dialog {
        val c = act
        val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val signedIn = variant == Variant.SIGNEDIN
        val compactLand = landscape && c.resources.configuration.screenHeightDp < 400
        var dlg: Dialog? = null

        val root = SheetKit.sheetRoot(c, padDp = 20).apply {
            setPadding(
                UiTheme.dp(c, 20), UiTheme.dp(c, 16),
                UiTheme.dp(c, 20), UiTheme.dp(c, 12)
            )
        }
        root.addView(
            SheetKit.headerTitleCancel(
                c, "MY ACCOUNT", titleSp = if (compactLand) 12f else 14f
            ) { dlg?.dismiss() }
        )
        root.addView(TextView(c).apply {
            text = "Review your profile and subscription credits"
            setTextColor(UiTheme.SHEET_TEXT_DIM)
            textSize = 11f
            setPadding(0, UiTheme.dp(c, 2), 0, UiTheme.dp(c, 10))
        })
        root.addView(SheetKit.divider(c))
        root.addView(spacer(c, 10))

        // Row 1: Login Mode | Name
        root.addView(LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(labelValue(c, "Login Mode:", if (signedIn) "Google Sign-In" else "Guest Mode", compactLand), LinearLayout.LayoutParams(0, -2, 1f))
            addView(labelValue(c, "Name:", if (signedIn) "Demo User" else "Guest", compactLand), LinearLayout.LayoutParams(0, -2, 1f))
        })
        root.addView(spacer(c, 12))

        // Row 2: Match Credits (+refresh pill) | Email (signed-in only)
        val creditsCol = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            addView(labelText(c, "Match Credits:", compactLand))
            addView(LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(TextView(c).apply {
                    text = "0"
                    setTextColor(Color.WHITE)
                    textSize = if (compactLand) 13f else 15f
                    typeface = UiTheme.ROBOTO_CONDENSED
                    layoutParams = LinearLayout.LayoutParams(-2, -2).apply { marginEnd = UiTheme.dp(c, 10) }
                })
                addView(LinearLayout(c).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    background = UiTheme.roundedBg(c, UiTheme.SURFACE_MED, 14, 0x33FFFFFF, 1)
                    setPadding(UiTheme.dp(c, 10), UiTheme.dp(c, 4), UiTheme.dp(c, 12), UiTheme.dp(c, 4))
                    addView(ImageView(c).apply {
                        setImageDrawable(ContextCompat.getDrawable(c, R.drawable.ic_refresh)?.mutate()?.apply { setTint(Color.WHITE) })
                        layoutParams = LinearLayout.LayoutParams(UiTheme.dp(c, 16), UiTheme.dp(c, 16)).apply { marginEnd = UiTheme.dp(c, 6) }
                    })
                    addView(TextView(c).apply {
                        text = "Refresh Credit"
                        setTextColor(Color.WHITE)
                        textSize = 11f
                        typeface = UiTheme.ROBOTO_BOLD
                    })
                    isClickable = true
                })
            })
        }
        val row2 = LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(creditsCol, LinearLayout.LayoutParams(0, -2, 1f))
            if (signedIn) {
                addView(labelValue(c, "Email:", "demo@dujasports.uk", compactLand), LinearLayout.LayoutParams(0, -2, 1f))
            } else {
                // Explicit 1dp height: a plain wrap-height View in a horizontal
                // row claims the full AT_MOST height and blows up the dialog.
                addView(View(c), LinearLayout.LayoutParams(0, UiTheme.dp(c, 1), 1f))
            }
        }
        root.addView(row2)
        root.addView(TextView(c).apply {
            text = "Visit our website for order history"
            setTextColor(UiTheme.SHEET_TEXT_DIM)
            textSize = 12f
            typeface = UiTheme.ROBOTO_CONDENSED
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, UiTheme.dp(c, 6), 0, 0)
        })

        if (signedIn) {
            val padV = if (compactLand) 7 else 10
            fun signOutButton(): TextView = actionButton(
                c, "SIGN OUT", Color.WHITE, UiTheme.SHEET_BLUE, padVDp = padV
            ) {
                SheetKit.confirm(
                    act, "Sign Out", "Are you sure you want to sign out?",
                    positive = "Sign Out", negative = "Cancel"
                )
            }
            fun deleteButton(): TextView = actionButton(
                c, "DELETE ACCOUNT", UiTheme.SHEET_RED, 0x33F44336, padVDp = padV
            ) {
                SheetKit.confirm(
                    act, "Delete Account",
                    "Are you sure you want to delete your account? This will permanently delete your credits and all user data. This action cannot be recovered.",
                    positive = "No. Do not delete my account", negative = "Yes"
                ) {
                    // old: Yes (negative-styled) proceeds to re-authentication
                    SheetKit.confirm(
                        act, "Authentication Required",
                        "For your security, please re-authenticate to delete your account.",
                        positive = "Re-Authenticate", negative = "Cancel"
                    ) { showDeletingLoading(act) }
                }
            }
            root.addView(spacer(c, 16))
            if (landscape) {
                root.addView(LinearLayout(c).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    addView(signOutButton())
                    addView(deleteButton().apply {
                        layoutParams = LinearLayout.LayoutParams(-2, -2).apply { marginStart = UiTheme.dp(c, 8) }
                    })
                })
            } else {
                val bar = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
                bar.addView(signOutButton().apply {
                    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = UiTheme.dp(c, 8) }
                })
                bar.addView(deleteButton().apply {
                    layoutParams = LinearLayout.LayoutParams(-1, -2)
                })
                root.addView(bar)
            }
        }

        // Wrap-content height: dialog is only as tall as its content.
        return SheetKit.show(act, root, if (landscape) 0.70f else 0.95f).also { dlg = it }
    }

    /** Non-cancelable deleting spinner (260dp wide, radius 12). Visual only. */
    fun showDeletingLoading(act: Activity): Dialog {
        val c = act
        val root = LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = UiTheme.roundedBg(c, UiTheme.SHEET_BG, 12)
            setPadding(UiTheme.dp(c, 24), UiTheme.dp(c, 22), UiTheme.dp(c, 24), UiTheme.dp(c, 22))
            addView(ProgressBar(c).apply {
                layoutParams = LinearLayout.LayoutParams(UiTheme.dp(c, 28), UiTheme.dp(c, 28)).apply { marginEnd = UiTheme.dp(c, 16) }
            })
            addView(TextView(c).apply {
                text = "Deleting account…"
                setTextColor(Color.WHITE)
                textSize = 14f
            })
        }
        val ratio = UiTheme.dp(c, 260).toFloat() / c.resources.displayMetrics.widthPixels
        return SheetKit.show(act, root, ratio, cancelable = false)
    }

    private fun labelText(
        c: android.content.Context, text: String, compact: Boolean = false
    ): TextView = TextView(c).apply {
        this.text = text
        setTextColor(UiTheme.SHEET_TEXT_SEC)
        textSize = if (compact) 10f else 11f
        typeface = UiTheme.ROBOTO_BOLD
        setPadding(0, 0, 0, UiTheme.dp(c, 2))
    }

    private fun labelValue(
        c: android.content.Context, label: String, value: String, compact: Boolean = false
    ): LinearLayout =
        LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            addView(labelText(c, label, compact))
            addView(TextView(c).apply {
                text = value
                setTextColor(Color.WHITE)
                textSize = if (compact) 13f else 15f
                typeface = UiTheme.ROBOTO_CONDENSED
            })
        }

    private fun actionButton(
        c: android.content.Context, text: String, fg: Int, bg: Int, padVDp: Int = 10,
        onClick: () -> Unit
    ): TextView = TextView(c).apply {
        this.text = text
        setTextColor(fg)
        textSize = 12f
        typeface = UiTheme.ROBOTO_BOLD
        gravity = Gravity.CENTER
        background = UiTheme.roundedBg(c, bg, 10)
        setPadding(UiTheme.dp(c, 20), UiTheme.dp(c, padVDp), UiTheme.dp(c, 20), UiTheme.dp(c, padVDp))
        isClickable = true
        setOnClickListener { onClick() }
    }

    private fun spacer(c: android.content.Context, dp: Int): View = View(c).apply {
        layoutParams = LinearLayout.LayoutParams(-1, UiTheme.dp(c, dp))
    }
}
