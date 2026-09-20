package com.riyaz.rsssmarttime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmartTimeHome() }
    }
}

@Composable
private fun SmartTimeHome() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF090909)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "RSS SmartTime",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFFD6B15A)
            )
            Text(
                text = "AI Clock • Smart Actions • Animated Widgets",
                color = Color.White
            )

            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("What should happen next?", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Create a time-triggered action using natural language or build it manually.",
                        color = Color.Gray
                    )
                    Button(
                        onClick = { },
                        contentPadding = PaddingValues(horizontal = 20.dp)
                    ) {
                        Text("+ Create Smart Action")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FeatureCard("AI Clock", Modifier.weight(1f))
                FeatureCard("Automation", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FeatureCard(title: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp)) {
        Text(title, modifier = Modifier.padding(16.dp))
    }
}
