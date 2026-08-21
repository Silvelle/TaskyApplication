package com.example.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.designsystem.TaskyColors
import com.example.designsystem.TaskyDimensions
import com.example.designsystem.TaskyTypography

@Immutable
data class SignUpUiState(
    val email: String = "",
    val password: String = "",
    val repeatPassword: String = "",
    val passwordVisible: Boolean = false,
    val repeatPasswordVisible: Boolean = false,
    val passwordSuccessMessage: String? = null,
    val repeatPasswordError: String? = null,
    val repeatPasswordSuccessMessage: String? = null,
    val fieldsEnabled: Boolean = true,
    val isSignUpEnabled: Boolean = false,
)

/**
 * Screen-level entry point. State, validation, navigation, and authentication stay with the caller.
 */
@Composable
fun SignUpScreen(
    state: SignUpUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRepeatPasswordChange: (String) -> Unit,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    onRepeatPasswordVisibilityChange: (Boolean) -> Unit,
    onSignUpClick: () -> Unit,
    onLoginClick: () -> Unit,
    onGoogleSignUpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TaskyColors.AppBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
    ) {
        SignUpContent(
            state = state,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onRepeatPasswordChange = onRepeatPasswordChange,
            onPasswordVisibilityChange = onPasswordVisibilityChange,
            onRepeatPasswordVisibilityChange = onRepeatPasswordVisibilityChange,
            onSignUpClick = onSignUpClick,
            onLoginClick = onLoginClick,
            onGoogleSignUpClick = onGoogleSignUpClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = AuthContentMaxWidth)
                .fillMaxWidth()
                .fillMaxHeight(),
        )
    }
}

@Composable
fun SignUpContent(
    state: SignUpUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRepeatPasswordChange: (String) -> Unit,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    onRepeatPasswordVisibilityChange: (Boolean) -> Unit,
    onSignUpClick: () -> Unit,
    onLoginClick: () -> Unit,
    onGoogleSignUpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val passwordFocusRequester = remember { FocusRequester() }
    val repeatPasswordFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onSignUpClick()
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(
                start = TaskyDimensions.Space24,
                top = TaskyDimensions.Space32,
                end = TaskyDimensions.Space24,
                bottom = TaskyDimensions.Space20,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SignUpHeader()
        Spacer(Modifier.height(TaskyDimensions.Space32))
        SignUpAuthenticationContent(
            state = state,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onRepeatPasswordChange = onRepeatPasswordChange,
            onPasswordVisibilityChange = onPasswordVisibilityChange,
            onRepeatPasswordVisibilityChange = onRepeatPasswordVisibilityChange,
            onSignUpClick = submit,
            onGoogleSignUpClick = onGoogleSignUpClick,
            passwordFocusRequester = passwordFocusRequester,
            repeatPasswordFocusRequester = repeatPasswordFocusRequester,
        )
        Spacer(Modifier.height(TaskyDimensions.Space24))
        SignUpFooter(onLoginClick = onLoginClick)
    }
}

@Composable
private fun SignUpHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TaskyDimensions.Space8),
    ) {
        Text(
            text = "Sign up",
            color = TaskyColors.TextPrimary,
            style = TaskyTypography.Title,
        )
        Text(
            text = "Create your account to continue.",
            color = TaskyColors.TextSecondary,
            style = TaskyTypography.Body,
        )
    }
}

@Composable
private fun SignUpAuthenticationContent(
    state: SignUpUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRepeatPasswordChange: (String) -> Unit,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    onRepeatPasswordVisibilityChange: (Boolean) -> Unit,
    onSignUpClick: () -> Unit,
    onGoogleSignUpClick: () -> Unit,
    passwordFocusRequester: FocusRequester,
    repeatPasswordFocusRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(TaskyDimensions.Space24),
    ) {
        SignUpForm(
            state = state,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onRepeatPasswordChange = onRepeatPasswordChange,
            onPasswordVisibilityChange = onPasswordVisibilityChange,
            onRepeatPasswordVisibilityChange = onRepeatPasswordVisibilityChange,
            onSignUpClick = onSignUpClick,
            passwordFocusRequester = passwordFocusRequester,
            repeatPasswordFocusRequester = repeatPasswordFocusRequester,
        )
        SocialAuthentication(onGoogleClick = onGoogleSignUpClick)
    }
}

