package com.ibng.typemaster.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import com.ibng.typemaster.domain.models.Lesson
import com.ibng.typemaster.ui.lessons.LessonsContent
import com.ibng.typemaster.ui.typing.TypingViewModel

/** Responsive shell: bottom bar on phones/portrait, navigation rail on wide screens. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeShell(vm: TypingViewModel, onStartPractice: () -> Unit, onStartLesson: (Lesson) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val wide = LocalConfiguration.current.screenWidthDp >= 720

    Scaffold(
        topBar = { TopAppBar(title = { Text("TypeMaster") }) },
        bottomBar = {
            if (!wide) {
                NavigationBar {
                    NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Text("T") }, label = { Text("Practice") })
                    NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Text("L") }, label = { Text("Lessons") })
                }
            }
        }
    ) { inner ->
        Row(Modifier.padding(inner)) {
            if (wide) {
                NavigationRail {
                    NavigationRailItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Text("T") }, label = { Text("Practice") })
                    NavigationRailItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Text("L") }, label = { Text("Lessons") })
                }
            }
            Box(Modifier.weight(1f)) {
                if (tab == 0) PracticeContent(vm, onStartPractice) else LessonsContent(onStartLesson)
            }
        }
    }
}
