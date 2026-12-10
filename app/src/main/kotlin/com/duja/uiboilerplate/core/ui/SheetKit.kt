package com.duja.uiboilerplate.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

/**
 * Compose sheet chrome replacing StyledAlertDialog / old SheetKit Dialogs.
 * Same palette: bg #101025, green #4CAF50, orange #FF9800.
 */
@Composable
fun SheetDialog(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(UiTheme.CSheetBg)
                .padding(16.dp)
        ) { content() }
    }
}

@Composable
fun SheetTitle(text: String, fontSize: androidx.compose.ui.unit.TextUnit = 14.sp) {
    Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = fontSize)
}

@Composable
fun SheetDivider() {
    Box(
        Modifier.fillMaxWidth().height(1.dp).background(Color(0x18FFFFFF))
    )
}

@Composable
fun SheetButton(
    text: String,
    textColor: Color = Color(0xAAFFFFFF),
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(UiTheme.CSurfaceMed)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = textColor, fontSize = 13.sp)
    }
}

@Composable
fun HeaderTitleCancel(title: String, onCancel: () -> Unit, titleSp: androidx.compose.ui.unit.TextUnit = 14.sp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { SheetTitle(title, titleSp) }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0x22FFFFFF))
                .clickable(onClick = onCancel)
                .padding(horizontal = 14.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("CANCEL", color = Color(0xAAFFFFFF), fontSize = 11.sp)
        }
    }
}

@Composable
fun GreenBanner(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0x1A4CAF50))
            .padding(10.dp)
    ) {
        Text(text, color = UiTheme.CGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SheetListRow(text: String, onClick: (() -> Unit)? = null) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = onClick != null, onClick = { onClick?.invoke() })
            .padding(12.dp)
    ) {
        Text(text, color = Color.White, fontSize = 13.sp)
    }
}

@Composable
fun ConfirmDialog(
    title: String?,
    message: String?,
    positive: String,
    negative: String,
    neutral: String? = null,
    onPositive: () -> Unit = {},
    onDismiss: () -> Unit = {},
) {
    SheetDialog(onDismiss = onDismiss) {
        Column {
            if (title != null) {
                SheetTitle(title, 16.sp)
                Spacer(Modifier.height(10.dp))
            }
            if (message != null) {
                Text(message, color = Color(0xAAFFFFFF), fontSize = 13.sp, lineHeight = 17.sp)
                Spacer(Modifier.height(16.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SheetButton(negative, onClick = onDismiss)
                if (neutral != null) {
                    Spacer(Modifier.width(6.dp))
                    SheetButton(neutral, UiTheme.COrange, onClick = onDismiss)
                }
                Spacer(Modifier.width(6.dp))
                SheetButton(positive, UiTheme.CGreen, onClick = { onDismiss(); onPositive() })
            }
        }
    }
}

@Composable
fun ItemsDialog(
    title: String?,
    items: List<String>,
    onItem: (Int) -> Unit,
    onDismiss: () -> Unit,
    topRightCancel: Boolean = false,
) {
    SheetDialog(onDismiss = onDismiss) {
        Column {
            if (topRightCancel) {
                HeaderTitleCancel(title ?: "", onDismiss, 15.sp)
                Spacer(Modifier.height(8.dp))
                SheetDivider()
            } else if (title != null) {
                SheetTitle(title, 15.sp)
                Spacer(Modifier.height(12.dp))
            }
            items.forEachIndexed { idx, label ->
                if (idx > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x10FFFFFF)))
                SheetListRow(label, onClick = { onDismiss(); onItem(idx) })
            }
            if (!topRightCancel) {
                Spacer(Modifier.height(8.dp))
                SheetDivider()
                Box(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onDismiss).padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Cancel", color = Color(0x77FFFFFF), fontSize = 13.sp)
                }
            }
        }
    }
}
