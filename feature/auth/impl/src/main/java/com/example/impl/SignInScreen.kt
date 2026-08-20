package com.example.impl

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
            .background(AuthColors.AppBackground)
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
                .widthIn(max = AuthDimens.ContentMaxWidth)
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
                start = AuthDimens.Space24,
                top = AuthDimens.Space32,
                end = AuthDimens.Space24,
                bottom = AuthDimens.Space20,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SignInHeader()
        Spacer(Modifier.height(AuthDimens.Space32))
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
        Spacer(Modifier.height(AuthDimens.Space24))
        SignInFooter(onSignUpClick = onSignUpClick)
    }
}

@Composable
private fun SignInHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AuthDimens.Space8),
    ) {
        Text(
            text = "Log in",
            color = AuthColors.TextPrimary,
            style = AuthTypography.Title,
        )
        Text(
            text = "Enter your details to log in.",
            color = AuthColors.TextSecondary,
            style = AuthTypography.Body,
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
        verticalArrangement = Arrangement.spacedBy(AuthDimens.Space24),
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
        SocialAuthentication(onGoogleSignInClick = onGoogleSignInClick)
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
        verticalArrangement = Arrangement.spacedBy(AuthDimens.Space16),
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
            verticalArrangement = Arrangement.spacedBy(AuthDimens.Space8),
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
            Text(
                text = "Forgot password?",
                color = AuthColors.TextPrimary,
                style = AuthTypography.Action,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable(
                        enabled = state.fieldsEnabled,
                        role = Role.Button,
                        onClick = onForgotPasswordClick,
                    ),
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
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val borderColor = when {
        isError -> AuthColors.Error
        focused -> AuthColors.ActionPrimary
        else -> AuthColors.BorderDefault
    }
    val valueColor = when {
        !enabled -> AuthColors.DisabledText
        value.isEmpty() -> AuthColors.TextPlaceholder
        else -> AuthColors.TextPrimary
    }
    val containerColor = if (enabled) AuthColors.Surface else AuthColors.DisabledSurface
    val fieldShape = RoundedCornerShape(AuthDimens.ControlRadius)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AuthDimens.Space4),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AuthDimens.FieldHeight)
                .semantics {
                    if (isError && errorMessage != null) {
                        error(errorMessage)
                    }
                },
            enabled = enabled,
            singleLine = true,
            textStyle = AuthTypography.Body.copy(color = valueColor),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(AuthColors.ActionPrimary),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = AuthDimens.FieldHeight)
                        .background(containerColor, fieldShape)
                        .border(AuthDimens.StrokeWidth, borderColor, fieldShape)
                        .padding(
                            start = AuthDimens.Space16 + AuthDimens.StrokeWidth,
                            end = if (trailingIcon == null) {
                                AuthDimens.Space16 + AuthDimens.StrokeWidth
                            } else {
                                AuthDimens.Space4 + AuthDimens.StrokeWidth
                            },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = label,
                            color = if (enabled) {
                                AuthColors.TextSecondary
                            } else {
                                AuthColors.DisabledText
                            },
                            style = AuthTypography.FieldLabel,
                        )
                        Box(
                            modifier = Modifier.heightIn(min = AuthDimens.Space20),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = valueColor,
                                    style = AuthTypography.Body,
                                )
                            }
                            innerTextField()
                        }
                    }
                    trailingIcon?.invoke()
                }
            },
        )

        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = AuthColors.Error,
                style = AuthTypography.Supporting,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun AuthPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    passwordVisible: Boolean,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    AuthTextField(
        value = value,
        onValueChange = onValueChange,
        label = "Password",
        placeholder = "Password",
        modifier = modifier,
        enabled = enabled,
        isError = isError,
        errorMessage = errorMessage,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = keyboardActions,
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation(mask = '\u2022')
        },
        trailingIcon = {
            IconButton(
                onClick = { onPasswordVisibilityChange(!passwordVisible) },
                enabled = enabled,
                modifier = Modifier.size(AuthDimens.TouchTarget),
            ) {
                Icon(
                    imageVector = if (passwordVisible) {
                        Icons.Outlined.VisibilityOff
                    } else {
                        Icons.Outlined.Visibility
                    },
                    contentDescription = if (passwordVisible) {
                        "Hide password"
                    } else {
                        "Show password"
                    },
                    tint = if (enabled) AuthColors.TextSecondary else AuthColors.DisabledText,
                    modifier = Modifier.size(AuthDimens.IconSize),
                )
            }
        },
    )
}

@Composable
fun AuthPrimaryButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AuthDimens.ButtonHeight),
        shape = RoundedCornerShape(AuthDimens.ControlRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = AuthColors.ActionPrimary,
            contentColor = AuthColors.ActionOnPrimary,
            disabledContainerColor = AuthColors.DisabledSurface,
            disabledContentColor = AuthColors.DisabledText,
        ),
        contentPadding = ButtonDefaults.ContentPadding,
    ) {
        Text(text = text, style = AuthTypography.Action)
    }
}

@Composable
private fun SocialAuthentication(
    onGoogleSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AuthDimens.Space16),
    ) {
        AuthDivider()
        AuthGoogleButton(onClick = onGoogleSignInClick)
    }
}

@Composable
fun AuthDivider(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AuthDimens.Space20)
            .padding(horizontal = AuthDimens.Space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = AuthDimens.DividerHeight,
            color = AuthColors.Divider,
        )
        Spacer(Modifier.width(AuthDimens.Space12))
        Text(
            text = "OR",
            color = AuthColors.TextSecondary,
            style = AuthTypography.Supporting,
        )
        Spacer(Modifier.width(AuthDimens.Space12))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = AuthDimens.DividerHeight,
            color = AuthColors.Divider,
        )
    }
}

