package com.muliamaulana.weatherapp.presentation.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "🌧️",
            fontSize = 64.sp
        )
        Spacer(
            modifier = Modifier.height(16.dp)
        )
        Text(
            text = "Gagal memuat cuaca",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(
            modifier = Modifier.height(8.dp)
        )
        Text(
            text = message,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(
            modifier = Modifier.height(24.dp)
        )
        Button(
            onClick = onRetry
        ) {
            Text(
                text = "Coba Lagi"
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorContentPreview() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WeatherBackgroundGradient),
            contentAlignment = Alignment.Center
        ) {
            ErrorContent(
                message = "Gagal terhubung ke server. Periksa koneksi internet Anda.",
                onRetry = {}
            )
        }
    }
}
