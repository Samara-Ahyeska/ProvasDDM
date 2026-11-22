@file:Suppress("SpellCheckingInspection")

package com.example.prova6.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prova6.repository.AuthRepository
import com.example.prova6.ui.theme.AlertRed
import com.example.prova6.ui.theme.CardBorderColor
import com.example.prova6.ui.theme.DividerSoft
import com.example.prova6.ui.theme.TextPrimary
import com.example.prova6.ui.theme.TextSecondary

private val ProfileCreamBg = Color(0xFFF6F3EB)
private val ProfileNavBlue = Color(0xFF4B49AC)
private val ProfileForestGreen = Color(0xFF1F6A48)
private val ProfileCardSurface = Color(0xFFFFFFFF)
private val ProfileSoftChip = Color(0xFFE7F2EC)

private val ProfileDarkBg = Color(0xFF14131A)
private val ProfileDarkCard = Color(0xFF21202B)
private val ProfileDarkFieldBg = Color(0xFF2B2938)
private val ProfileDarkChip = Color(0xFF22362C)
private val ProfileDarkTextPrimary = Color(0xFFF4F2FA)
private val ProfileDarkTextSecondary = Color(0xFFB6B2C8)
private val ProfileDarkBorder = Color(0xFF343242)

@Composable
fun ProfileRoute(
    repository: AuthRepository? = null,
    isDarkMode: Boolean = false,
    onBack: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val authRepository: AuthRepository = remember(repository, context) {
        repository ?: AuthRepository(context.applicationContext)
    }
    val initialProfile = remember(authRepository) { authRepository.currentUserProfile() }

    var fullName: String by remember(initialProfile.uid) {
        mutableStateOf(initialProfile.fullName)
    }
    var nickname: String by remember(initialProfile.uid) {
        mutableStateOf(initialProfile.nickname)
    }
    var currentPassword: String by remember { mutableStateOf("") }
    var newPassword: String by remember { mutableStateOf("") }
    var confirmNewPassword: String by remember { mutableStateOf("") }

    var isSavingProfile: Boolean by remember { mutableStateOf(false) }
    var isChangingPassword: Boolean by remember { mutableStateOf(false) }
    var profileMessage: String? by remember { mutableStateOf(null) }
    var profileError: String? by remember { mutableStateOf(null) }
    var passwordError: String? by remember { mutableStateOf(null) }

    val anyBusy = isSavingProfile || isChangingPassword

    fun handleSaveProfile() {
        profileMessage = null
        profileError = null

        val cleanName = fullName.trim()
        val cleanNickname = nickname.trim().substringBefore(",").trim()

        if (cleanName.isEmpty()) {
            profileError = "Informe seu nome."
            return
        }

        isSavingProfile = true
        authRepository.updateProfileDetails(cleanName, cleanNickname) { result ->
            isSavingProfile = false
            result.onSuccess {
                nickname = cleanNickname
                profileMessage = if (cleanNickname.isNotEmpty()) {
                    "Perfil salvo! Apelido \"$cleanNickname\" exibido na Visão geral."
                } else {
                    "Nome atualizado com sucesso."
                }
            }.onFailure { throwable ->
                profileError = throwable.message ?: "Não foi possível salvar o perfil."
            }
        }
    }

    fun handleChangePassword() {
        passwordError = null
        val cleanCurrent = currentPassword
        val cleanNew = newPassword
        val cleanConfirm = confirmNewPassword

        if (cleanNew.length < 6) {
            passwordError = "A nova senha deve ter pelo menos 6 caracteres."
            return
        }
        if (cleanNew != cleanConfirm) {
            passwordError = "A confirmação da senha não confere."
            return
        }

        isChangingPassword = true
        authRepository.changePasswordAndSignOut(cleanCurrent, cleanNew) { result ->
            isChangingPassword = false
            result.onSuccess {
                onSignedOut()
            }.onFailure { throwable ->
                passwordError = throwable.message ?: "Não foi possível alterar a senha."
            }
        }
    }

    ProfileScreen(
        userEmail = initialProfile.email,
        fullName = fullName,
        nickname = nickname,
        currentPassword = currentPassword,
        newPassword = newPassword,
        confirmNewPassword = confirmNewPassword,
        isSavingProfile = isSavingProfile,
        isChangingPassword = isChangingPassword,
        anyBusy = anyBusy,
        profileMessage = profileMessage,
        profileError = profileError,
        passwordError = passwordError,
        isDarkMode = isDarkMode,
        onBack = onBack,
        onFullNameChange = {
            fullName = it
            profileMessage = null
            profileError = null
        },
        onNicknameChange = {
            nickname = it
            profileMessage = null
            profileError = null
        },
        onCurrentPasswordChange = {
            currentPassword = it
            passwordError = null
        },
        onNewPasswordChange = {
            newPassword = it
            passwordError = null
        },
        onConfirmNewPasswordChange = {
            confirmNewPassword = it
            passwordError = null
        },
        onSaveProfile = { handleSaveProfile() },
        onChangePassword = { handleChangePassword() },
        onLogout = {
            authRepository.signOut()
            onSignedOut()
        }
    )
}

