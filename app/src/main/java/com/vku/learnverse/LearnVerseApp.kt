package com.vku.learnverse

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.vku.learnverse.ui.features.leaderboard.LeaderboardScreen
import com.vku.learnverse.ui.features.courses.CoursesScreen
import com.vku.learnverse.ui.features.profile.ProfileScreen
import com.vku.learnverse.ui.theme.AppBackground
import com.vku.learnverse.ui.theme.InkSoft
import com.vku.learnverse.ui.theme.LearnVersePink
import com.vku.learnverse.ui.theme.SurfaceWhite

private enum class LearnVerseDestination(val label: String) {
    COURSES("Khóa học"),
    LEADERBOARD("Xếp hạng"),
    PROFILE("Cá nhân")
}

@Composable
fun LearnVerseApp() {
    var destination by remember { mutableStateOf(LearnVerseDestination.COURSES) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppBackground,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceWhite,
                contentColor = InkSoft
            ) {
                NavigationBarItem(
                    modifier = Modifier.testTag("courses_tab"),
                    selected = destination == LearnVerseDestination.COURSES,
                    onClick = { destination = LearnVerseDestination.COURSES },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = "Mở danh sách khóa học"
                        )
                    },
                    label = { Text("Khóa học") },
                    colors = navigationColors()
                )
                NavigationBarItem(
                    modifier = Modifier.testTag("leaderboard_tab"),
                    selected = destination == LearnVerseDestination.LEADERBOARD,
                    onClick = { destination = LearnVerseDestination.LEADERBOARD },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Leaderboard,
                            contentDescription = "Mở bảng xếp hạng"
                        )
                    },
                    label = { Text("Xếp hạng") },
                    colors = navigationColors()
                )
                NavigationBarItem(
                    modifier = Modifier.testTag("profile_tab"),
                    selected = destination == LearnVerseDestination.PROFILE,
                    onClick = { destination = LearnVerseDestination.PROFILE },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Mở trang cá nhân"
                        )
                    },
                    label = { Text("Cá nhân") },
                    colors = navigationColors()
                )
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = destination,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
            },
            label = "main_navigation"
        ) { currentDestination ->
            when (currentDestination) {
                LearnVerseDestination.COURSES -> CoursesScreen()
                LearnVerseDestination.LEADERBOARD -> LeaderboardScreen()
                LearnVerseDestination.PROFILE -> ProfileScreen()
            }
        }
    }
}

@Composable
private fun navigationColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = LearnVersePink,
    selectedTextColor = LearnVersePink,
    indicatorColor = Color(0xFFFFE5EF),
    unselectedIconColor = InkSoft,
    unselectedTextColor = InkSoft
)
