package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AuthPrimary = Color(0xFF1E2A5A)
private val AuthDark = Color(0xFF111827)
private val AuthGray = Color(0xFF6B7280)
private val ErrorRed = Color(0xFFB42318)
private val Accent = Color(0xFFF2B134)
private val FieldBg = Color(0xFFF3F4F8)

// ---------- Login ----------
@Composable
fun LoginScreen(onLogin: () -> Unit, onGoSignUp: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AuthLayout(isSignUp = false, onSwitch = onGoSignUp) {
        AuthField(email, { email = it; error = null }, "البريد الإلكتروني", keyboardType = KeyboardType.Email)
        AuthField(password, { password = it; error = null }, "كلمة المرور (4 أحرف على الأقل)", isPassword = true)

        error?.let { Text(it, color = ErrorRed, fontSize = 12.sp) }

        AuthButton("دخول") {
            if (!email.contains("@") || password.length < 4) {
                error = "اكتب بريد صحيح وكلمة مرور من 4 أحرف على الأقل"
            } else {
                onLogin()
            }
        }
    }
}

// ---------- Sign Up ----------
@Composable
fun SignUpScreen(onSignUp: () -> Unit, onGoLogin: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AuthLayout(isSignUp = true, onSwitch = onGoLogin) {
        AuthField(name, { name = it; error = null }, "الاسم بالكامل")
        AuthField(email, { email = it; error = null }, "البريد الإلكتروني", keyboardType = KeyboardType.Email)
        AuthField(password, { password = it; error = null }, "كلمة المرور (4 أحرف على الأقل)", isPassword = true)

        error?.let { Text(it, color = ErrorRed, fontSize = 12.sp) }

        AuthButton("إنشاء الحساب") {
            when {
                name.isBlank() -> error = "اكتب اسمك بالكامل"
                !email.contains("@") -> error = "اكتب بريد إلكتروني صحيح"
                password.length < 4 -> error = "كلمة المرور لازم تكون 4 أحرف على الأقل"
                else -> onSignUp()
            }
        }
    }
}

// ---------- Components ----------
@Composable
private fun AuthLayout(isSignUp: Boolean, onSwitch: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color.White)
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(AuthPrimary, RoundedCornerShape(bottomEnd = 56.dp))
                    .statusBarsPadding()
                    .padding(start = 28.dp, end = 28.dp, top = 44.dp, bottom = 36.dp)
            ) {
                Text("مساعد", color = Color.White, fontSize = 44.sp, lineHeight = 48.sp, fontWeight = FontWeight.Light)
                Text("المعيد", color = Color.White, fontSize = 44.sp, lineHeight = 52.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(14.dp))
                Box(Modifier.width(44.dp).height(5.dp).background(Accent))
                Spacer(Modifier.height(14.dp))
                Text(AppData.termName, color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
            }

            Column(
                Modifier.navigationBarsPadding().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // تبديل بين الدخول وإنشاء الحساب
                Row(Modifier.fillMaxWidth().background(FieldBg, RoundedCornerShape(14.dp)).padding(4.dp)) {
                    AuthTab("تسجيل الدخول", !isSignUp, onSwitch, Modifier.weight(1f))
                    AuthTab("حساب جديد", isSignUp, onSwitch, Modifier.weight(1f))
                }
                Spacer(Modifier.height(4.dp))
                content()
            }
        }
    }
}

@Composable
private fun AuthTab(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) Color.White else Color.Transparent)
            .clickable(enabled = !selected, onClick = onClick)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) AuthPrimary else AuthGray,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun AuthField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    var visible by remember { mutableStateOf(false) }
    val ltr = isPassword || keyboardType == KeyboardType.Email

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = AuthDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        TextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            trailingIcon = if (isPassword) {
                {
                    TextButton(onClick = { visible = !visible }) {
                        Text(if (visible) "إخفاء" else "إظهار", color = AuthPrimary, fontSize = 12.sp)
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType
            ),
            textStyle = TextStyle(
                fontSize = 16.sp,
                textDirection = if (ltr) TextDirection.Ltr else TextDirection.Content
            ),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = FieldBg,
                unfocusedContainerColor = FieldBg,
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = AuthPrimary,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AuthButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AuthPrimary),
        modifier = Modifier.fillMaxWidth().height(54.dp)
    ) {
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}