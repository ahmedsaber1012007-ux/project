package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppData.load(applicationContext)
        enableEdgeToEdge()
        setContent {
            // أي تغيير في البيانات بيتحفظ لوحده
            LaunchedEffect(Unit) {
                snapshotFlow { AppData.toJson() }.collect { json ->
                    AppData.save(applicationContext, json)
                }
            }
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                AppRoot()
            }
        }
    }
}