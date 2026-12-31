package com.bxk.cubeguide.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bxk.cubeguide.core.Section

private val Stickers = listOf(0xFFFFFFFF, 0xFFFFD500, 0xFF009B48, 0xFF2F6FED, 0xFFC8102E, 0xFFFF5800).map { Color(it) }

@Composable
fun HomeScreen(open: (String) -> Unit) = LazyColumn(
    Modifier.fillMaxSize().padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    contentPadding = PaddingValues(vertical = 24.dp)
) {
    item {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(3) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(3) { col -> Box(Modifier.size(20.dp).background(Stickers[(row * 2 + col) % 6])) }
                }
            }
            Text("Rubik's Cube Guide", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("by BxK")
        }
    }
    items(Section.values().toList()) { s ->
        Card(onClick = { open(s.name) }, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(24.dp).background(Stickers[s.ordinal % 6]))
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(s.title, style = MaterialTheme.typography.titleMedium)
                    Text(if (s.ready) "Ready" else "Coming in Phase ${s.phase}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
    item { TextButton(onClick = { open("about") }) { Text("About") } }
}

@Composable
fun InfoScreen(title: String, body: String, back: () -> Unit) =
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = back) { Text("Back") }
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(body)
    }
