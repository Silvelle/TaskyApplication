package com.example.impl

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.key.Key.Companion.I
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.designsystem.TaskyColors
import com.example.designsystem.TaskyDimensions
import com.example.designsystem.TaskyShapes
import com.example.designsystem.TaskyTypography
import org.w3c.dom.Text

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
    filledValueColor: Color = TaskyColors.TextPrimary,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val borderColor = when {
        isError -> TaskyColors.Error
        focused -> TaskyColors.ActionPrimary
        else -> TaskyColors.BorderDefault
    }
    val valueColor = when {
        !enabled -> TaskyColors.DisabledText
        value.isEmpty() -> TaskyColors.TextPlaceholder
        else -> filledValueColor
    }
    val containerColor = if (enabled) TaskyColors.Surface else TaskyColors.DisabledSurface

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(TaskyDimensions.Space4),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = TaskyDimensions.FieldHeight)
                .semantics {
                    if (isError && errorMessage != null) {
                        error(errorMessage)
                    }
                },
            enabled = enabled,
            singleLine = true,
            textStyle = TaskyTypography.Body.copy(color = valueColor),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(TaskyColors.ActionPrimary),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = TaskyDimensions.FieldHeight)
                        .background(containerColor, TaskyShapes.Control)
                        .border(
                            TaskyDimensions.StrokeWidth,
                            borderColor,
                            TaskyShapes.Control,
                        )
                        .padding(
                            start = TaskyDimensions.Space16 + TaskyDimensions.StrokeWidth,
                            end = if (trailingIcon == null) {
                                TaskyDimensions.Space16 + TaskyDimensions.StrokeWidth
                            } else {
                                TaskyDimensions.Space4 + TaskyDimensions.StrokeWidth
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
                                TaskyColors.TextSecondary
                            } else {
                                TaskyColors.DisabledText
                            },
                            style = TaskyTypography.FieldLabel,
                        )
                        Box(
                            modifier = Modifier.heightIn(min = TaskyDimensions.Space20),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = valueColor,
                                    style = TaskyTypography.Body,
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
                color = TaskyColors.Error,
                style = TaskyTypography.Supporting,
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
    label: String = "Password",
    placeholder: String = "Password",
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Password,
        imeAction = ImeAction.Done,
    ),
    showPasswordContentDescription: String = "Show password",
    hidePasswordContentDescription: String = "Hide password",
    filledValueColor: Color = TaskyColors.TextPrimary,
) {
    AuthTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        placeholder = placeholder,
        modifier = modifier,
        enabled = enabled,
        isError = isError,
        errorMessage = errorMessage,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation(mask = '\u2022')
        },
        filledValueColor = filledValueColor,
        trailingIcon = {
            IconButton(
                onClick = { onPasswordVisibilityChange(!passwordVisible) },
                enabled = enabled,
                modifier = Modifier.size(TaskyDimensions.TouchTarget),
            ) {
                Icon(
                    imageVector = if (passwordVisible) {
                        Icons.Outlined.VisibilityOff
                    } else {
                        Icons.Outlined.Visibility
                    },
                    contentDescription = if (passwordVisible) {
                        hidePasswordContentDescription
                    } else {
                        showPasswordContentDescription
                    },
                    tint = if (enabled) TaskyColors.TextSecondary else TaskyColors.DisabledText,
                    modifier = Modifier.size(StandardIconSize),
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
            .heightIn(min = TaskyDimensions.ButtonHeight),
        shape = TaskyShapes.Control,
        colors = ButtonDefaults.buttonColors(
            containerColor = TaskyColors.ActionPrimary,
            contentColor = TaskyColors.ActionOnPrimary,
            disabledContainerColor = TaskyColors.DisabledSurface,
            disabledContentColor = TaskyColors.DisabledText,
        ),
        contentPadding = ButtonDefaults.ContentPadding,
    ) {
        Text(text = text, style = TaskyTypography.Action)
    }
}

@Composable
internal fun SocialAuthentication(
    onGoogleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(TaskyDimensions.Space16),
    ) {
        AuthDivider()
        AuthGoogleButton(onClick = onGoogleClick)
    }
}

@Composable
fun AuthTextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(
            min = TaskyDimensions.TouchTarget
        ),
        colors = ButtonDefaults.textButtonColors(
            contentColor = TaskyColors.TextPrimary,
            disabledContentColor = TaskyColors.DisabledText,
        ),
    ) {
        Text(
            text = text,
            style = TaskyTypography.Action,
        )
    }
}

@Composable
fun AuthDivider(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = DividerRowHeight)
            .padding(horizontal = TaskyDimensions.Space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = DividerThickness,
            color = TaskyColors.Divider,
        )
        Spacer(Modifier.width(TaskyDimensions.Space12))
        Text(
            text = "OR",
            color = TaskyColors.TextSecondary,
            style = TaskyTypography.Supporting,
        )
        Spacer(Modifier.width(TaskyDimensions.Space12))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = DividerThickness,
            color = TaskyColors.Divider,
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
            .heightIn(min = TaskyDimensions.ButtonHeight),
        shape = TaskyShapes.Control,
        border = BorderStroke(
            TaskyDimensions.StrokeWidth,
            TaskyColors.BorderDefault,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = TaskyColors.Surface,
            contentColor = TaskyColors.TextPrimary,
            disabledContainerColor = TaskyColors.DisabledSurface,
            disabledContentColor = TaskyColors.DisabledText,
        ),
    ) {
        GoogleGIcon()
        Spacer(Modifier.width(TaskyDimensions.Space12))
        Text(text = "Continue with Google", style = TaskyTypography.Action)
    }
}

@Composable
private fun GoogleGIcon(
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(R.drawable.icons_google),
        contentDescription = null,
        modifier = modifier.size(StandardIconSize)
    )
}



private val StandardIconSize = 24.dp
private val GoogleIconSize = 20.dp
private val DividerRowHeight = 20.dp
private val DividerThickness = 1.dp
internal val AuthContentMaxWidth = 480.dp
private const val GoogleIconViewport = 20f
