package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.SupportAgent
import com.example.model.OrderTrackingStatus
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LiveVoiceStatus
import com.example.model.SupportMessage
import com.example.model.SupportUiState
import com.example.ui.components.AiAnswerCard
import com.example.ui.components.ChatInputDock
import com.example.ui.components.ConfirmationBanner
import com.example.ui.components.ErrorMessageBanner
import com.example.ui.components.LiveVoiceActiveCard
import com.example.ui.components.OrderDeliveryCard
import com.example.ui.components.ResolutionFeedbackRow
import com.example.ui.components.StatusDotBadge
import com.example.ui.components.UserMessageBubble
import com.example.ui.components.VerificationPill
import com.example.ui.theme.SupportTextTokens
import com.example.ui.theme.SupportTheme

@Composable
fun InstantAssistantScreen(
    uiState: SupportUiState,
    onOpenHistory: () -> Unit,
    onOpenHumanAgent: () -> Unit,
    onOpenOrdersOverview: () -> Unit,
    onQuickIntentClick: (String) -> Unit,
    onRescheduleClick: (String) -> Unit,
    onDownloadInvoiceClick: (String) -> Unit,
    onMarkResolvedClick: (String) -> Unit,
    onComposerChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onVoiceClick: () -> Unit,
    onStopLiveVoice: () -> Unit,
    onAttachClick: () -> Unit,
    onRemoveAttachment: () -> Unit,
    onOpenRefundScreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeThread = uiState.activeThread
    val messages = activeThread?.messages.orEmpty()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, uiState.activeThreadId) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            AssistantTopHeader(
                onOpenHistory = onOpenHistory,
                onOpenHumanAgent = onOpenHumanAgent,
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedVisibility(
                    visible = uiState.liveVoiceState.status != LiveVoiceStatus.IDLE,
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    LiveVoiceActiveCard(
                        liveVoiceState = uiState.liveVoiceState,
                        onStopClick = onStopLiveVoice,
                        onRetryClick = onVoiceClick,
                    )
                }

                ChatInputDock(
                    value = uiState.composerText,
                    onValueChange = onComposerChange,
                    onSend = onSendClick,
                    onVoiceClick = onVoiceClick,
                    onAttachClick = onAttachClick,
                    isSending = uiState.isSendingMessage,
                    suggestions = listOf(
                        stringResource(R.string.suggestion_cancel_order),
                        stringResource(R.string.suggestion_contact_courier),
                    ),
                    onSuggestionClick = onSuggestionClick,
                    attachedBitmap = uiState.pendingAttachment,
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
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Quick-Start Intent Chips (2x2 grid)
                item(key = "quick_start_intents") {
                    Column(
                        modifier = Modifier.padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        QuickStartIntentsGrid(
                            onIntentClick = onQuickIntentClick,
                        )
                        AccountOrdersOverviewBanner(
                            totalOrders = uiState.accountOrders.size,
                            inTransitCount = uiState.accountOrders.count {
                                it.status == OrderTrackingStatus.IN_TRANSIT ||
                                    it.status == OrderTrackingStatus.OUT_FOR_DELIVERY ||
                                    it.status == OrderTrackingStatus.RESCHEDULED
                            },
                            delayedCount = uiState.accountOrders.count {
                                it.status == OrderTrackingStatus.DELAYED
                            },
                            deliveredCount = uiState.accountOrders.count {
                                it.status == OrderTrackingStatus.DELIVERED
                            },
                            onClick = onOpenOrdersOverview,
                        )
                    }
                }

                // Active Fast-Resolution Chat Stream
                items(
                    items = messages,
                    key = { it.id },
                ) { message ->
                    when (message) {
                        is SupportMessage.UserBubble -> UserMessageBubble(
                            text = message.text,
                            attachedImage = message.attachedImage,
                        )
                        is SupportMessage.VerificationPill -> VerificationPill(
                            text = message.text,
                            isLoading = message.isLoading,
                        )
                        is SupportMessage.OrderStatusCard -> OrderDeliveryCard(
                            tracking = message.tracking,
                            onRescheduleClick = { onRescheduleClick(message.tracking.orderNumber) },
                            onDownloadInvoiceClick = { onDownloadInvoiceClick(message.tracking.orderNumber) },
                        )
                        is SupportMessage.AiAnswerCard -> AiAnswerCard(
                            headline = message.headline,
                            body = message.body,
                            isStreaming = message.isStreaming,
                            showRefundCta = message.showRefundCta,
                            showRescheduleCta = message.showRescheduleCta,
                            onRefundClick = onOpenRefundScreen,
                            onRescheduleClick = {
                                val targetOrder = activeThread?.orderId
                                    ?.takeIf { it.startsWith("#") }
                                    ?: "#8492"
                                onRescheduleClick(targetOrder)
                            },
                        )
                        is SupportMessage.ResolutionFeedback -> ResolutionFeedbackRow(
                            isResolved = message.isResolved,
                            onResolvedClick = { onMarkResolvedClick(message.id) },
                            onEscalateClick = onOpenHumanAgent,
                        )
                        is SupportMessage.ConfirmationBanner -> ConfirmationBanner(
                            title = message.title,
                            subtitle = message.subtitle,
                        )
                        is SupportMessage.ErrorBanner -> ErrorMessageBanner(
                            message = message.message,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistantTopHeader(
    onOpenHistory: () -> Unit,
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
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.assistant_title),
                                style = SupportTextTokens.headlineSm,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            StatusDotBadge(text = stringResource(R.string.assistant_avg_resolve))
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = onOpenHistory,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("history_drawer_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = stringResource(R.string.cd_conversation_history),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        Surface(
                            onClick = onOpenHumanAgent,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("human_agent_button"),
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
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = SupportTheme.colors.outlineVariant, thickness = 1.dp)
        }
    }
}

@Composable
private fun QuickStartIntentsGrid(
    onIntentClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val trackOrder = stringResource(R.string.intent_track_order)
    val instantRefund = stringResource(R.string.intent_instant_refund)
    val billingIssue = stringResource(R.string.intent_billing_issue)
    val resetPassword = stringResource(R.string.intent_reset_password)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickIntentChip(
                icon = Icons.Outlined.LocalShipping,
                label = trackOrder,
                onClick = { onIntentClick(trackOrder) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("intent_track_order"),
            )
            QuickIntentChip(
                icon = Icons.Outlined.CurrencyExchange,
                label = instantRefund,
                onClick = { onIntentClick(instantRefund) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("intent_instant_refund"),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickIntentChip(
                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                label = billingIssue,
                onClick = { onIntentClick(billingIssue) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("intent_billing_issue"),
            )
            QuickIntentChip(
                icon = Icons.Outlined.LockReset,
                label = resetPassword,
                onClick = { onIntentClick(resetPassword) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("intent_reset_password"),
            )
        }
    }
}

@Composable
private fun QuickIntentChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(16.dp),
        color = SupportTheme.colors.surfaceContainer,
        border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = SupportTextTokens.labelMd,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AccountOrdersOverviewBanner(
    totalOrders: Int,
    inTransitCount: Int,
    delayedCount: Int,
    deliveredCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("open_orders_overview_button"),
        shape = RoundedCornerShape(16.dp),
        color = SupportTheme.colors.surfaceContainer,
        border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SupportTheme.colors.primaryTint),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Inventory2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.orders_overview_banner_title, totalOrders),
                        style = SupportTextTokens.labelMd,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$inTransitCount in transit · $delayedCount delayed · $deliveredCount delivered",
                        style = SupportTextTokens.monoSm,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.orders_overview_banner_action),
                    style = SupportTextTokens.labelSm,
                    color = MaterialTheme.colorScheme.primary,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.cd_open_orders_overview),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
