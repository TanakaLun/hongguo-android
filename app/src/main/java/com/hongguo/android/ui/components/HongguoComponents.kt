package com.hongguo.android.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Surface as MiuixSurface
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.SwitchDefaults as MiuixSwitchDefaults
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults as MiuixTextFieldDefaults
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Hongguo's Miuix design-system layer.
 *
 * Every primitive here delegates rendering and interaction to a Miuix component — there is no
 * Material implementation behind these APIs. The layer exists so the app's palette overrides,
 * default sizes, and future Miuix upgrades live in one place instead of dozens of screens.
 */
@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    autoSize: TextAutoSize? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    fontStyle: FontStyle? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Clip,
    style: TextStyle = MiuixTheme.textStyles.main,
) = MiuixText(
    text = text,
    modifier = modifier,
    color = color,
    autoSize = autoSize,
    fontSize = fontSize,
    fontWeight = fontWeight,
    fontStyle = fontStyle,
    textAlign = textAlign,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
    maxLines = maxLines,
    minLines = minLines,
    softWrap = softWrap,
    overflow = overflow,
    style = style,
)

@Composable
fun Icon(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) = MiuixIcon(imageVector, contentDescription, modifier, tint)

@Immutable
data class ButtonColors(
    val containerColor: Color,
    val contentColor: Color,
    val disabledContainerColor: Color,
    val disabledContentColor: Color,
)

object ButtonDefaults {
    @Composable
    fun buttonColors(
        containerColor: Color = MiuixTheme.colorScheme.primary,
        contentColor: Color = MiuixTheme.colorScheme.onPrimary,
        disabledContainerColor: Color = MiuixTheme.colorScheme.disabledPrimaryButton,
        disabledContentColor: Color = MiuixTheme.colorScheme.disabledOnPrimaryButton,
    ) = ButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)
}

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit,
) {
    MiuixButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = MiuixButtonDefaults.buttonColors(
            color = colors.containerColor,
            disabledColor = colors.disabledContainerColor,
            contentColor = colors.contentColor,
            disabledContentColor = colors.disabledContentColor,
        ),
        insideMargin = contentPadding,
        content = content,
    )
}

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 7.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val contentColor = MiuixTheme.colorScheme.primary
    MiuixButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = MiuixButtonDefaults.buttonColors(
            color = Color.Transparent,
            disabledColor = Color.Transparent,
            contentColor = contentColor,
            disabledContentColor = MiuixTheme.colorScheme.disabledOnSurface,
        ),
        insideMargin = contentPadding,
        content = content,
    )
}

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    content: @Composable RowScope.() -> Unit,
) {
    MiuixSurface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        color = Color.Transparent,
        contentColor = MiuixTheme.colorScheme.primary,
        border = BorderStroke(1.dp, MiuixTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) = MiuixIconButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)

@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(0.dp),
    color: Color = MiuixTheme.colorScheme.surface,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    @Suppress("UNUSED_VARIABLE")
    val ignoredTonalElevation = tonalElevation
    if (onClick == null) {
        MiuixSurface(
            modifier = modifier,
            shape = shape,
            color = color,
            contentColor = contentColor,
            border = border,
            shadowElevation = shadowElevation,
            content = content,
        )
    } else {
        MiuixSurface(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = shape,
            color = color,
            contentColor = contentColor,
            border = border,
            shadowElevation = shadowElevation,
            content = content,
        )
    }
}

@Composable
fun Card(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    containerColor: Color = MiuixTheme.colorScheme.surfaceContainer,
    colors: Color = containerColor,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    if (onClick == null) {
        MiuixSurface(modifier = modifier, shape = shape, color = colors, content = content)
    } else {
        MiuixSurface(onClick = onClick, modifier = modifier, shape = shape, color = colors, content = content)
    }
}

object CardDefaults {
    @Composable
    fun cardColors(containerColor: Color = MiuixTheme.colorScheme.surfaceContainer) = containerColor
}

