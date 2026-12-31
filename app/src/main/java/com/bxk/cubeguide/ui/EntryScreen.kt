package com.bxk.cubeguide.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bxk.cubeguide.core.Validator

private val Names = listOf("White", "Red", "Green", "Yellow", "Orange", "Blue")
private val Tops = listOf("blue", "white", "white", "green", "white", "white")

@Composable
fun EntryScreen(cancel: () -> Unit, use: (String) -> Unit) {
    var stickers by rememberSaveable { mutableStateOf("URFDLB".map { "????$it????" }.joinToString("")) }
    var face by rememberSaveable { mutableStateOf(2) }
    var color by rememberSaveable { mutableStateOf('F') }
    var message by rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = cancel) { Text("Back") }
        Text("${Names[face]} center face. Hold it facing you with the ${Tops[face]} center on top.")
        Row {
            "URFDLB".forEachIndexed { i, c ->
                Box(Modifier.weight(1f).height(48.dp).padding(3.dp).background(Paint.getValue(c)).clickable { face = i })
            }
        }
        for (row in 0..2) Row {
            for (col in 0..2) {
                val i = face * 9 + row * 3 + col
                Box(
                    Modifier.weight(1f).aspectRatio(1f).padding(4.dp)
                        .background(Paint[stickers[i]] ?: Color.DarkGray)
                        .clickable(enabled = row != 1 || col != 1) {
                            stickers = stickers.substring(0, i) + color + stickers.substring(i + 1)
                            message = ""
                        }
                )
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