@Composable
private fun SignUpForm(
    state: SignUpUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRepeatPasswordChange: (String) -> Unit,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    onRepeatPasswordVisibilityChange: (Boolean) -> Unit,
    onSignUpClick: () -> Unit,
    passwordFocusRequester: FocusRequester,
    repeatPasswordFocusRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(TaskyDimensions.Space16),
    ) {
        AuthTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = "Email",
            placeholder = "Email address",
            enabled = state.fieldsEnabled,
            filledValueColor = TaskyColors.TextPlaceholder,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { passwordFocusRequester.requestFocus() },
            ),
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(TaskyDimensions.Space8),
        ) {
            AuthPasswordField(
                value = state.password,
                onValueChange = onPasswordChange,
                passwordVisible = state.passwordVisible,
                onPasswordVisibilityChange = onPasswordVisibilityChange,
                enabled = state.fieldsEnabled,
                keyboardActions = KeyboardActions(
                    onNext = { repeatPasswordFocusRequester.requestFocus() },
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next,
                ),
                filledValueColor = TaskyColors.TextPlaceholder,
                modifier = Modifier.focusRequester(passwordFocusRequester),
            )
            state.passwordSuccessMessage?.let { message ->
                SignUpSuccessMessage(text = message)
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(TaskyDimensions.Space4),
        ) {
            AuthPasswordField(
                value = state.repeatPassword,
                onValueChange = onRepeatPasswordChange,
                passwordVisible = state.repeatPasswordVisible,
                onPasswordVisibilityChange = onRepeatPasswordVisibilityChange,
                enabled = state.fieldsEnabled,
                isError = state.repeatPasswordError != null,
                errorMessage = state.repeatPasswordError,
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (state.isSignUpEnabled) onSignUpClick()
                    },
                ),
                label = "Repeat password",
                placeholder = "Repeat password",
                showPasswordContentDescription = "Show repeat password",
                hidePasswordContentDescription = "Hide repeat password",
                filledValueColor = TaskyColors.TextPlaceholder,
                modifier = Modifier.focusRequester(repeatPasswordFocusRequester),
            )
            state.repeatPasswordSuccessMessage?.let { message ->
                SignUpSuccessMessage(text = message)
            }
        }

        AuthPrimaryButton(
            text = "Sign up",
            enabled = state.isSignUpEnabled,
            onClick = onSignUpClick,
        )
    }
}

@Composable
private fun SignUpSuccessMessage(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = TaskyColors.Success,
        style = TaskyTypography.Supporting,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun SignUpFooter(
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Already have an account?",
            color = TaskyColors.TextSecondary,
            style = TaskyTypography.Body,
        )
        Spacer(Modifier.width(TaskyDimensions.Space4))
        AuthTextAction(
            text = "Log in",
            onClick = onLoginClick,
        )
    }
}

@Preview(name = "Sign up - normal", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun SignUpNormalPreview() {
    SignUpPreview(state = SignUpUiState())
}

@Preview(name = "Sign up - error", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun SignUpErrorPreview() {
    SignUpPreview(
        state = SignUpUiState(
            email = "william@example.com",
            password = "password12",
            repeatPassword = "password",
            repeatPasswordError = "Passwords don’t match",
        ),
    )
}

@Preview(name = "Sign up - valid", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun SignUpValidPreview() {
    SignUpPreview(
        state = SignUpUiState(
            email = "william@example.com",
            password = "password12",
            repeatPassword = "password12",
            passwordSuccessMessage = "✓ Password requirements met",
            repeatPasswordSuccessMessage = "✓ Passwords match",
            isSignUpEnabled = true,
        ),
    )
}

@Composable
private fun SignUpPreview(state: SignUpUiState) {
    MaterialTheme {
        SignUpScreen(
            state = state,
            onEmailChange = {},
            onPasswordChange = {},
            onRepeatPasswordChange = {},
            onPasswordVisibilityChange = {},
            onRepeatPasswordVisibilityChange = {},
            onSignUpClick = {},
            onLoginClick = {},
            onGoogleSignUpClick = {},
        )
    }
}