@Immutable
data class SwitchColors(
    val checkedThumbColor: Color,
    val uncheckedThumbColor: Color,
    val checkedTrackColor: Color,
    val uncheckedTrackColor: Color,
    val disabledCheckedThumbColor: Color,
    val disabledUncheckedThumbColor: Color,
    val disabledCheckedTrackColor: Color,
    val disabledUncheckedTrackColor: Color,
)

object SwitchDefaults {
    @Composable
    fun colors(
        checkedThumbColor: Color = MiuixTheme.colorScheme.onPrimary,
        uncheckedThumbColor: Color = MiuixTheme.colorScheme.onSecondary,
        checkedTrackColor: Color = MiuixTheme.colorScheme.primary,
        uncheckedTrackColor: Color = MiuixTheme.colorScheme.secondary,
        disabledCheckedThumbColor: Color = MiuixTheme.colorScheme.disabledOnPrimary,
        disabledUncheckedThumbColor: Color = MiuixTheme.colorScheme.disabledOnSecondary,
        disabledCheckedTrackColor: Color = MiuixTheme.colorScheme.disabledPrimary,
        disabledUncheckedTrackColor: Color = MiuixTheme.colorScheme.disabledSecondary,
        checkedBorderColor: Color = checkedTrackColor,
        uncheckedBorderColor: Color = uncheckedTrackColor,
        disabledCheckedBorderColor: Color = disabledCheckedTrackColor,
        disabledUncheckedBorderColor: Color = disabledUncheckedTrackColor,
    ) = SwitchColors(
        checkedThumbColor,
        uncheckedThumbColor,
        checkedTrackColor,
        uncheckedTrackColor,
        disabledCheckedThumbColor,
        disabledUncheckedThumbColor,
        disabledCheckedTrackColor,
        disabledUncheckedTrackColor,
    )
}

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors(),
) = MiuixSwitch(
    checked = checked,
    onCheckedChange = onCheckedChange,
    modifier = modifier,
    enabled = enabled,
    colors = MiuixSwitchDefaults.switchColors(
        checkedThumbColor = colors.checkedThumbColor,
        uncheckedThumbColor = colors.uncheckedThumbColor,
        checkedTrackColor = colors.checkedTrackColor,
        uncheckedTrackColor = colors.uncheckedTrackColor,
        disabledCheckedThumbColor = colors.disabledCheckedThumbColor,
        disabledUncheckedThumbColor = colors.disabledUncheckedThumbColor,
        disabledCheckedTrackColor = colors.disabledCheckedTrackColor,
        disabledUncheckedTrackColor = colors.disabledUncheckedTrackColor,
    ),
)

@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    progress: (() -> Float)? = null,
    color: Color = MiuixTheme.colorScheme.primary,
    strokeWidth: Dp = 3.dp,
) = MiuixCircularProgressIndicator(
    modifier = modifier,
    progress = progress?.invoke(),
    strokeWidth = strokeWidth,
    colors = top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults.progressIndicatorColors(foregroundColor = color),
)

@Composable
fun LinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: (() -> Float)? = null,
    color: Color = MiuixTheme.colorScheme.primary,
    trackColor: Color = MiuixTheme.colorScheme.secondaryContainer,
) = MiuixLinearProgressIndicator(
    modifier = modifier,
    progress = progress?.invoke(),
    colors = top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults.progressIndicatorColors(
        foregroundColor = color,
        backgroundColor = trackColor,
    ),
)

@Immutable
data class FilterChipColors(
    val selectedContainerColor: Color,
    val selectedLabelColor: Color,
    val containerColor: Color,
    val labelColor: Color,
)

object FilterChipDefaults {
    @Composable
    fun filterChipColors(
        selectedContainerColor: Color = MiuixTheme.colorScheme.secondaryContainer,
        selectedLabelColor: Color = MiuixTheme.colorScheme.onSecondaryContainer,
        containerColor: Color = Color.Transparent,
        labelColor: Color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
    ) = FilterChipColors(selectedContainerColor, selectedLabelColor, containerColor, labelColor)

