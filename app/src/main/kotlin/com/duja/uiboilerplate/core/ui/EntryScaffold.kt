package com.duja.uiboilerplate.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duja.uiboilerplate.R

/**
 * Compose entry-screen scaffold: brand block + scrollable content card on top,
 * pinned bottom bar. Portrait = stacked; landscape = brand left / content right.
 */
@Composable
fun EntryScaffold(
    title: String,
    description: String,
    topContent: @Composable () -> Unit = {},
    bottomContent: @Composable () -> Unit = {},
    pinBottom: Boolean = true,
    brandEmphasis: Boolean = false,
    isLandscape: Boolean = false,
    compact: Boolean = false,
) {
    val bg = Brush.verticalGradient(
        listOf(Color.Black, Color(0xFF060914), Color(0xFF0C1124))
    )
    if (isLandscape) {
        Row(
            modifier = Modifier.fillMaxSize().background(bg).padding(20.dp),
        ) {
            Column(
                modifier = Modifier.weight(0.42f).fillMaxHeight().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                BrandPanel(title, description, brandEmphasis, isLandscape, compact)
            }
            Column(
                modifier = Modifier.weight(0.58f).fillMaxHeight().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(Modifier.widthIn(max = 420.dp)) { topContent() }
                Spacer(Modifier.height(8.dp))
                Box(Modifier.widthIn(max = 420.dp)) { bottomContent() }
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize().background(bg).padding(24.dp)) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                BrandPanel(title, description, brandEmphasis, isLandscape, compact)
                Box(Modifier.widthIn(max = 420.dp)) { topContent() }
                if (!pinBottom) {
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.widthIn(max = 420.dp)) { bottomContent() }
                }
            }
            if (pinBottom) {
                Box(
                    Modifier.fillMaxWidth().widthIn(max = 420.dp).align(Alignment.CenterHorizontally)
                ) { bottomContent() }
            }
        }
    }
}

@Composable
private fun BrandPanel(
    title: String, description: String, emphasis: Boolean, land: Boolean, compact: Boolean
) {
    val logoH = when {
        emphasis && land -> 128.dp; emphasis && compact -> 120.dp; emphasis -> 168.dp
        land -> 84.dp; compact -> 88.dp; else -> 112.dp
    }
    val titleSp = when {
        emphasis && land -> 26.sp; emphasis && compact -> 26.sp; emphasis -> 30.sp
        land -> 20.sp; compact -> 21.sp; else -> 24.sp
    }
    val descSp = when {
        emphasis && land -> 14.sp; emphasis -> 15.sp; land -> 12.5.sp; compact -> 13.sp; else -> 13.5.sp
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(R.drawable.logo_duja_transparent),
            contentDescription = "Duja logo",
            modifier = Modifier.width(logoH * 880f / 680f).height(logoH),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.height(if (land) 10.dp else 14.dp))
        UiTheme.BrandTitle(title, titleSp)
        Spacer(Modifier.height(6.dp))
        UiTheme.BrandDescription(description, descSp)
        Spacer(Modifier.height(if (emphasis) 24.dp else 20.dp))
    }
}

/** Card container matching old cardBg. */
@Composable
fun EntryCard(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(UiTheme.CCardBg)
            .padding(16.dp)
    ) { content() }
}