@Composable
fun ProfileScreen(
    userEmail: String,
    fullName: String,
    nickname: String,
    currentPassword: String,
    newPassword: String,
    confirmNewPassword: String,
    isSavingProfile: Boolean,
    isChangingPassword: Boolean,
    anyBusy: Boolean,
    profileMessage: String?,
    profileError: String?,
    passwordError: String?,
    isDarkMode: Boolean = false,
    onBack: () -> Unit,
    onFullNameChange: (String) -> Unit,
    onNicknameChange: (String) -> Unit,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmNewPasswordChange: (String) -> Unit,
    onSaveProfile: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit
) {
    var showPasswords by remember { mutableStateOf(false) }

    val screenBg = if (isDarkMode) ProfileDarkBg else ProfileCreamBg
    val cardBg = if (isDarkMode) ProfileDarkCard else ProfileCardSurface
    val fieldBg = if (isDarkMode) ProfileDarkFieldBg else ProfileCardSurface
    val chipBg = if (isDarkMode) ProfileDarkChip else ProfileSoftChip
    val primaryText = if (isDarkMode) ProfileDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) ProfileDarkTextSecondary else TextSecondary
    val borderColor = if (isDarkMode) ProfileDarkBorder else CardBorderColor
    val dividerColor = if (isDarkMode) ProfileDarkBorder else DividerSoft
    val positiveTextColor = if (isDarkMode) Color(0xFF6AD49E) else ProfileForestGreen
    val iconTint = if (isDarkMode) Color(0xFFB7B2FF) else ProfileNavBlue
    val dangerColor = if (isDarkMode) Color(0xFFFF8A80) else AlertRed

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = fieldBg,
        unfocusedContainerColor = fieldBg,
        disabledContainerColor = fieldBg.copy(alpha = 0.7f),
        focusedBorderColor = ProfileNavBlue,
        unfocusedBorderColor = borderColor,
        focusedTextColor = primaryText,
        unfocusedTextColor = primaryText,
        focusedLabelColor = primaryText,
        unfocusedLabelColor = secondaryText,
        cursorColor = ProfileNavBlue
    )

    Scaffold(
        containerColor = screenBg,
        topBar = {
            Surface(
                color = ProfileNavBlue,
                shape = RectangleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, enabled = !anyBusy) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "Perfil",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(screenBg)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = cardBg,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val initialLetter = (nickname.trim().ifEmpty { fullName.trim() })
                            .firstOrNull()
                            ?.uppercaseChar()
                            ?.toString()
                            ?: "L"

                        Column(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(chipBg),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = initialLetter,
                                color = positiveTextColor,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = nickname.trim().ifEmpty { fullName.trim().ifEmpty { "Usuário Listfy" } },
                                color = primaryText,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (userEmail.isNotBlank()) {
                                Text(
                                    text = userEmail,
                                    color = secondaryText,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = dividerColor, thickness = 1.dp)

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = onFullNameChange,
                        label = { Text("Nome completo") },
                        placeholder = { Text("Seu nome", color = secondaryText) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = iconTint
                            )
                        },
                        singleLine = true,
                        enabled = !anyBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nickname,
                        onValueChange = onNicknameChange,
                        label = { Text("Apelido (exibido na tela inicial)") },
                        placeholder = { Text("Ex.: Sam, Casa, Dri", color = secondaryText) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Badge,
                                contentDescription = null,
                                tint = iconTint
                            )
                        },
                        singleLine = true,
                        enabled = !anyBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (profileError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = dangerColor.copy(alpha = if (isDarkMode) 0.16f else 0.10f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = profileError,
                                color = dangerColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    if (profileMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = chipBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = profileMessage,
                                color = positiveTextColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = onSaveProfile,
                        enabled = !anyBusy,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ProfileForestGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        if (isSavingProfile) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = "Salvar nome e apelido",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = cardBg,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Alterar senha",
                        color = primaryText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Após alterar a senha, você será desconectado automaticamente por segurança.",
                        color = secondaryText,
                        fontSize = 13.sp
                    )

                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = onCurrentPasswordChange,
                        label = { Text("Senha atual") },
                        placeholder = { Text("Digite sua senha atual", color = secondaryText) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = iconTint
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { showPasswords = !showPasswords }) {
                                Icon(
                                    imageVector = if (showPasswords) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = if (showPasswords) {
                                        "Ocultar senhas"
                                    } else {
                                        "Mostrar senhas"
                                    },
                                    tint = secondaryText
                                )
                            }
                        },
                        visualTransformation = if (showPasswords) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        enabled = !anyBusy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = onNewPasswordChange,
                        label = { Text("Nova senha") },
                        placeholder = { Text("Mínimo de 6 caracteres", color = secondaryText) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = iconTint
                            )
                        },
                        visualTransformation = if (showPasswords) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        enabled = !anyBusy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = confirmNewPassword,
                        onValueChange = onConfirmNewPasswordChange,
                        label = { Text("Confirmar nova senha") },
                        placeholder = { Text("Repita a nova senha", color = secondaryText) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = iconTint
                            )
                        },
                        visualTransformation = if (showPasswords) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        enabled = !anyBusy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (passwordError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = dangerColor.copy(alpha = if (isDarkMode) 0.16f else 0.10f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = passwordError,
                                color = dangerColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = onChangePassword,
                        enabled = !anyBusy,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ProfileNavBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        if (isChangingPassword) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = "Alterar senha e sair",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onLogout,
                enabled = !anyBusy,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, dangerColor),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = dangerColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sair da conta",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}