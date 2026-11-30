package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ConversationThread
import com.example.model.EscalationUiState
import com.example.ui.components.StatusDotBadge
import com.example.ui.theme.SupportTextTokens
import com.example.ui.theme.SupportTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HumanAgentEscalationSheet(
    escalationState: EscalationUiState,
    activeThread: ConversationThread?,
    reasons: List<String>,
    onDismiss: () -> Unit,
    onSelectReason: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onStartLiveChat: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val orderId = activeThread?.orderId ?: "#8492"
    val orderTier = activeThread?.orderTier ?: "Express"
    val orderStatus = activeThread?.orderStatusSummary ?: "Shipped · Arrives tomorrow 6:00 PM"
    val verification = activeThread?.verificationSummary ?: "Account & Payment (0.4s)"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            // Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.escalation_title),
                        style = SupportTextTokens.headlineMd,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatusDotBadge(text = stringResource(R.string.escalation_wait))
                        Text(
                            text = stringResource(R.string.escalation_online),
                            style = SupportTextTokens.bodySm,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_escalation_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_close_escalation),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            HorizontalDivider(color = SupportTheme.colors.outlineVariant, thickness = 1.dp)

            // Main Sheet Body
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Auto-Generated AI Handoff Summary Card
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.escalation_context_heading),
                            style = SupportTextTokens.labelMd,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = SupportTheme.colors.resolved,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(R.string.escalation_zero_reexplaining),
                                style = SupportTextTokens.monoSm,
                                color = SupportTheme.colors.onResolvedContainer,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SupportTheme.colors.surfaceContainer,
                        border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ContextDetailRow(
                                label = stringResource(R.string.label_order),
                                value = "$orderId · $orderTier",
                                isMono = true,
                            )
                            HorizontalDivider(color = SupportTheme.colors.outlineVariant, thickness = 1.dp)
                            ContextDetailRow(
                                label = stringResource(R.string.label_status),
                                value = orderStatus,
                                isMono = false,
                            )
                            HorizontalDivider(color = SupportTheme.colors.outlineVariant, thickness = 1.dp)
                            ContextDetailRow(
                                label = stringResource(R.string.label_verified),
                                value = verification,
                                isMono = true,
                                valueColor = SupportTheme.colors.onResolvedContainer,
                            )
                        }
                    }
                }

                // 1-Tap Escalation Reason Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.escalation_reason_heading),
                        style = SupportTextTokens.labelMd,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        reasons.forEach { reason ->
                            val selected = escalationState.selectedReason == reason
                            Surface(
                                onClick = { onSelectReason(reason) },
                                shape = CircleShape,
                                color = if (selected) SupportTheme.colors.primaryTint else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else SupportTheme.colors.outlineVariant,
                                ),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(
                                    text = reason,
                                    style = SupportTextTokens.bodySm,
                                    color = if (selected) SupportTheme.colors.onPrimaryTint else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                // Optional Quick Note
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.escalation_note_label),
                        style = SupportTextTokens.labelMd,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                    ) {
                        BasicTextField(
                            value = escalationState.note,
                            onValueChange = onNoteChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .testTag("escalation_note_input"),
                            textStyle = SupportTextTokens.bodyMd.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            singleLine = true,
                            decorationBox = { inner ->
                                if (escalationState.note.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.escalation_note_placeholder),
                                        style = SupportTextTokens.bodyMd,
                                        color = MaterialTheme.colorScheme.outline,
                                    )
                                }
                                inner()
                            },
                        )
                    }
                }

                // Connected Confirmation Banner
                AnimatedVisibility(visible = escalationState.isConnected) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SupportTheme.colors.resolvedContainer,
                        border = BorderStroke(1.dp, SupportTheme.colors.resolved),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SupportAgent,
                                contentDescription = null,
                                tint = SupportTheme.colors.resolved,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(R.string.escalation_connected_title),
                                    style = SupportTextTokens.labelMd,
                                    color = SupportTheme.colors.onResolvedContainer,
                                )
                                Text(
                                    text = stringResource(R.string.escalation_connected_subtitle_format, orderId),
                                    style = SupportTextTokens.bodySm,
                                    color = SupportTheme.colors.onResolvedContainer,
                                )
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Action Footer
            HorizontalDivider(color = SupportTheme.colors.outlineVariant, thickness = 1.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onStartLiveChat,
                    enabled = !escalationState.isConnected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("start_live_chat_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.action_start_live_chat),
                        style = SupportTextTokens.labelMd,
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("back_to_assistant_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.action_back_to_assistant),
                        style = SupportTextTokens.labelMd,
                    )
                }
            }
        }
    }
}

@Composable
private fun ContextDetailRow(
    label: String,
    value: String,
    isMono: Boolean,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = SupportTextTokens.bodySm,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 12.dp),
        )
        Text(
            text = value,
            style = if (isMono) SupportTextTokens.monoSm else SupportTextTokens.bodySm,
            color = valueColor,
            textAlign = TextAlign.End,
        )
    }
}
