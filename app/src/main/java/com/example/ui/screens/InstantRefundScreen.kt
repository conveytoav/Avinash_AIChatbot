package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.RefundMethod
import com.example.model.RefundUiState
import com.example.model.SupportMessage
import com.example.ui.components.AiAnswerCard
import com.example.ui.components.ChatInputDock
import com.example.ui.components.ConfirmationBanner
import com.example.ui.components.ErrorMessageBanner
import com.example.ui.components.StatusDotBadge
import com.example.ui.components.UserMessageBubble
import com.example.ui.components.VerificationPill
import com.example.ui.theme.SupportTextTokens
import com.example.ui.theme.SupportTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InstantRefundScreen(
    refundState: RefundUiState,
    refundReasons: List<String>,
    composerText: String,
    pendingAttachment: Bitmap?,
    onBackClick: () -> Unit,
    onOpenHumanAgent: () -> Unit,
    onSelectMethod: (RefundMethod) -> Unit,
    onSelectReason: (String) -> Unit,
    onIssueRefund: () -> Unit,
    onExchangeInstead: () -> Unit,
    onComposerChange: (String) -> Unit,
    onSendFollowUp: () -> Unit,
    onVoiceClick: () -> Unit,
    onAttachClick: () -> Unit,
    onRemoveAttachment: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackClick)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            RefundTopHeader(
                onBackClick = onBackClick,
                onOpenHumanAgent = onOpenHumanAgent,
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                ChatInputDock(
                    value = composerText,
                    onValueChange = onComposerChange,
                    onSend = onSendFollowUp,
                    onVoiceClick = onVoiceClick,
                    onAttachClick = onAttachClick,
                    isSending = refundState.isAiResponding,
                    attachedBitmap = pendingAttachment,
                    onRemoveAttachment = onRemoveAttachment,
                    modifier = Modifier.widthIn(max = 600.dp),
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "refund_user_prompt") {
                    UserMessageBubble(text = stringResource(R.string.refund_user_prompt))
                }

                item(key = "refund_verified_pill") {
                    VerificationPill(text = stringResource(R.string.refund_verified_pill))
                }

                item(key = "refund_action_card") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SupportTheme.colors.surfaceContainer,
                        border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = stringResource(R.string.refund_card_headline),
                                    style = SupportTextTokens.headlineSm,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = stringResource(R.string.refund_card_subtitle),
                                    style = SupportTextTokens.bodySm,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            // Refund Destination Selector
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                RefundDestinationOptionCard(
                                    title = stringResource(R.string.refund_original_title),
                                    subtitle = stringResource(R.string.refund_original_sub),
                                    amount = stringResource(R.string.refund_original_amount),
                                    selected = refundState.selectedMethod == RefundMethod.ORIGINAL_CARD,
                                    isBonusHighlight = false,
                                    onClick = { onSelectMethod(RefundMethod.ORIGINAL_CARD) },
                                    modifier = Modifier.testTag("refund_option_original"),
                                )
                                RefundDestinationOptionCard(
                                    title = stringResource(R.string.refund_credit_title),
                                    subtitle = stringResource(R.string.refund_credit_sub),
                                    amount = stringResource(R.string.refund_credit_amount),
                                    selected = refundState.selectedMethod == RefundMethod.STORE_CREDIT,
                                    isBonusHighlight = true,
                                    onClick = { onSelectMethod(RefundMethod.STORE_CREDIT) },
                                    modifier = Modifier.testTag("refund_option_credit"),
                                )
                            }

                            // 1-Tap Reason Chips
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = stringResource(R.string.refund_reason_label),
                                    style = SupportTextTokens.labelSm,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    refundReasons.forEach { reason ->
                                        val selected = refundState.selectedReason == reason
                                        Surface(
                                            onClick = { onSelectReason(reason) },
                                            shape = CircleShape,
                                            color = if (selected) {
                                                SupportTheme.colors.primaryTint
                                            } else {
                                                MaterialTheme.colorScheme.surface
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    SupportTheme.colors.outlineVariant
                                                },
                                            ),
                                            modifier = Modifier.minimumInteractiveComponentSize(),
                                        ) {
                                            Text(
                                                text = reason,
                                                style = SupportTextTokens.bodySm,
                                                color = if (selected) {
                                                    SupportTheme.colors.onPrimaryTint
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            // Two 1-tap Inline Action Buttons
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val primaryCta = if (refundState.selectedMethod == RefundMethod.ORIGINAL_CARD) {
                                    stringResource(R.string.refund_cta_original)
                                } else {
                                    stringResource(R.string.refund_cta_credit)
                                }

                                Button(
                                    onClick = onIssueRefund,
                                    enabled = !refundState.isRefundIssued,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("issue_refund_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                ) {
                                    Text(
                                        text = primaryCta,
                                        style = SupportTextTokens.labelMd,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                OutlinedButton(
                                    onClick = onExchangeInstead,
                                    enabled = !refundState.isExchangeRequested && !refundState.isRefundIssued,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("exchange_instead_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                ) {
                                    Text(
                                        text = stringResource(R.string.refund_exchange_instead),
                                        style = SupportTextTokens.labelMd,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "refund_confirmation_banner") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AnimatedVisibility(visible = refundState.isRefundIssued) {
                            ConfirmationBanner(
                                title = stringResource(R.string.refund_issued_title),
                                subtitle = stringResource(R.string.refund_issued_subtitle),
                            )
                        }
                        AnimatedVisibility(visible = refundState.isExchangeRequested) {
                            ConfirmationBanner(
                                title = stringResource(R.string.refund_exchange_title),
                                subtitle = stringResource(R.string.refund_exchange_subtitle),
                            )
                        }
                    }
                }

                items(
                    items = refundState.followUpMessages,
                    key = { it.id },
                ) { message ->
                    when (message) {
                        is SupportMessage.UserBubble -> UserMessageBubble(
                            text = message.text,
                            attachedImage = message.attachedImage,
                        )
                        is SupportMessage.AiAnswerCard -> AiAnswerCard(
                            headline = message.headline,
                            body = message.body,
                            isStreaming = message.isStreaming,
                        )
                        is SupportMessage.ErrorBanner -> ErrorMessageBanner(message = message.message)
                        else -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun RefundTopHeader(
    onBackClick: () -> Unit,
    onOpenHumanAgent: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("refund_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back_to_assistant),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.refund_title),
                                style = SupportTextTokens.headlineSm,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            StatusDotBadge(text = stringResource(R.string.refund_auto_approved))
                        }
                    }

                    Surface(
                        onClick = onOpenHumanAgent,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SupportAgent,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = stringResource(R.string.human_agent_label),
                                style = SupportTextTokens.labelSm,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = SupportTheme.colors.outlineVariant, thickness = 1.dp)
        }
    }
}

@Composable
private fun RefundDestinationOptionCard(
    title: String,
    subtitle: String,
    amount: String,
    selected: Boolean,
    isBonusHighlight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else SupportTheme.colors.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = SupportTextTokens.labelMd,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = SupportTextTokens.bodySm,
                    color = if (isBonusHighlight) {
                        SupportTheme.colors.onResolvedContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
            Text(
                text = amount,
                style = SupportTextTokens.monoSm,
                color = if (isBonusHighlight) {
                    SupportTheme.colors.onResolvedContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        }
    }
}
