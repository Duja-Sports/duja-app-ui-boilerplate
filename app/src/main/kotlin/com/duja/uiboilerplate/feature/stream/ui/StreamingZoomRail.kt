package com.duja.uiboilerplate.feature.stream.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ZoomRail(s: StreamUiState, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(s.zoomLabel, color = Color.White, fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        Slider(value = 0.5f, onValueChange = {})
    }
}
