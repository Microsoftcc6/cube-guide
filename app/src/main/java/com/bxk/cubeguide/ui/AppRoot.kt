package com.bxk.cubeguide.ui

import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import com.bxk.cubeguide.core.*

private val Colors = darkColorScheme(
    primary = Color(0xFFFFD500), background = Color(0xFF15171C),
    surface = Color(0xFF15171C), surfaceVariant = Color(0xFF23262E)
)

@Composable
fun AppRoot() = MaterialTheme(colorScheme = Colors) {
    var route by rememberSaveable { mutableStateOf("home") }
    BackHandler(route != "home") { route = "home" }
    Surface {
        when (route) {
            "home" -> HomeScreen { route = it }
            "about" -> InfoScreen("About", "Rubik's Cube Guide\nCreated by BxK") { route = "home" }
            Section.CUBE.name, Section.SOLVE.name -> CubeScreen { route = "home" }
            Section.BEGINNER.name, Section.LEARN.name -> LessonList("Beginner's Guide", beginnerLessons) { route = "home" }
            Section.BEGINNER_F2L.name -> LessonList("Beginner F2L", beginnerF2l) { route = "home" }
            Section.ADVANCED_F2L.name -> LessonList("Advanced F2L", advancedF2l) { route = "home" }
            Section.HAND.name -> HandScreen { route = "home" }
            else -> Section.valueOf(route).let {
                InfoScreen(it.title, "Not available yet. Planned for Phase ${it.phase}.") { route = "home" }
            }
        }
    }
}
