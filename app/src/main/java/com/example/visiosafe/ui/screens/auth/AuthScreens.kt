package com.example.visiosafe.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.visiosafe.R
import com.example.visiosafe.data.repository.AuthResult
import com.example.visiosafe.data.repository.AuthSessionRepository
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    authSessionRepository: AuthSessionRepository,
    onAuthenticated: () -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit
) {
    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by rememberSaveable {
        mutableStateOf("")
    }

    var passwordVisible by rememberSaveable {
        mutableStateOf(false)
    }

    var errorMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var isSubmitting by rememberSaveable {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()
    val passwordFocusRequester = remember {
        FocusRequester()
    }

    val focusManager = LocalFocusManager.current

    fun submitLogin() {
        if (isSubmitting) {
            return
        }

        if (
            email.trim().isBlank() ||
            password.length < 8
        ) {
            errorMessage =
                "Ingresa un correo y una contraseña válida."
            return
        }

        focusManager.clearFocus()

        scope.launch {
            isSubmitting = true
            errorMessage = null

            when (
                val result = authSessionRepository.login(
                    email = email,
                    password = password
                )
            ) {
                is AuthResult.Success -> {
                    onAuthenticated()
                }

                is AuthResult.Failure -> {
                    errorMessage = result.message
                }
            }

            isSubmitting = false
        }
    }

    AuthScreenContainer(
        title = "Bienvenido",
        subtitle = "Inicia sesión para respaldar tus turnos y mantener tu historial sincronizado."
    ) {
        AuthTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = null
            },
            label = "Correo electrónico",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = null
                )
            },
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            onImeAction = {
                passwordFocusRequester.requestFocus()
            }
        )

        Spacer(Modifier.height(14.dp))

        AuthTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = null
            },
            label = "Contraseña",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null
                )
            },
            keyboardType = KeyboardType.Password,
            isPassword = true,
            passwordVisible = passwordVisible,
            onPasswordVisibilityChanged = {
                passwordVisible = !passwordVisible
            },
            focusRequester = passwordFocusRequester,
            imeAction = ImeAction.Done,
            onImeAction = {
                focusManager.clearFocus()
                submitLogin()
            }
        )

        if (errorMessage != null) {
            AuthMessage(
                text = errorMessage.orEmpty(),
                color = Color(0xFFFF6675)
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            enabled = !isSubmitting &&
                    email.trim().isNotBlank() &&
                    password.length >= 8,
            onClick = ::submitLogin,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00C8FF),
                contentColor = Color(0xFF00111E)
            )
        ) {
            Text(
                text = if (isSubmitting) {
                    "Iniciando sesión..."
                } else {
                    "Iniciar sesión"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(Modifier.height(8.dp))

        TextButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onForgotPassword,
            enabled = !isSubmitting
        ) {
            Text(
                text = "¿Olvidaste tu contraseña?",
                color = Color(0xFF8A9AB9),
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(6.dp))

        TextButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onRegister,
            enabled = !isSubmitting
        ) {
            Text(
                text = "¿No tienes cuenta? Regístrate",
                color = Color(0xFF00C8FF),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun RegisterScreen(
    authSessionRepository: AuthSessionRepository,
    onVerificationRequired: (String) -> Unit,
    onLogin: () -> Unit
) {
    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by rememberSaveable {
        mutableStateOf("")
    }

    var confirmPassword by rememberSaveable {
        mutableStateOf("")
    }

    var passwordVisible by rememberSaveable {
        mutableStateOf(false)
    }

    var confirmPasswordVisible by rememberSaveable {
        mutableStateOf(false)
    }

    var errorMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var isSubmitting by rememberSaveable {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()
    val passwordFocusRequester = remember {
        FocusRequester()
    }

    val confirmPasswordFocusRequester = remember {
        FocusRequester()
    }

    val focusManager = LocalFocusManager.current

    fun submitRegister() {
        if (isSubmitting) {
            return
        }

        if (
            email.trim().isBlank() ||
            password.length < 8 ||
            confirmPassword.length < 8
        ) {
            errorMessage =
                "Completa todos los campos con una contraseña de al menos 8 caracteres."
            return
        }

        if (password != confirmPassword) {
            errorMessage = "Las contraseñas no coinciden."
            return
        }

        focusManager.clearFocus()

        scope.launch {
            isSubmitting = true
            errorMessage = null

            when (
                val result =
                    authSessionRepository.requestRegistration(
                        email = email,
                        password = password
                    )
            ) {
                is AuthResult.Success -> {
                    onVerificationRequired(
                        result.data.email
                    )
                }

                is AuthResult.Failure -> {
                    errorMessage = result.message
                }
            }

            isSubmitting = false
        }
    }

    AuthScreenContainer(
        title = "Crea tu cuenta",
        subtitle = "Te enviaremos un código para verificar que tienes acceso a tu correo."
    ) {
        AuthTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = null
            },
            label = "Correo electrónico",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = null
                )
            },
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            onImeAction = {
                passwordFocusRequester.requestFocus()
            }
        )

        Spacer(Modifier.height(14.dp))

        AuthTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = null
            },
            label = "Contraseña",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null
                )
            },
            keyboardType = KeyboardType.Password,
            isPassword = true,
            passwordVisible = passwordVisible,
            onPasswordVisibilityChanged = {
                passwordVisible = !passwordVisible
            },
            focusRequester = passwordFocusRequester,
            imeAction = ImeAction.Next,
            onImeAction = {
                confirmPasswordFocusRequester.requestFocus()
            }
        )

        Spacer(Modifier.height(14.dp))

        AuthTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                errorMessage = null
            },
            label = "Confirmar contraseña",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null
                )
            },
            keyboardType = KeyboardType.Password,
            isPassword = true,
            passwordVisible = confirmPasswordVisible,
            onPasswordVisibilityChanged = {
                confirmPasswordVisible = !confirmPasswordVisible
            },
            focusRequester = confirmPasswordFocusRequester,
            imeAction = ImeAction.Done,
            onImeAction = ::submitRegister
        )

        if (errorMessage != null) {
            AuthMessage(
                text = errorMessage.orEmpty(),
                color = Color(0xFFFF6675)
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            enabled = !isSubmitting &&
                    email.trim().isNotBlank() &&
                    password.length >= 8 &&
                    confirmPassword.length >= 8,
            onClick = ::submitRegister,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00C8FF),
                contentColor = Color(0xFF00111E)
            )
        ) {
            Text(
                text = if (isSubmitting) {
                    "Enviando código..."
                } else {
                    "Enviar código"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        TextButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onLogin,
            enabled = !isSubmitting
        ) {
            Text(
                text = "¿Ya tienes cuenta? Inicia sesión",
                color = Color(0xFF00C8FF),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun VerifyEmailScreen(
    email: String,
    authSessionRepository: AuthSessionRepository,
    onAuthenticated: () -> Unit,
    onUseAnotherEmail: () -> Unit
) {
    var code by rememberSaveable {
        mutableStateOf("")
    }

    var errorMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var infoMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var isSubmitting by rememberSaveable {
        mutableStateOf(false)
    }

    var isResending by rememberSaveable {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    fun verifyCode() {
        if (isSubmitting || isResending) {
            return
        }

        if (code.length != 8) {
            errorMessage = "Ingresa los 8 dígitos del código."
            return
        }

        focusManager.clearFocus()

        scope.launch {
            isSubmitting = true
            errorMessage = null
            infoMessage = null

            when (
                val result =
                    authSessionRepository
                        .verifyRegistrationAndLogin(
                            email = email,
                            code = code
                        )
            ) {
                is AuthResult.Success -> {
                    onAuthenticated()
                }

                is AuthResult.Failure -> {
                    errorMessage = result.message
                }
            }

            isSubmitting = false
        }
    }

    fun resendCode() {
        if (isSubmitting || isResending) {
            return
        }

        scope.launch {
            isResending = true
            errorMessage = null
            infoMessage = null

            when (
                val result =
                    authSessionRepository
                        .resendRegistrationCode(
                            email = email
                        )
            ) {
                is AuthResult.Success -> {
                    infoMessage =
                        "Te enviamos un nuevo código al correo."
                }

                is AuthResult.Failure -> {
                    errorMessage = result.message
                }
            }

            isResending = false
        }
    }

    AuthScreenContainer(
        title = "Verifica tu correo",
        subtitle = "Ingresa el código de 8 dígitos enviado a $email"
    ) {
        AuthTextField(
            value = code,
            onValueChange = {
                code = it
                    .filter(Char::isDigit)
                    .take(8)

                errorMessage = null
                infoMessage = null
            },
            label = "Código de verificación",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null
                )
            },
            keyboardType = KeyboardType.NumberPassword,
            imeAction = ImeAction.Done,
            onImeAction = ::verifyCode
        )

        if (errorMessage != null) {
            AuthMessage(
                text = errorMessage.orEmpty(),
                color = Color(0xFFFF6675)
            )
        }

        if (infoMessage != null) {
            AuthMessage(
                text = infoMessage.orEmpty(),
                color = Color(0xFF00C8FF)
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            enabled = !isSubmitting &&
                    !isResending &&
                    code.length == 8,
            onClick = ::verifyCode,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00C8FF),
                contentColor = Color(0xFF00111E)
            )
        ) {
            Text(
                text = if (isSubmitting) {
                    "Verificando..."
                } else {
                    "Verificar y continuar"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(Modifier.height(10.dp))

        TextButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSubmitting && !isResending,
            onClick = ::resendCode
        ) {
            Text(
                text = if (isResending) {
                    "Enviando..."
                } else {
                    "Reenviar código"
                },
                color = Color(0xFF00C8FF),
                fontWeight = FontWeight.SemiBold
            )
        }

        TextButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSubmitting && !isResending,
            onClick = onUseAnotherEmail
        ) {
            Text(
                text = "Usar otro correo",
                color = Color(0xFF8A9AB9),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    authSessionRepository: AuthSessionRepository,
    onResetCodeRequested: (String) -> Unit,
    onBack: () -> Unit
) {
    var email by rememberSaveable {
        mutableStateOf("")
    }

    var errorMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var isSubmitting by rememberSaveable {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    fun requestCode() {
        if (isSubmitting) {
            return
        }

        if (email.trim().isBlank()) {
            errorMessage = "Ingresa tu correo electrónico."
            return
        }

        focusManager.clearFocus()

        scope.launch {
            isSubmitting = true
            errorMessage = null

            when (
                val result =
                    authSessionRepository.requestPasswordReset(
                        email = email
                    )
            ) {
                is AuthResult.Success -> {
                    onResetCodeRequested(
                        email.trim()
                    )
                }

                is AuthResult.Failure -> {
                    errorMessage = result.message
                }
            }

            isSubmitting = false
        }
    }

    AuthScreenContainer(
        title = "Recupera tu contraseña",
        subtitle = "Te enviaremos un código al correo asociado a tu cuenta."
    ) {
        AuthTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = null
            },
            label = "Correo electrónico",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = null
                )
            },
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Done,
            onImeAction = ::requestCode
        )

        if (errorMessage != null) {
            AuthMessage(
                text = errorMessage.orEmpty(),
                color = Color(0xFFFF6675)
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            enabled = !isSubmitting &&
                    email.trim().isNotBlank(),
            onClick = ::requestCode,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00C8FF),
                contentColor = Color(0xFF00111E)
            )
        ) {
            Text(
                text = if (isSubmitting) {
                    "Enviando..."
                } else {
                    "Enviar código"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        TextButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onBack,
            enabled = !isSubmitting
        ) {
            Text(
                text = "Volver a iniciar sesión",
                color = Color(0xFF00C8FF),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun ResetPasswordScreen(
    email: String,
    authSessionRepository: AuthSessionRepository,
    onPasswordReset: () -> Unit,
    onBack: () -> Unit
) {
    var code by rememberSaveable {
        mutableStateOf("")
    }

    var newPassword by rememberSaveable {
        mutableStateOf("")
    }

    var confirmPassword by rememberSaveable {
        mutableStateOf("")
    }

    var newPasswordVisible by rememberSaveable {
        mutableStateOf(false)
    }

    var confirmPasswordVisible by rememberSaveable {
        mutableStateOf(false)
    }

    var errorMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var isSubmitting by rememberSaveable {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()
    val passwordFocusRequester = remember {
        FocusRequester()
    }

    val confirmPasswordFocusRequester = remember {
        FocusRequester()
    }

    val focusManager = LocalFocusManager.current

    fun submitReset() {
        if (isSubmitting) {
            return
        }

        if (
            code.length != 8 ||
            newPassword.length < 8 ||
            confirmPassword.length < 8
        ) {
            errorMessage =
                "Completa el código y una contraseña de al menos 8 caracteres."
            return
        }

        if (newPassword != confirmPassword) {
            errorMessage = "Las contraseñas no coinciden."
            return
        }

        focusManager.clearFocus()

        scope.launch {
            isSubmitting = true
            errorMessage = null

            when (
                val result =
                    authSessionRepository.confirmPasswordReset(
                        email = email,
                        code = code,
                        newPassword = newPassword
                    )
            ) {
                is AuthResult.Success -> {
                    onPasswordReset()
                }

                is AuthResult.Failure -> {
                    errorMessage = result.message
                }
            }

            isSubmitting = false
        }
    }

    AuthScreenContainer(
        title = "Nueva contraseña",
        subtitle = "Ingresa el código enviado a $email y crea una nueva contraseña."
    ) {
        AuthTextField(
            value = code,
            onValueChange = {
                code = it
                    .filter(Char::isDigit)
                    .take(8)

                errorMessage = null
            },
            label = "Código de verificación",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null
                )
            },
            keyboardType = KeyboardType.NumberPassword,
            imeAction = ImeAction.Next,
            onImeAction = {
                passwordFocusRequester.requestFocus()
            }
        )

        Spacer(Modifier.height(14.dp))

        AuthTextField(
            value = newPassword,
            onValueChange = {
                newPassword = it
                errorMessage = null
            },
            label = "Nueva contraseña",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null
                )
            },
            keyboardType = KeyboardType.Password,
            isPassword = true,
            passwordVisible = newPasswordVisible,
            onPasswordVisibilityChanged = {
                newPasswordVisible = !newPasswordVisible
            },
            focusRequester = passwordFocusRequester,
            imeAction = ImeAction.Next,
            onImeAction = {
                confirmPasswordFocusRequester.requestFocus()
            }
        )

        Spacer(Modifier.height(14.dp))

        AuthTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                errorMessage = null
            },
            label = "Confirmar nueva contraseña",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null
                )
            },
            keyboardType = KeyboardType.Password,
            isPassword = true,
            passwordVisible = confirmPasswordVisible,
            onPasswordVisibilityChanged = {
                confirmPasswordVisible =
                    !confirmPasswordVisible
            },
            focusRequester = confirmPasswordFocusRequester,
            imeAction = ImeAction.Done,
            onImeAction = ::submitReset
        )

        if (errorMessage != null) {
            AuthMessage(
                text = errorMessage.orEmpty(),
                color = Color(0xFFFF6675)
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            enabled = !isSubmitting &&
                    code.length == 8 &&
                    newPassword.length >= 8 &&
                    confirmPassword.length >= 8,
            onClick = ::submitReset,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00C8FF),
                contentColor = Color(0xFF00111E)
            )
        ) {
            Text(
                text = if (isSubmitting) {
                    "Actualizando..."
                } else {
                    "Actualizar contraseña"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        TextButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onBack,
            enabled = !isSubmitting
        ) {
            Text(
                text = "Volver",
                color = Color(0xFF8A9AB9),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun AuthMessage(
    text: String,
    color: Color
) {
    Spacer(Modifier.height(12.dp))

    Text(
        text = text,
        color = color,
        fontSize = 14.sp,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun AuthScreenContainer(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF020817),
                        Color(0xFF010B1F),
                        Color(0xFF00040C)
                    )
                )
            )
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(
                horizontal = 24.dp,
                vertical = 32.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(Modifier.height(32.dp))

        Image(
            painter = painterResource(
                id = R.drawable.visiosafe_logo
            ),
            contentDescription = "VisioSafe",
            modifier = Modifier.size(116.dp)
        )

        Spacer(Modifier.height(26.dp))

        Text(
            text = title,
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = subtitle,
            color = Color(0xFF8A9AB9),
            fontSize = 15.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(34.dp))

        content()

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: @Composable () -> Unit,
    keyboardType: KeyboardType,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordVisibilityChanged: (() -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {}
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (focusRequester != null) {
                    Modifier.focusRequester(focusRequester)
                } else {
                    Modifier
                }
            ),
        label = {
            Text(label)
        },
        singleLine = true,
        leadingIcon = leadingIcon,
        trailingIcon = {
            if (isPassword && onPasswordVisibilityChanged != null) {
                IconButton(
                    onClick = onPasswordVisibilityChanged
                ) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Outlined.VisibilityOff
                        } else {
                            Icons.Outlined.Visibility
                        },
                        contentDescription = if (passwordVisible) {
                            "Ocultar contraseña"
                        } else {
                            "Mostrar contraseña"
                        }
                    )
                }
            }
        },
        visualTransformation = if (
            isPassword && !passwordVisible
        ) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onNext = {
                onImeAction()
            },
            onDone = {
                onImeAction()
            }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF00C8FF),
            unfocusedBorderColor = Color(0xFF33435F),
            focusedLabelColor = Color(0xFF00C8FF),
            unfocusedLabelColor = Color(0xFF8A9AB9),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedLeadingIconColor = Color(0xFF00C8FF),
            unfocusedLeadingIconColor = Color(0xFF8A9AB9),
            focusedTrailingIconColor = Color(0xFF00C8FF),
            unfocusedTrailingIconColor = Color(0xFF8A9AB9),
            cursorColor = Color(0xFF00C8FF)
        ),
        shape = RoundedCornerShape(16.dp)
    )
}