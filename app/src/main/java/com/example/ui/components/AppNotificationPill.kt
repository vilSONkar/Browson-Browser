package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BLUR_UI_OPACITY
import com.example.ui.theme.LocalAppTheme
import com.example.ui.theme.browsonFrostBlurLayer
import com.example.ui.theme.browsonFrostBorder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicLong

data class AppNotificationPillData(
    val id: Long,
    val message: String,
    val isError: Boolean = false,
    val durationMs: Long = 2200L,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val sizeScale: Float = 1f
)

object AppNotificationBus {
    private val nextId = AtomicLong(1L)
    private val _current = MutableStateFlow<AppNotificationPillData?>(null)
    val current: StateFlow<AppNotificationPillData?> = _current.asStateFlow()

    fun show(
        message: String,
        isError: Boolean = false,
        durationMs: Long = 2200L,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
        sizeScale: Float = 1f
    ) {
        val clean = message.trim()
        if (clean.isEmpty()) return
        _current.value = AppNotificationPillData(
            id = nextId.getAndIncrement(),
            message = clean,
            isError = isError,
            durationMs = durationMs.coerceAtLeast(800L),
            actionLabel = actionLabel,
            onAction = onAction,
            sizeScale = sizeScale.coerceIn(1f, 1.5f)
        )
    }

    fun dismiss(id: Long? = null) {
        val cur = _current.value ?: return
        if (id == null || cur.id == id) {
            _current.value = null
        }
    }
}

@Composable
fun GlobalStatusNotificationPill(
    pill: AppNotificationPillData?,
    onDismiss: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val appTheme = LocalAppTheme.current
    AnimatedVisibility(
        visible = pill != null,
        enter = appTheme.popupEnterTransition(140),
        exit = appTheme.popupExitTransition(110),
        modifier = modifier
    ) {
        pill?.let { data ->
            val scale = data.sizeScale.coerceIn(1f, 1.5f)
            val pillShape = RoundedCornerShape(999.dp)
            val pillBaseColor = appTheme.surfaceVariant
            Surface(
                color = Color.Transparent,
                shape = pillShape,
                border = if (data.isError) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f))
                } else {
                    browsonFrostBorder(isDark = appTheme.isDark)
                },
                tonalElevation = 0.dp,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .wrapContentWidth()
                    .heightIn(min = (30f * scale).dp)
                    .clip(pillShape)
                    .testTag("app_notification_pill")
            ) {
                Box {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .browsonFrostBlurLayer(
                                baseColor = pillBaseColor,
                                shape = pillShape,
                                enabled = true,
                                radius = 16.dp,
                                alphaFactor = BLUR_UI_OPACITY,
                                isDark = appTheme.isDark
                            )
                    )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((4f * scale).dp),
                    modifier = Modifier.padding(
                        start = (12f * scale).dp,
                        end = if (data.actionLabel != null && data.onAction != null) (4f * scale).dp else (12f * scale).dp,
                        top = (3f * scale).dp,
                        bottom = (3f * scale).dp
                    )
                ) {
                    Text(
                        text = data.message,
                        fontSize = (12f * scale).sp,
                        fontWeight = FontWeight.Medium,
                        color = if (data.isError) MaterialTheme.colorScheme.error else appTheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (data.actionLabel != null && data.onAction != null) {
                        BouncyTextButton(
                            onClick = {
                                onDismiss(data.id)
                                data.onAction.invoke()
                            },
                            contentPadding = PaddingValues(horizontal = (8f * scale).dp, vertical = 0.dp),
                            pressedScale = 0.88f,
                            modifier = Modifier
                                .height((26f * scale).dp)
                                .testTag("app_notification_pill_action_btn")
                        ) {
                            Text(
                                text = data.actionLabel,
                                fontSize = (12f * scale).sp,
                                fontWeight = FontWeight.Bold,
                                color = appTheme.primary
                            )
                        }
                    }
                }
                }
            }
        }
    }
}
