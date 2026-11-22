@file:JvmName("ListfyAuthScreenKt")
@file:Suppress("SpellCheckingInspection")

package com.example.prova6.auth

import android.util.Patterns
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prova6.model.AuthMode
import com.example.prova6.repository.AuthRepository
import com.example.prova6.ui.theme.AlertRed
import com.example.prova6.ui.theme.CardBorderColor
import com.example.prova6.ui.theme.TextPrimary
import com.example.prova6.ui.theme.TextSecondary

private val AuthCreamBg = Color(0xFFF6F3EB)
private val AuthNavBlue = Color(0xFF4B49AC)
private val AuthForestGreen = Color(0xFF1F6A48)
private val AuthCardSurface = Color(0xFFFFFFFF)
private val AuthSoftChip = Color(0xFFE7F2EC)

private val AuthDarkBg = Color(0xFF14131A)
private val AuthDarkSurface = Color(0xFF21202B)
private val AuthDarkChip = Color(0xFF2B2838)
private val AuthDarkSoftChip = Color(0xFF1A2E24)
private val AuthDarkTextPrimary = Color(0xFFF4F2FA)
private val AuthDarkTextSecondary = Color(0xFFB6B2C8)
private val AuthDarkBorder = Color(0xFF343242)

@Composable
fun AuthRoute(
    repository: AuthRepository? = null,
    isDarkMode: Boolean = false,
    onAuthenticated: () -> Unit
) {
    val context = LocalContext.current
    val authRepository: AuthRepository = remember(repository, context) {
        repository ?: AuthRepository(context.applicationContext)
    }

    var authState by remember { mutableStateOf(AuthState()) }

    fun submitAuth() {
        val cleanName = authState.name.trim()
        val cleanEmail = authState.email.trim()
        val cleanPassword = authState.password

        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            authState = authState.copy(
                errorMessage = "Informe um endereço de e-mail válido.",
                infoMessage = null
            )
            return
        }
        if (cleanPassword.length < 6) {
            authState = authState.copy(
                errorMessage = "A senha deve ter no mínimo 6 caracteres.",
                infoMessage = null
            )
            return
        }
        if (authState.mode == AuthMode.REGISTER) {
            if (cleanName.isEmpty()) {
                authState = authState.copy(
                    errorMessage = "Informe seu nome para criar a conta.",
                    infoMessage = null
                )
                return
            }
            if (authState.confirmPassword != cleanPassword) {
                authState = authState.copy(
                    errorMessage = "As senhas não conferem.",
                    infoMessage = null
                )
                return
            }
        }

        authState = authState.copy(
            isLoading = true,
            errorMessage = null,
            infoMessage = null
        )

        if (authState.mode == AuthMode.LOGIN) {
            authRepository.signIn(cleanEmail, cleanPassword) { result ->
                result.onSuccess {
                    authState = authState.copy(isLoading = false)
                    onAuthenticated()
                }.onFailure { throwable ->
                    authState = authState.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Não foi possível entrar."
                    )
                }
            }
        } else {
            authRepository.register(cleanName, cleanEmail, cleanPassword) { result ->
                result.onSuccess {
                    authState = authState.copy(isLoading = false)
                    onAuthenticated()
                }.onFailure { throwable ->
                    authState = authState.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Não foi possível criar a conta."
                    )
                }
            }
        }
    }

    ListfyAuthScreen(
        isRegisterMode = authState.isRegisterMode,
        name = authState.name,
        email = authState.email,
        password = authState.password,
        confirmPassword = authState.confirmPassword,
        isLoading = authState.isLoading,
        errorMessage = authState.errorMessage,
        infoMessage = authState.infoMessage,
        isDarkMode = isDarkMode,
        onModeChange = { register: Boolean ->
            authState = authState.withMode(register)
        },
        onNameChange = { updatedName: String ->
            authState = authState.copy(name = updatedName, errorMessage = null)
        },
        onEmailChange = { updatedEmail: String ->
            authState = authState.copy(email = updatedEmail, errorMessage = null)
        },
        onPasswordChange = { updatedPassword: String ->
            authState = authState.copy(password = updatedPassword, errorMessage = null)
        },
        onConfirmPasswordChange = { updatedConfirm: String ->
            authState = authState.copy(confirmPassword = updatedConfirm, errorMessage = null)
        },
        onSubmit = { submitAuth() },
        onForgotPassword = {
            authState = authState.copy(
                errorMessage = null,
                infoMessage = null,
                isResetDialogOpen = true
            )
        }
    )

    if (authState.isResetDialogOpen) {
        ResetPasswordDialog(
            initialEmail = authState.email,
            isDarkMode = isDarkMode,
            onDismiss = {
                authState = authState.copy(isResetDialogOpen = false)
            },
            onSendReset = { targetEmail: String ->
                val cleanTarget = targetEmail.trim()
                if (!Patterns.EMAIL_ADDRESS.matcher(cleanTarget).matches()) {
                    authState = authState.copy(
                        isResetDialogOpen = false,
                        errorMessage = "Digite um e-mail válido para recuperar a senha."
                    )
                    return@ResetPasswordDialog
                }
                authState = authState.copy(
                    isLoading = true,
                    isResetDialogOpen = false,
                    errorMessage = null,
                    infoMessage = null
                )
                authRepository.sendPasswordReset(cleanTarget) { result ->
                    result.onSuccess {
                        authState = authState.copy(
                            isLoading = false,
                            infoMessage = "Enviamos um link de redefinição para $cleanTarget."
                        )
                    }.onFailure { throwable ->
                        authState = authState.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Não foi possível enviar o e-mail."
                        )
                    }
                }
            }
        )
    }
}

