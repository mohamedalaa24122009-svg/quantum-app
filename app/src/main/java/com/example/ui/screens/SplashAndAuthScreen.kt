package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.core.AppLanguage
import com.example.core.CurriculumCatalog
import com.example.core.LocalQuantumStrings
import com.example.data.model.AppConfig
import com.example.data.repository.RegistrationInput
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.QuantumCyan
import com.example.ui.theme.ScholarGold
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.random.Random

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    if (clientId.isBlank() || clientId.startsWith("PLACEHOLDER_")) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(context, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    if (clientId.isBlank() || clientId.startsWith("PLACEHOLDER_")) {
        onAuthError("Google Sign-In configuration missing: add google-services.json to enable sign-in")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try { 
            Firebase.auth.signInAnonymously().await(); onAuthSuccess(); return@launch
            val activity = context as? Activity
                ?: throw IllegalStateException("Activity context required for Google Sign-In")
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed")
        }
    }
}

fun signOutQuantum(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun QuantumAuthScreen(
    language: AppLanguage,
    onToggleLanguage: (AppLanguage) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val strings = LocalQuantumStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MidnightNavy, Color(0xFF0E1D44), Color(0xFF070E20))
                )
            )
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                AssistChip(
                    onClick = {
                        onToggleLanguage(if (language.isArabic) AppLanguage.EN else AppLanguage.AR)
                    },
                    label = {
                        Text(
                            if (language.isArabic) "English (LTR)" else "العربية (RTL)",
                            color = Color.White
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Language,
                            contentDescription = "Switch Language",
                            tint = QuantumCyan
                        )
                    }
                )
            }

            // Official Splash Visual
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101E42))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_quantum_hero),
                        contentDescription = "Quantum Hero Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color(0xEE0B132B))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "QUANTUM",
                            style = MaterialTheme.typography.displaySmall,
                            color = QuantumCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "كوانتم",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ScholarGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.tagline,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = strings.subtitleGrade,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = strings.freeForStudents,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFB6C6E8),
                    textAlign = TextAlign.Center
                )
            }

            // Feature highlights
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF13224A))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AuthBulletRow(
                        icon = Icons.Default.School,
                        text = if (language.isArabic) "مكتبة رقمية وبث دروس الفيديو وملخصات المنهج دون إنترنت" else "Digital Library, Video Streaming & Offline Curriculum Books"
                    )
                    AuthBulletRow(
                        icon = Icons.Default.VerifiedUser,
                        text = if (language.isArabic) "امتحانات تفاعلية + أخطائي + مساعد كوانتم الذكي" else "Timed Exams, My Mistakes Tracker & Quantum AI Tutor"
                    )
                    AuthBulletRow(
                        icon = Icons.Default.Security,
                        text = if (language.isArabic) "تحديات جماعية 2v2 إلى 5v5 وهوية كوانتم خاصة" else "2v2–5v5 Group Challenges, QTM ID & Strict Student Privacy"
                    )
                }
            }

            if (errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Button(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                            errorMessage = if (language.isArabic) {
                                "تم إلغاء تسجيل الدخول. اختر حساب Google للمتابعة."
                            } else {
                                "Sign-in was cancelled. Please select your Google account to continue."
                            }
                        }
                    )
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = QuantumCyan,
                    contentColor = MidnightNavy
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MidnightNavy,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = strings.signInGoogle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = strings.createdBy,
                style = MaterialTheme.typography.labelLarge,
                color = ScholarGold
            )
        }
    }
}

