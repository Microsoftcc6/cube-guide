package com.bxk.cubeguide.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bxk.cubeguide.core.Validator

private val Names = listOf("Yellow", "Orange", "Green", "White", "Red", "Blue")

@Composable
fun EntryScreen(cancel: () -> Unit, use: (String) -> Unit) {
    var stickers by rememberSaveable { mutableStateOf("URFDLB".map { "????$it????" }.joinToString("")) }
    var color by rememberSaveable { mutableStateOf('F') }
    var message by rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = cancel) { Text("Back") }
        Text("Pick a color, then tap stickers. Drag to turn the cube. White center on the bottom, yellow on top, green in front.")
        CubeView(stickers, null, { 0f }, Modifier.fillMaxWidth().weight(1f)) { i ->
            if (i % 9 != 4) {
                stickers = stickers.substring(0, i) + color + stickers.substring(i + 1)
                message = ""
            }
        }
        Text("Paint with: ${Names["URFDLB".indexOf(color)]}")
        Row {
            "URFDLB".forEach { c ->
                Box(Modifier.weight(1f).height(48.dp).padding(3.dp).background(Paint.getValue(c)).clickable { color = c })
            }
        }
        Button(onClick = {
            val problem = Validator.problem(stickers)
            if (problem == null) use(stickers) else message = problem
        }, Modifier.fillMaxWidth()) { Text("Check and use this cube") }
        Text(message, color = MaterialTheme.colorScheme.error)
    }
}