@Composable
fun ListfyAuthScreen(
    isRegisterMode: Boolean,
    name: String,
    email: String,
    password: String,
    confirmPassword: String,
    isLoading: Boolean,
    errorMessage: String?,
    infoMessage: String?,
    isDarkMode: Boolean = false,
    onModeChange: (Boolean) -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onForgotPassword: () -> Unit
) {
    var passwordVisible: Boolean by remember { mutableStateOf(false) }

    val screenBg = if (isDarkMode) AuthDarkBg else AuthCreamBg
    val cardSurface = if (isDarkMode) AuthDarkSurface else AuthCardSurface
    val unselectedPillBg = if (isDarkMode) AuthDarkChip else AuthCardSurface
    val softChipBg = if (isDarkMode) AuthDarkSoftChip else AuthSoftChip
    val primaryText = if (isDarkMode) AuthDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) AuthDarkTextSecondary else TextSecondary
    val borderColor = if (isDarkMode) AuthDarkBorder else CardBorderColor
    val iconAccent = if (isDarkMode) Color(0xFFB7B2FF) else AuthNavBlue
    val linkGreen = if (isDarkMode) Color(0xFF6AD49E) else AuthForestGreen
    val errorColor = if (isDarkMode) Color(0xFFFF8A80) else AlertRed

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = cardSurface,
        unfocusedContainerColor = cardSurface,
        focusedBorderColor = AuthNavBlue,
        unfocusedBorderColor = borderColor,
        focusedTextColor = primaryText,
        unfocusedTextColor = primaryText,
        focusedLabelColor = primaryText,
        unfocusedLabelColor = secondaryText
    )

    Scaffold(
        containerColor = screenBg,
        topBar = {
            Surface(
                color = AuthNavBlue,
                shape = RectangleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingCart,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "Listfy",
                        color = Color.White,
                        fontSize = 26.sp,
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
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isRegisterMode) "Criar sua conta" else "Bem-vindo de volta",
                    color = primaryText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isRegisterMode) {
                        "Sincronize sua despensa e suas listas de compras."
                    } else {
                        "Entre com sua conta para acessar sua despensa e listas."
                    },
                    color = secondaryText,
                    fontSize = 14.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AuthModePill(
                    label = "Entrar",
                    selected = !isRegisterMode,
                    unselectedColor = unselectedPillBg,
                    borderColor = borderColor,
                    textColor = primaryText,
                    onClick = { onModeChange(false) },
                    modifier = Modifier.weight(1f)
                )
                AuthModePill(
                    label = "Criar conta",
                    selected = isRegisterMode,
                    unselectedColor = unselectedPillBg,
                    borderColor = borderColor,
                    textColor = primaryText,
                    onClick = { onModeChange(true) },
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = cardSurface,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isRegisterMode) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = onNameChange,
                            label = { Text("Nome") },
                            placeholder = { Text("Seu nome", color = secondaryText) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = iconAccent
                                )
                            },
                            singleLine = true,
                            enabled = !isLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = onEmailChange,
                        label = { Text("E-mail") },
                        placeholder = { Text("voce@exemplo.com", color = secondaryText) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                tint = iconAccent
                            )
                        },
                        singleLine = true,
                        enabled = !isLoading,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        label = { Text("Senha") },
                        placeholder = { Text("Mínimo de 6 caracteres", color = secondaryText) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = iconAccent
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = if (passwordVisible) {
                                        "Ocultar senha"
                                    } else {
                                        "Mostrar senha"
                                    },
                                    tint = secondaryText
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        enabled = !isLoading,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isRegisterMode) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = onConfirmPasswordChange,
                            label = { Text("Confirmar senha") },
                            placeholder = { Text("Repita a senha", color = secondaryText) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = iconAccent
                                )
                            },
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            singleLine = true,
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (!isRegisterMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = onForgotPassword,
                                enabled = !isLoading
                            ) {
                                Text(
                                    text = "Esqueci minha senha",
                                    color = linkGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = errorColor.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage,
                                color = errorColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    if (infoMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = softChipBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = infoMessage,
                                color = linkGreen,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = onSubmit,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AuthForestGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text(
                                text = if (isRegisterMode) "Criar conta" else "Entrar",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isRegisterMode) {
                    "Já tem conta? Toque em Entrar acima."
                } else {
                    "Novo por aqui? Toque em Criar conta acima."
                },
                color = secondaryText,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AuthModePill(
    label: String,
    selected: Boolean,
    unselectedColor: Color = AuthCardSurface,
    borderColor: Color = CardBorderColor,
    textColor: Color = TextPrimary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) AuthNavBlue else unselectedColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) AuthNavBlue else borderColor
        ),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp)
        ) {
            Text(
                text = label,
                color = if (selected) Color.White else textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ResetPasswordDialog(
    initialEmail: String,
    isDarkMode: Boolean = false,
    onDismiss: () -> Unit,
    onSendReset: (String) -> Unit
) {
    var resetEmail: String by remember(initialEmail) { mutableStateOf(initialEmail) }
    val dialogSurface = if (isDarkMode) AuthDarkSurface else AuthCardSurface
    val primaryText = if (isDarkMode) AuthDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) AuthDarkTextSecondary else TextSecondary
    val borderColor = if (isDarkMode) AuthDarkBorder else CardBorderColor

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = dialogSurface,
        title = {
            Text(
                text = "Recuperar senha",
                color = primaryText,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Digite seu e-mail cadastrado para receber o link de redefinição.",
                    color = secondaryText,
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = resetEmail,
                    onValueChange = { updatedEmail: String -> resetEmail = updatedEmail },
                    label = { Text("E-mail") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = dialogSurface,
                        unfocusedContainerColor = dialogSurface,
                        focusedBorderColor = AuthNavBlue,
                        unfocusedBorderColor = borderColor,
                        focusedTextColor = primaryText,
                        unfocusedTextColor = primaryText,
                        focusedLabelColor = primaryText,
                        unfocusedLabelColor = secondaryText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSendReset(resetEmail) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuthForestGreen,
                    contentColor = Color.White
                )
            ) {
                Text("Enviar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = secondaryText)
            }
        }
    )
}