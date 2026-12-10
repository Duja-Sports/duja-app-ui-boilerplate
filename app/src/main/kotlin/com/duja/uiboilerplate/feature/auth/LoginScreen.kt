package com.duja.uiboilerplate.feature.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duja.uiboilerplate.R

/** Compose login: logo + Google / Apple / Guest. */
object LoginScreen {
    @Composable
    fun Content(isLandscape: Boolean = false) {
        if (isLandscape) {
            Row(
                Modifier.fillMaxSize().background(Color.Black).padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(R.drawable.logo_duja_transparent), "logo",
                    Modifier.weight(0.38f).size(200.dp)
                )
                Column(
                    Modifier.weight(0.62f).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) { Buttons() }
            }
        } else {
            Column(
                Modifier.fillMaxSize().background(Color.Black).padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(painterResource(R.drawable.logo_duja_transparent), "logo", Modifier.size(220.dp))
                Spacer(Modifier.height(32.dp))
                Buttons()
            }
        }
    }

    @Composable
    private fun Buttons() {
        Button(
            onClick = {}, Modifier.width(300.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
        ) { Text("Sign in with Google", fontSize = 15.sp) }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {}, Modifier.width(300.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
        ) { Text("Sign in with Apple", fontSize = 15.sp) }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = {}, Modifier.width(300.dp)) {
            Text("Continue as Guest", color = Color.White, fontSize = 15.sp)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "Guest mode requires login every time you open the app.\nGoogle or Apple Sign-In will remember you.",
            color = Color(0x88FFFFFF), fontSize = 12.sp, textAlign = TextAlign.Center
        )
    }
}