    @Composable
    fun filterChipBorder(
        enabled: Boolean,
        selected: Boolean,
        borderColor: Color = Color.Transparent,
        selectedBorderColor: Color = MiuixTheme.colorScheme.primary,
    ): BorderStroke? = if (!enabled) null else BorderStroke(1.dp, if (selected) selectedBorderColor else borderColor)
}

@Composable
fun FilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    colors: FilterChipColors = FilterChipDefaults.filterChipColors(),
    border: BorderStroke? = null,
    label: @Composable () -> Unit,
) {
    MiuixSurface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        color = if (selected) colors.selectedContainerColor else colors.containerColor,
        contentColor = if (selected) colors.selectedLabelColor else colors.labelColor,
        border = border,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) { label() }
    }
}

@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
) {
    OverlayDialog(
        show = true,
        title = null,
        onDismissRequest = onDismissRequest,
    ) {
        androidx.compose.foundation.layout.Column(modifier) {
            icon?.let {
                Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.Center) { it() }
            }
            title?.invoke()
            text?.invoke()
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                dismissButton?.invoke()
                confirmButton()
            }
        }
    }
}

@Composable
fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (expanded) {
        OverlayDialog(show = true, onDismissRequest = onDismissRequest) {
            androidx.compose.foundation.layout.Column(content = content)
        }
    }
}

@Composable
fun DropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    MiuixSurface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leadingIcon?.invoke()
            text()
        }
    }
}

@Immutable
data class OutlinedTextFieldColors(
    val containerColor: Color,
    val focusedBorderColor: Color,
    val unfocusedBorderColor: Color,
)

object OutlinedTextFieldDefaults {
    @Composable
    fun colors(
        focusedContainerColor: Color = MiuixTheme.colorScheme.surfaceContainerHigh,
        unfocusedContainerColor: Color = focusedContainerColor,
        disabledContainerColor: Color = unfocusedContainerColor,
        focusedBorderColor: Color = MiuixTheme.colorScheme.primary,
        unfocusedBorderColor: Color = MiuixTheme.colorScheme.outline,
    ) = OutlinedTextFieldColors(
        containerColor = unfocusedContainerColor,
        focusedBorderColor = focusedBorderColor,
        unfocusedBorderColor = unfocusedBorderColor,
    )
}

@Composable
fun OutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    prefix: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = false,
    shape: Shape = RoundedCornerShape(16.dp),
    colors: OutlinedTextFieldColors = OutlinedTextFieldDefaults.colors(),
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    textStyle: TextStyle = MiuixTheme.textStyles.main,
    isError: Boolean = false,
    supportingText: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    @Suppress("UNUSED_VARIABLE")
    val ignoredShape = shape
    Column(modifier = modifier) {
        MiuixTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            colors = MiuixTextFieldDefaults.textFieldColors(
                backgroundColor = colors.containerColor,
                labelColor = if (isError) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                borderColor = colors.focusedBorderColor,
            ),
            label = label ?: placeholder.orEmpty(),
            useLabelAsPlaceholder = label == null,
            enabled = enabled,
            textStyle = textStyle,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            leadingIcon = when {
                prefix != null && leadingIcon != null -> ({
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        prefix()
                        leadingIcon()
                    }
                })
                prefix != null -> prefix
                else -> leadingIcon
            },
            trailingIcon = trailingIcon,
            singleLine = singleLine,
            visualTransformation = visualTransformation,
            cornerRadius = 16.dp,
        )
        supportingText?.invoke()
    }
}

@Composable
fun ModalBottomSheet(
    onDismissRequest: () -> Unit,
    containerColor: Color = MiuixTheme.colorScheme.surfaceContainer,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    scrimColor: Color = MiuixTheme.colorScheme.windowDimming,
    content: @Composable () -> Unit,
) {
    OverlayBottomSheet(
        show = true,
        onDismissRequest = onDismissRequest,
        backgroundColor = containerColor,
        dimColor = scrimColor,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) { content() }
    }
}
