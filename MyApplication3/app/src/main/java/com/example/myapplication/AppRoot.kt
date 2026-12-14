package com.example.myapplication

import androidx.compose.runtime.*

@Composable
fun AppRoot() {
    var loggedIn by remember { mutableStateOf(false) }
    var showSignUp by remember { mutableStateOf(false) }
    var current by remember { mutableStateOf(0) }
    var openSessionId by remember { mutableStateOf(-1) }

    if (!loggedIn) {
        if (showSignUp) {
            SignUpScreen(
                onSignUp = { loggedIn = true; current = 0 },
                onGoLogin = { showSignUp = false }
            )
        } else {
            LoginScreen(
                onLogin = { loggedIn = true; current = 0 },
                onGoSignUp = { showSignUp = true }
            )
        }
    } else {
        val navigate: (Int) -> Unit = { index ->
            if (index in 0..5) current = index
        }
        when (current) {
            0 -> HomeScreen(
                onNavigate = navigate,
                onOpenSession = { id -> openSessionId = id; current = 6 }
            )
            1 -> GroupsScreen(onNavigate = navigate)
            2 -> AttendanceScreen(onNavigate = navigate)
            3 -> GradesScreen(onNavigate = navigate)
            4 -> SettingsScreen(onNavigate = navigate)
            5 -> ReviewCasesScreen(onNavigate = navigate)
            6 -> SessionDetailScreen(
                sessionId = openSessionId,
                onBack = { current = 0 },
                onNavigate = navigate
            )
        }
    }
}