@Composable
fun AuthGoogleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AuthDimens.ButtonHeight),
        shape = RoundedCornerShape(AuthDimens.ControlRadius),
        border = androidx.compose.foundation.BorderStroke(
            AuthDimens.StrokeWidth,
            AuthColors.BorderDefault,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = AuthColors.Surface,
            contentColor = AuthColors.TextPrimary,
            disabledContainerColor = AuthColors.DisabledSurface,
            disabledContentColor = AuthColors.DisabledText,
        ),
    ) {
        GoogleGIcon()
        Spacer(Modifier.width(AuthDimens.Space12))
        Text(text = "Continue with Google", style = AuthTypography.Action)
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
            color = AuthColors.TextSecondary,
            style = AuthTypography.Body,
        )
        Spacer(Modifier.width(AuthDimens.Space4))
        Text(
            text = "Sign up",
            color = AuthColors.TextPrimary,
            style = AuthTypography.Action,
            modifier = Modifier.clickable(
                role = Role.Button,
                onClick = onSignUpClick,
            ),
        )
    }
}

@Composable
private fun GoogleGIcon(modifier: Modifier = Modifier) {
    val paths = rememberGooglePaths()
    Canvas(modifier = modifier.size(AuthDimens.GoogleIconSize)) {
        val scaleX = size.width / GOOGLE_ICON_VIEWPORT
        val scaleY = size.height / GOOGLE_ICON_VIEWPORT
        withTransform({ scale(scaleX, scaleY) }) {
            drawPath(paths.blue, AuthColors.GoogleBlue)
            drawPath(paths.green, AuthColors.GoogleGreen)
            drawPath(paths.yellow, AuthColors.GoogleYellow)
            drawPath(paths.red, AuthColors.GoogleRed)
        }
    }
}

@Composable
private fun rememberGooglePaths(): GooglePaths = remember {
    GooglePaths(
        blue = PathParser().parsePathString(
            "M19.6 10.23C19.6 9.52 19.54 8.83 19.42 8.16H10V12.08H15.38" +
                "C15.2684 12.6925 15.0335 13.276 14.6898 13.7951" +
                "C14.346 14.3143 13.9004 14.7582 13.38 15.1V17.64H16.62" +
                "C18.52 15.89 19.6 13.31 19.6 10.23Z",
        ).toPath(),
        green = PathParser().parsePathString(
            "M10 20C12.7 20 14.97 19.1 16.63 17.64L13.39 15.1" +
                "C12.49 15.7 11.34 16.06 10 16.06C7.39 16.06 5.18 14.3 4.39 11.93" +
                "H1.04V14.55C1.88248 16.1989 3.16624 17.5815 4.74825 18.5438" +
                "C6.33025 19.5061 8.14836 20.0102 10 20Z",
        ).toPath(),
        yellow = PathParser().parsePathString(
            "M4.39 11.93C4.17846 11.3085 4.07036 10.6565 4.07 10" +
                "C4.07 9.33001 4.18 8.68001 4.39 8.07001V5.45001H1.04" +
                "C0.33929 6.86341 -0.0170825 8.42254 0 10" +
                "C0 11.61 0.38 13.14 1.04 14.55L4.39 11.93Z",
        ).toPath(),
        red = PathParser().parsePathString(
            "M10 3.94C11.47 3.94 12.79 4.44 13.82 5.44L16.69 2.57" +
                "C14.8742 0.88366 12.4778 -0.0369552 10 0" +
                "C8.14836 -0.0101826 6.33025 0.493943 4.74825 1.45621" +
                "C3.16624 2.41848 1.88248 3.80109 1.04 5.45L4.39 8.07" +
                "C5.18 5.7 7.39 3.94 10 3.94Z",
        ).toPath(),
    )
}

private data class GooglePaths(
    val blue: Path,
    val green: Path,
    val yellow: Path,
    val red: Path,
)

private object AuthColors {
    val AppBackground = Color(0xFFFBFBFB)
    val Surface = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF242424)
    val TextSecondary = Color(0xFF6F6F6B)
    val TextPlaceholder = Color(0xFF8C8C87)
    val BorderDefault = Color(0xFFD2D2CC)
    val Divider = Color(0xFFDEDED8)
    val ActionPrimary = Color(0xFF1F1F1F)
    val ActionOnPrimary = Color(0xFFFFFFFF)
    val Error = Color(0xFFB3261E)
    val DisabledSurface = Color(0xFFE7E7E2)
    val DisabledText = Color(0xFF8F8F8A)
    val GoogleBlue = Color(0xFF4285F4)
    val GoogleGreen = Color(0xFF34A853)
    val GoogleYellow = Color(0xFFFBBC05)
    val GoogleRed = Color(0xFFEA4335)
}

private object AuthDimens {
    val Space4 = 4.dp
    val Space8 = 8.dp
    val Space12 = 12.dp
    val Space16 = 16.dp
    val Space20 = 20.dp
    val Space24 = 24.dp
    val Space32 = 32.dp
    val ControlRadius = 12.dp
    val TouchTarget = 48.dp
    val ButtonHeight = 52.dp
    val FieldHeight = 56.dp
    val IconSize = 24.dp
    val GoogleIconSize = 20.dp
    val StrokeWidth = 1.dp
    val DividerHeight = 1.dp
    val ContentMaxWidth = 480.dp
}

private object AuthTypography {
    private val Roboto = FontFamily.SansSerif

    val Title = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    )
    val Body = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )
    val Action = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    )
    val FieldLabel = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
    )
    val Supporting = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
    )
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

private const val GOOGLE_ICON_VIEWPORT = 20f
