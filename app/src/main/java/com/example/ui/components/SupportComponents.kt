package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeliveryDining
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DeliveryStepState
import com.example.model.LiveVoiceStatus
import com.example.model.LiveVoiceUiState
import com.example.model.OrderTrackingData
import com.example.model.OrderTrackingStatus
import com.example.ui.theme.SupportTextTokens
import com.example.ui.theme.SupportTheme

@Composable
fun StatusDotBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = SupportTheme.colors.resolvedContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(SupportTheme.colors.resolved),
            )
            Text(
                text = text,
                style = SupportTextTokens.monoLabelSm,
                color = SupportTheme.colors.onResolvedContainer,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun OrderStatusBadge(
    status: OrderTrackingStatus,
    modifier: Modifier = Modifier,
) {
    val containerColor = when (status) {
        OrderTrackingStatus.IN_TRANSIT,
        OrderTrackingStatus.OUT_FOR_DELIVERY,
        -> SupportTheme.colors.primaryTint
        OrderTrackingStatus.DELIVERED,
        OrderTrackingStatus.RESCHEDULED,
        -> SupportTheme.colors.resolvedContainer
        OrderTrackingStatus.DELAYED -> MaterialTheme.colorScheme.errorContainer
        OrderTrackingStatus.ORDERED -> SupportTheme.colors.surfaceContainerHigh
    }
    val contentColor = when (status) {
        OrderTrackingStatus.IN_TRANSIT,
        OrderTrackingStatus.OUT_FOR_DELIVERY,
        -> SupportTheme.colors.onPrimaryTint
        OrderTrackingStatus.DELIVERED,
        OrderTrackingStatus.RESCHEDULED,
        -> SupportTheme.colors.onResolvedContainer
        OrderTrackingStatus.DELAYED -> MaterialTheme.colorScheme.onErrorContainer
        OrderTrackingStatus.ORDERED -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val iconTint = when (status) {
        OrderTrackingStatus.IN_TRANSIT,
        OrderTrackingStatus.OUT_FOR_DELIVERY,
        -> MaterialTheme.colorScheme.primary
        OrderTrackingStatus.DELIVERED,
        OrderTrackingStatus.RESCHEDULED,
        -> SupportTheme.colors.resolved
        OrderTrackingStatus.DELAYED -> MaterialTheme.colorScheme.error
        OrderTrackingStatus.ORDERED -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val icon = when (status) {
        OrderTrackingStatus.ORDERED -> Icons.Outlined.Inventory2
        OrderTrackingStatus.IN_TRANSIT -> Icons.Outlined.LocalShipping
        OrderTrackingStatus.OUT_FOR_DELIVERY -> Icons.Outlined.DeliveryDining
        OrderTrackingStatus.DELIVERED -> Icons.Outlined.CheckCircle
        OrderTrackingStatus.DELAYED -> Icons.Outlined.WarningAmber
        OrderTrackingStatus.RESCHEDULED -> Icons.Outlined.EventAvailable
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = status.label,
                tint = iconTint,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = status.label,
                style = SupportTextTokens.monoLabelSm,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun UserMessageBubble(
    text: String,
    attachedImage: Bitmap? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 310.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = 16.dp,
                bottomEnd = 8.dp,
            ),
            color = MaterialTheme.colorScheme.primary,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (attachedImage != null) {
                    val imageBitmap = remember(attachedImage) { attachedImage.asImageBitmap() }
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = stringResource(R.string.cd_attach_file),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop,
                    )
                }
                Text(
                    text = text,
                    style = SupportTextTokens.bodyMd,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Composable
fun VerificationPill(
    text: String,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterStart,
    ) {
        Surface(
            shape = CircleShape,
            color = SupportTheme.colors.resolvedContainer,
            border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = SupportTheme.colors.resolved,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = SupportTheme.colors.resolved,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = text,
                    style = SupportTextTokens.monoSm,
                    color = SupportTheme.colors.onResolvedContainer,
                )
            }
        }
    }
}

@Composable
fun OrderDeliveryCard(
    tracking: OrderTrackingData,
    onRescheduleClick: () -> Unit,
    onDownloadInvoiceClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("order_summary_card"),
        shape = RoundedCornerShape(16.dp),
        color = SupportTheme.colors.surfaceContainer,
        border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Order Header + Live Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Order ${tracking.orderNumber} · ${tracking.serviceTier}",
                    style = SupportTextTokens.monoSm,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                OrderStatusBadge(
                    status = tracking.status,
                    modifier = Modifier.testTag("order_status_badge"),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = tracking.headline,
                    style = SupportTextTokens.headlineSm,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (tracking.rescheduledSummary != null) {
                    Text(
                        text = tracking.rescheduledSummary,
                        style = SupportTextTokens.bodySm,
                        color = SupportTheme.colors.onResolvedContainer,
                    )
                }
            }

            // Current Status & Estimated Delivery Date Summary Strip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val stripIcon = when (tracking.status) {
                            OrderTrackingStatus.DELIVERED -> Icons.Outlined.CheckCircle
                            OrderTrackingStatus.DELAYED -> Icons.Outlined.WarningAmber
                            OrderTrackingStatus.IN_TRANSIT -> Icons.Outlined.LocalShipping
                            else -> Icons.Outlined.Schedule
                        }
                        val stripTint = when (tracking.status) {
                            OrderTrackingStatus.DELIVERED -> SupportTheme.colors.resolved
                            OrderTrackingStatus.DELAYED -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.primary
                        }
                        Icon(
                            imageVector = stripIcon,
                            contentDescription = null,
                            tint = stripTint,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.order_est_delivery_label),
                                style = SupportTextTokens.labelSm,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = tracking.estimatedDeliveryDate,
                                style = SupportTextTokens.monoSm,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("order_estimated_delivery"),
                            )
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = tracking.carrierName,
                            style = SupportTextTokens.labelSm,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = tracking.trackingCode,
                            style = SupportTextTokens.monoLabelSm,
                            color = MaterialTheme.colorScheme.outline,
                        )
                    }
                }
            }

            // Compact 3-Step Visual Progress Bar
            val step3Label = when (tracking.status) {
                OrderTrackingStatus.DELIVERED -> stringResource(R.string.step_delivered)
                OrderTrackingStatus.DELAYED -> stringResource(R.string.step_delayed)
                else -> stringResource(R.string.step_out_for_delivery)
            }
            val isDelivered = tracking.status == OrderTrackingStatus.DELIVERED
            val isDelayed = tracking.status == OrderTrackingStatus.DELAYED

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    DeliveryStepItem(
                        label = stringResource(R.string.step_ordered),
                        state = tracking.stepOrdered,
                        showConnector = true,
                        connectorActive = true,
                        modifier = Modifier.weight(1f),
                    )
                    DeliveryStepItem(
                        label = stringResource(R.string.step_shipped),
                        state = tracking.stepShipped,
                        showConnector = true,
                        connectorActive = isDelivered,
                        isDelayedConnector = isDelayed,
                        modifier = Modifier.weight(1f),
                    )
                    DeliveryStepItem(
                        label = step3Label,
                        state = tracking.stepOutForDelivery,
                        showConnector = false,
                        connectorActive = false,
                        isDelayedStep = isDelayed,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Two 1-tap inline action buttons side-by-side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onRescheduleClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("reschedule_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.action_reschedule),
                        style = SupportTextTokens.labelMd,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OutlinedButton(
                    onClick = onDownloadInvoiceClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("download_invoice_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (tracking.invoiceDownloaded) {
                            SupportTheme.colors.resolved
                        } else {
                            SupportTheme.colors.outlineVariant
                        },
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (tracking.invoiceDownloaded) {
                            SupportTheme.colors.resolvedContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = if (tracking.invoiceDownloaded) {
                            SupportTheme.colors.onResolvedContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    ),
                ) {
                    if (tracking.invoiceDownloaded) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = SupportTheme.colors.resolved,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                    }
                    Text(
                        text = if (tracking.invoiceDownloaded) {
                            stringResource(R.string.action_invoice_saved)
                        } else {
                            stringResource(R.string.action_download_invoice)
                        },
                        style = SupportTextTokens.labelMd,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun PastOrdersList(
    orders: List<OrderTrackingData>,
    onRescheduleOrder: (String) -> Unit,
    onDownloadInvoice: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    headerContent: (@Composable () -> Unit)? = null,
) {
    LazyColumn(
        modifier = modifier.testTag("past_orders_list"),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (headerContent != null) {
            item(key = "past_orders_header") {
                headerContent()
            }
        }

        if (orders.isEmpty()) {
            item(key = "past_orders_empty") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SupportTheme.colors.surfaceContainer,
                    border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Inventory2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(32.dp),
                        )
                        Text(
                            text = stringResource(R.string.orders_empty_title),
                            style = SupportTextTokens.titleSm,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.orders_empty_subtitle),
                            style = SupportTextTokens.bodySm,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(
                items = orders,
                key = { it.orderNumber },
            ) { order ->
                OrderDeliveryCard(
                    tracking = order,
                    onRescheduleClick = { onRescheduleOrder(order.orderNumber) },
                    onDownloadInvoiceClick = { onDownloadInvoice(order.orderNumber) },
                    modifier = Modifier.testTag("past_order_card_${order.orderNumber}"),
                )
            }
        }
    }
}

@Composable
private fun DeliveryStepItem(
    label: String,
    state: DeliveryStepState,
    showConnector: Boolean,
    connectorActive: Boolean,
    isDelayedStep: Boolean = false,
    isDelayedConnector: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            when {
                isDelayedStep -> {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.errorContainer)
                            .border(1.dp, MaterialTheme.colorScheme.error, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
                state == DeliveryStepState.COMPLETED -> {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(SupportTheme.colors.resolved),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
                state == DeliveryStepState.CURRENT -> {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(SupportTheme.colors.primaryTint)
                            .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(SupportTheme.colors.surfaceContainerHigh),
                    )
                }
            }

            if (showConnector) {
                val connectorColor = when {
                    isDelayedConnector -> MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                    connectorActive -> SupportTheme.colors.resolved
                    else -> SupportTheme.colors.outlineVariant
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(connectorColor),
                )
            }
        }

        Text(
            text = label,
            style = SupportTextTokens.labelSm,
            color = when {
                isDelayedStep -> MaterialTheme.colorScheme.error
                state == DeliveryStepState.CURRENT -> MaterialTheme.colorScheme.onSurfaceVariant
                else -> MaterialTheme.colorScheme.onSurface
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun LiveVoiceActiveCard(
    liveVoiceState: LiveVoiceUiState,
    onStopClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isError = liveVoiceState.status == LiveVoiceStatus.ERROR
    val isConnecting = liveVoiceState.status == LiveVoiceStatus.CONNECTING

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_voice_card"),
        shape = RoundedCornerShape(16.dp),
        color = if (isError) MaterialTheme.colorScheme.errorContainer else SupportTheme.colors.primaryTint,
        border = BorderStroke(
            1.dp,
            if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (isConnecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    Icon(
                        imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.GraphicEq,
                        contentDescription = null,
                        tint = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = when (liveVoiceState.status) {
                            LiveVoiceStatus.CONNECTING -> stringResource(R.string.live_voice_connecting)
                            LiveVoiceStatus.ACTIVE -> stringResource(R.string.live_voice_active_title)
                            LiveVoiceStatus.ERROR -> "Live Voice Error"
                            LiveVoiceStatus.IDLE -> ""
                        },
                        style = SupportTextTokens.labelMd,
                        color = if (isError) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            SupportTheme.colors.onPrimaryTint
                        },
                    )
                    Text(
                        text = if (isError) {
                            liveVoiceState.errorMessage ?: "Could not connect to gemini-3.8-live."
                        } else {
                            stringResource(R.string.live_voice_active_sub)
                        },
                        style = SupportTextTokens.bodySm,
                        color = if (isError) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            SupportTheme.colors.onPrimaryTint
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isError) {
                    Surface(
                        onClick = onRetryClick,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Text(
                            text = stringResource(R.string.live_voice_retry),
                            style = SupportTextTokens.labelSm,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                Surface(
                    onClick = onStopClick,
                    shape = CircleShape,
                    color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("end_live_voice_button"),
                ) {
                    Text(
                        text = stringResource(R.string.live_voice_end),
                        style = SupportTextTokens.labelSm,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun AiAnswerCard(
    headline: String,
    body: String,
    isStreaming: Boolean,
    showRefundCta: Boolean = false,
    showRescheduleCta: Boolean = false,
    onRefundClick: () -> Unit = {},
    onRescheduleClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SupportTheme.colors.surfaceContainer,
        border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = headline,
                style = SupportTextTokens.headlineSm,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (body.isNotBlank()) {
                Text(
                    text = body,
                    style = SupportTextTokens.bodyMd,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (isStreaming) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        strokeWidth = 1.5.dp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.ai_streaming_label),
                        style = SupportTextTokens.labelSm,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            }

            if (!isStreaming && (showRefundCta || showRescheduleCta)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (showRefundCta) {
                        Button(
                            onClick = onRefundClick,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.intent_instant_refund),
                                style = SupportTextTokens.labelMd,
                                maxLines = 1,
                            )
                        }
                    }
                    if (showRescheduleCta) {
                        OutlinedButton(
                            onClick = onRescheduleClick,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        ) {
                            Text(
                                text = stringResource(R.string.action_reschedule),
                                style = SupportTextTokens.labelMd,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResolutionFeedbackRow(
    isResolved: Boolean,
    onResolvedClick: () -> Unit,
    onEscalateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.feedback_question),
            style = SupportTextTokens.bodySm,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterVertically),
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onResolvedClick,
                enabled = !isResolved,
                shape = CircleShape,
                color = SupportTheme.colors.resolvedContainer,
                border = BorderStroke(1.dp, SupportTheme.colors.resolved),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("yes_resolved_chip"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = SupportTheme.colors.resolved,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (isResolved) "Resolved" else stringResource(R.string.feedback_yes_resolved),
                        style = SupportTextTokens.bodySm,
                        color = SupportTheme.colors.onResolvedContainer,
                    )
                }
            }

            Surface(
                onClick = onEscalateClick,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("escalate_summary_chip"),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.feedback_escalate),
                        style = SupportTextTokens.bodySm,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
fun ConfirmationBanner(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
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
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = SupportTheme.colors.resolved,
                modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = SupportTextTokens.labelMd,
                    color = SupportTheme.colors.onResolvedContainer,
                )
                Text(
                    text = subtitle,
                    style = SupportTextTokens.bodySm,
                    color = SupportTheme.colors.onResolvedContainer,
                )
            }
        }
    }
}

@Composable
fun ErrorMessageBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = message,
                style = SupportTextTokens.bodySm,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}

@Composable
fun ChatInputDock(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    onVoiceClick: () -> Unit,
    onAttachClick: () -> Unit,
    isSending: Boolean,
    suggestions: List<String> = emptyList(),
    onSuggestionClick: (String) -> Unit = {},
    attachedBitmap: Bitmap? = null,
    onRemoveAttachment: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            HorizontalDivider(color = SupportTheme.colors.outlineVariant, thickness = 1.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (suggestions.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        suggestions.forEach { label ->
                            Surface(
                                onClick = { onSuggestionClick(label) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(
                                    text = label,
                                    style = SupportTextTokens.bodySm,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                if (attachedBitmap != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box {
                            val bmp = remember(attachedBitmap) { attachedBitmap.asImageBitmap() }
                            Image(
                                bitmap = bmp,
                                contentDescription = stringResource(R.string.cd_attach_file),
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, SupportTheme.colors.outlineVariant, RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop,
                            )
                            Surface(
                                onClick = onRemoveAttachment,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(20.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_remove_attachment),
                                    tint = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.padding(3.dp),
                                )
                            }
                        }
                        Text(
                            text = "Image attached",
                            style = SupportTextTokens.bodySm,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Floating Input Field
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                    shadowElevation = 2.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicTextField(
                            value = value,
                            onValueChange = onValueChange,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("composer_input"),
                            textStyle = SupportTextTokens.bodyMd.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { onSend() }),
                            decorationBox = { innerTextField ->
                                if (value.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.composer_placeholder),
                                        style = SupportTextTokens.bodyMd,
                                        color = MaterialTheme.colorScheme.outline,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                innerTextField()
                            },
                        )

                        IconButton(
                            onClick = onVoiceClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("voice_input_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Mic,
                                contentDescription = stringResource(R.string.cd_voice_input),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        IconButton(
                            onClick = onAttachClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("attach_file_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AttachFile,
                                contentDescription = stringResource(R.string.cd_attach_file),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable(
                                    enabled = !isSending && (value.isNotBlank() || attachedBitmap != null),
                                    role = Role.Button,
                                    onClick = onSend,
                                )
                                .testTag("send_message_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSending) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.ArrowUpward,
                                    contentDescription = stringResource(R.string.cd_send_message),
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