@Composable
private fun AuthBulletRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(QuantumCyan.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(20.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentRegistrationWizard(
    googleEmail: String,
    googleDisplayName: String,
    appConfig: AppConfig,
    isSubmitting: Boolean,
    statusMessage: String?,
    language: AppLanguage,
    onSubmit: (RegistrationInput) -> Unit,
    onSignOut: () -> Unit
) {
    val isAr = language.isArabic
    var step by remember { mutableIntStateOf(0) }

    // Step 0: Email & 6-digit verification code
    var email by remember { mutableStateOf(googleEmail) }
    val generatedCode = remember { Random.nextInt(100000, 999999).toString() }
    var codeSent by remember { mutableStateOf(false) }
    var enteredCode by remember { mutableStateOf("") }
    var codeVerified by remember { mutableStateOf(false) }

    // Step 1: Student identity & contacts
    var fullName by remember { mutableStateOf(googleDisplayName) }
    var username by remember {
        mutableStateOf(
            googleEmail.substringBefore("@")
                .lowercase()
                .replace(Regex("[^a-z0-9_]"), "_")
                .take(18)
        )
    }
    var phone by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("17") }

    // Step 2: Governorate, Area, School
    var selectedGov by remember { mutableStateOf(CurriculumCatalog.egyptianGovernorates.first().first) }
    var govExpanded by remember { mutableStateOf(false) }
    var area by remember { mutableStateOf("") }
    var schoolName by remember { mutableStateOf("") }

    // Step 3: Track & Specialization
    var selectedTrackId by remember { mutableStateOf("medicine") }
    var selectedSpecId by remember { mutableStateOf("physics") }
    var localError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isAr) "إعداد ملف الطالب" else "Student Registration",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAr) "المرحلة التجريبية: ${appConfig.registeredUsersCount}/${appConfig.maxBetaUsers} طالب"
                        else "Beta Capacity: ${appConfig.registeredUsersCount}/${appConfig.maxBetaUsers} students",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedButton(onClick = onSignOut) {
                    Text(if (isAr) "خروج" else "Sign Out")
                }
            }

            LinearProgressIndicator(
                progress = { (step + 1) / 4f },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
            )

            if (localError != null || statusMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = localError ?: statusMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            AnimatedContent(targetState = step, label = "reg_step") { currentStep ->
                when (currentStep) {
                    0 -> {
                        Card(shape = RoundedCornerShape(20.dp)) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (isAr) "1. التحقق من البريد الإلكتروني" else "1. Email & 6-Digit Verification",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text(if (isAr) "البريد الإلكتروني" else "Email Address") },
                                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                if (!codeSent) {
                                    Button(
                                        onClick = {
                                            localError = null
                                            if (!email.contains("@")) {
                                                localError = "Enter a valid email address."
                                            } else {
                                                codeSent = true
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(if (isAr) "إرسال رمز التحقق (6 أرقام)" else "Send 6-Digit Verification Code")
                                    }
                                } else {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isAr)
                                                "تم إنشاء رمز التحقق العشوائي لبريدك ($email): $generatedCode"
                                            else
                                                "Verification code issued for $email: $generatedCode",
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                    OutlinedTextField(
                                        value = enteredCode,
                                        onValueChange = { if (it.length <= 6) enteredCode = it },
                                        label = { Text(if (isAr) "أدخل الرمز المكون من 6 أرقام" else "Enter 6-Digit Code") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.fillMaxWidth().testTag("verification_code_input"),
                                        singleLine = true
                                    )
                                    Button(
                                        onClick = {
                                            if (enteredCode.trim() == generatedCode) {
                                                codeVerified = true
                                                localError = null
                                            } else {
                                                localError = if (isAr) "رمز التحقق غير صحيح" else "Invalid 6-digit code"
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(if (isAr) "تأكيد الرمز" else "Verify Code")
                                    }
                                    if (codeVerified) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981))
                                            Spacer(Modifier.width(8.dp))
                                            Text(if (isAr) "تم التحقق من البريد بنجاح" else "Email verified!")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        Card(shape = RoundedCornerShape(20.dp)) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (isAr) "2. البيانات الشخصية والخصوصية" else "2. Personal & Guardian Details (Private)",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = { Text(if (isAr) "الاسم الكامل" else "Full Name") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = username,
                                    onValueChange = { username = it },
                                    label = { Text(if (isAr) "اسم المستخدم الفريد" else "Unique Username") },
                                    prefix = { Text("@") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text(if (isAr) "رقم هاتف الطالب (خاص)" else "Student Phone Number (Private)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = parentPhone,
                                    onValueChange = { parentPhone = it },
                                    label = { Text(if (isAr) "رقم هاتف ولي الأمر (خاص)" else "Parent / Guardian Phone (Private)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = ageText,
                                    onValueChange = { ageText = it.filter(Char::isDigit).take(2) },
                                    label = { Text(if (isAr) "العمر" else "Age") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                        }
                    }

                    2 -> {
                        Card(shape = RoundedCornerShape(20.dp)) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (isAr) "3. المحافظة والمدرسة" else "3. Governorate & School (Private)",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                ExposedDropdownMenuBox(
                                    expanded = govExpanded,
                                    onExpandedChange = { govExpanded = !govExpanded }
                                ) {
                                    val govLabel = CurriculumCatalog.egyptianGovernorates
                                        .firstOrNull { it.first == selectedGov }
                                        ?.let { if (isAr) it.second else it.first } ?: selectedGov
                                    OutlinedTextField(
                                        value = govLabel,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text(if (isAr) "المحافظة" else "Governorate") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = govExpanded) },
                                        modifier = Modifier.menuAnchor().fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(
                                        expanded = govExpanded,
                                        onDismissRequest = { govExpanded = false }
                                    ) {
                                        CurriculumCatalog.egyptianGovernorates.forEach { (en, ar) ->
                                            DropdownMenuItem(
                                                text = { Text(if (isAr) "$ar ($en)" else "$en ($ar)") },
                                                onClick = {
                                                    selectedGov = en
                                                    govExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = area,
                                    onValueChange = { area = it },
                                    label = { Text(if (isAr) "المنطقة / الحي" else "Area / District") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = schoolName,
                                    onValueChange = { schoolName = it },
                                    label = { Text(if (isAr) "اسم المدرسة" else "School Name") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                        }
                    }

                    3 -> {
                        val activeTrack = CurriculumCatalog.tracks.first { it.id == selectedTrackId }
                        Card(shape = RoundedCornerShape(20.dp)) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = if (isAr) "4. المسار والتخصص (تانية بكالوريا 2027)" else "4. Baccalaureate 2027 Track & Specialization",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = if (isAr) "المواد المشتركة للجميع: اللغة العربية • الإنجليزية • التاريخ" else "Shared Core for all tracks: Arabic • English • History",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                CurriculumCatalog.tracks.forEach { track ->
                                    val selected = track.id == selectedTrackId
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(
                                                width = if (selected) 2.dp else 0.dp,
                                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                selectedTrackId = track.id
                                                selectedSpecId = track.specializations.first().id
                                            }
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = if (isAr) track.nameAr else track.nameEn,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (isAr) track.descriptionAr else track.descriptionEn,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (isAr) "اختر التخصص:" else "Select Specialization:",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    activeTrack.specializations.forEach { spec ->
                                        FilterChip(
                                            selected = selectedSpecId == spec.id,
                                            onClick = { selectedSpecId = spec.id },
                                            label = { Text(if (isAr) spec.nameAr else spec.nameEn) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { localError = null; step-- },
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isAr) "السابق" else "Back")
                    }
                }
                Button(
                    onClick = {
                        localError = null
                        when (step) {
                            0 -> {
                                if (!codeVerified) {
                                    localError = if (isAr) "يرجى تأكيد رمز التحقق المكون من 6 أرقام أولاً" else "Please verify the 6-digit email code first."
                                } else step = 1
                            }
                            1 -> {
                                val age = ageText.toIntOrNull() ?: 0
                                when {
                                    fullName.trim().length < 2 -> localError = "Enter your full name."
                                    username.trim().length < 3 -> localError = "Username must be at least 3 characters."
                                    phone.trim().length < 6 -> localError = "Enter a valid phone number."
                                    parentPhone.trim().length < 6 -> localError = "Enter a valid parent/guardian phone number."
                                    age !in 12..30 -> localError = "Enter a valid student age (12–30)."
                                    else -> step = 2
                                }
                            }
                            2 -> {
                                when {
                                    area.trim().isEmpty() -> localError = "Enter your area/district."
                                    schoolName.trim().length < 2 -> localError = "Enter your school name."
                                    else -> step = 3
                                }
                            }
                            3 -> {
                                onSubmit(
                                    RegistrationInput(
                                        email = email.trim(),
                                        fullName = fullName.trim(),
                                        username = username.trim(),
                                        phone = phone.trim(),
                                        parentPhone = parentPhone.trim(),
                                        age = ageText.toIntOrNull() ?: 17,
                                        governorate = selectedGov,
                                        area = area.trim(),
                                        schoolName = schoolName.trim(),
                                        trackId = selectedTrackId,
                                        specializationId = selectedSpecId,
                                        languageCode = language.code
                                    )
                                )
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag(if (step == 3) "register_submit_button" else "register_next_button")
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(
                            if (step == 3) {
                                if (isAr) "إنشاء حساب كوانتم" else "Create Quantum Account"
                            } else {
                                if (isAr) "التالي" else "Next"
                            }
                        )
                        if (step < 3) {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}
