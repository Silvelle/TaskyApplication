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
data class SignInUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val emailError: String? = null,
    val fieldsEnabled: Boolean = true,
    val isSignInEnabled: Boolean = true,
)

/**
 * Screen-level entry point. Navigation and state ownership stay with the caller.
 */
@Composable
fun SignInScreen(
    state: SignInUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    onSignInClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TaskyColors.AppBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
    ) {
        SignInContent(
            state = state,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onPasswordVisibilityChange = onPasswordVisibilityChange,
            onSignInClick = onSignInClick,
            onForgotPasswordClick = onForgotPasswordClick,
            onSignUpClick = onSignUpClick,
            onGoogleSignInClick = onGoogleSignInClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = AuthContentMaxWidth)
                .fillMaxWidth()
                .fillMaxHeight(),
        )
    }
}

@Composable
fun SignInContent(
    state: SignInUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    onSignInClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val passwordFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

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
        SignInHeader()
        Spacer(Modifier.height(TaskyDimensions.Space32))
        SignInAuthenticationContent(
            state = state,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onPasswordVisibilityChange = onPasswordVisibilityChange,
            onSignInClick = {
                focusManager.clearFocus()
                onSignInClick()
            },
            onForgotPasswordClick = onForgotPasswordClick,
            onGoogleSignInClick = onGoogleSignInClick,
            passwordFocusRequester = passwordFocusRequester,
        )
        Spacer(Modifier.height(TaskyDimensions.Space24))
        SignInFooter(onSignUpClick = onSignUpClick)
    }
}

@Composable
private fun SignInHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TaskyDimensions.Space8),
    ) {
        Text(
            text = "Log in",
            color = TaskyColors.TextPrimary,
            style = TaskyTypography.Title,
        )
        Text(
            text = "Enter your details to log in.",
            color = TaskyColors.TextSecondary,
            style = TaskyTypography.Body,
        )
    }
}

@Composable
private fun SignInAuthenticationContent(
    state: SignInUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    onSignInClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    passwordFocusRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(TaskyDimensions.Space24),
    ) {
        SignInForm(
            state = state,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onPasswordVisibilityChange = onPasswordVisibilityChange,
            onSignInClick = onSignInClick,
            onForgotPasswordClick = onForgotPasswordClick,
            passwordFocusRequester = passwordFocusRequester,
        )
        SocialAuthentication(onGoogleClick = onGoogleSignInClick)
    }
}

@Composable
private fun SignInForm(
    state: SignInUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    onSignInClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    passwordFocusRequester: FocusRequester,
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
            isError = state.emailError != null,
            errorMessage = state.emailError,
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
                    onDone = {
                        if (state.isSignInEnabled) onSignInClick()
                    },
                ),
                modifier = Modifier.focusRequester(passwordFocusRequester),
            )
            AuthTextAction(
                text = "Forgot password?",
                enabled = state.fieldsEnabled,
                onClick = onForgotPasswordClick,
                modifier = Modifier.align(Alignment.End),
            )
        }

        AuthPrimaryButton(
            text = "Log in",
            enabled = state.isSignInEnabled,
            onClick = onSignInClick,
        )
    }
}

@Composable
private fun SignInFooter(
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Don't have an account yet?",
            color = TaskyColors.TextSecondary,
            style = TaskyTypography.Body,
        )
        Spacer(Modifier.width(TaskyDimensions.Space4))
        AuthTextAction(
            text = "Sign up",
            onClick = onSignUpClick,
        )
    }
}

@Preview(name = "Sign in - normal", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun SignInNormalPreview() {
    SignInPreview(state = SignInUiState())
}

@Preview(name = "Sign in - filled", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun SignInFilledPreview() {
    SignInPreview(
        state = SignInUiState(
            email = "william@example.com",
            password = "password12",
        ),
    )
}

@Preview(name = "Sign in - error", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun SignInErrorPreview() {
    SignInPreview(
        state = SignInUiState(
            emailError = "No account found with this email. Create an account or check the address.",
            isSignInEnabled = false,
        ),
    )
}

@Composable
private fun SignInPreview(state: SignInUiState) {
    MaterialTheme {
        SignInScreen(
            state = state,
            onEmailChange = {},
            onPasswordChange = {},
            onPasswordVisibilityChange = {},
            onSignInClick = {},
            onForgotPasswordClick = {},
            onSignUpClick = {},
            onGoogleSignInClick = {},
        )
    }
}
