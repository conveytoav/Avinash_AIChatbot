package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.OrderFilter
import com.example.model.OrderTrackingData
import com.example.model.OrderTrackingStatus
import com.example.ui.components.PastOrdersList
import com.example.ui.components.StatusDotBadge
import com.example.ui.theme.SupportTextTokens
import com.example.ui.theme.SupportTheme

@Composable
fun OrdersOverviewScreen(
    allOrders: List<OrderTrackingData>,
    filteredOrders: List<OrderTrackingData>,
    selectedFilter: OrderFilter,
    onSelectFilter: (OrderFilter) -> Unit,
    onRescheduleOrder: (String) -> Unit,
    onDownloadInvoice: (String) -> Unit,
    onBackClick: () -> Unit,
    onOpenHumanAgent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackClick)

    val inTransitCount = allOrders.count {
        it.status == OrderTrackingStatus.IN_TRANSIT ||
            it.status == OrderTrackingStatus.OUT_FOR_DELIVERY ||
            it.status == OrderTrackingStatus.RESCHEDULED ||
            it.status == OrderTrackingStatus.ORDERED
    }
    val deliveredCount = allOrders.count { it.status == OrderTrackingStatus.DELIVERED }
    val delayedCount = allOrders.count { it.status == OrderTrackingStatus.DELAYED }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            OrdersOverviewTopHeader(
                totalCount = allOrders.size,
                onBackClick = onBackClick,
                onOpenHumanAgent = onOpenHumanAgent,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            PastOrdersList(
                orders = filteredOrders,
                onRescheduleOrder = onRescheduleOrder,
                onDownloadInvoice = onDownloadInvoice,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                headerContent = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AccountOrdersSummaryStrip(
                            inTransitCount = inTransitCount,
                            deliveredCount = deliveredCount,
                            delayedCount = delayedCount,
                        )
                        OrderFilterRow(
                            selectedFilter = selectedFilter,
                            totalCount = allOrders.size,
                            inTransitCount = inTransitCount,
                            deliveredCount = deliveredCount,
                            delayedCount = delayedCount,
                            onSelectFilter = onSelectFilter,
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun OrdersOverviewTopHeader(
    totalCount: Int,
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
                        .padding(horizontal = 8.dp, vertical = 8.dp),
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
                                .testTag("orders_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back_to_assistant),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.orders_overview_title),
                                style = SupportTextTokens.headlineSm,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            StatusDotBadge(
                                text = stringResource(R.string.orders_count_format, totalCount),
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenHumanAgent,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("orders_human_agent_button"),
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
            HorizontalDivider(color = SupportTheme.colors.outlineVariant, thickness = 1.dp)
        }
    }
}

@Composable
private fun AccountOrdersSummaryStrip(
    inTransitCount: Int,
    deliveredCount: Int,
    delayedCount: Int,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SupportTheme.colors.surfaceContainer,
        border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OrderSummaryMetricCell(
                icon = Icons.Outlined.LocalShipping,
                label = stringResource(R.string.orders_filter_in_transit),
                count = inTransitCount,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            OrderSummaryMetricCell(
                icon = Icons.Outlined.CheckCircle,
                label = stringResource(R.string.orders_filter_delivered),
                count = deliveredCount,
                tint = SupportTheme.colors.resolved,
                modifier = Modifier.weight(1f),
            )
            OrderSummaryMetricCell(
                icon = Icons.Outlined.WarningAmber,
                label = stringResource(R.string.orders_filter_delayed),
                count = delayedCount,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun OrderSummaryMetricCell(
    icon: ImageVector,
    label: String,
    count: Int,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = count.toString(),
                    style = SupportTextTokens.headlineSm,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = label,
                style = SupportTextTokens.labelSm,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun OrderFilterRow(
    selectedFilter: OrderFilter,
    totalCount: Int,
    inTransitCount: Int,
    deliveredCount: Int,
    delayedCount: Int,
    onSelectFilter: (OrderFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OrderFilterChip(
            label = "${stringResource(R.string.orders_filter_all)} ($totalCount)",
            selected = selectedFilter == OrderFilter.ALL,
            onClick = { onSelectFilter(OrderFilter.ALL) },
            modifier = Modifier.testTag("order_filter_all"),
        )
        OrderFilterChip(
            label = "${stringResource(R.string.orders_filter_in_transit)} ($inTransitCount)",
            selected = selectedFilter == OrderFilter.IN_TRANSIT,
            onClick = { onSelectFilter(OrderFilter.IN_TRANSIT) },
            modifier = Modifier.testTag("order_filter_in_transit"),
        )
        OrderFilterChip(
            label = "${stringResource(R.string.orders_filter_delivered)} ($deliveredCount)",
            selected = selectedFilter == OrderFilter.DELIVERED,
            onClick = { onSelectFilter(OrderFilter.DELIVERED) },
            modifier = Modifier.testTag("order_filter_delivered"),
        )
        OrderFilterChip(
            label = "${stringResource(R.string.orders_filter_delayed)} ($delayedCount)",
            selected = selectedFilter == OrderFilter.DELAYED,
            onClick = { onSelectFilter(OrderFilter.DELAYED) },
            modifier = Modifier.testTag("order_filter_delayed"),
        )
    }
}

@Composable
private fun OrderFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) SupportTheme.colors.primaryTint else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else SupportTheme.colors.outlineVariant,
        ),
        modifier = modifier.minimumInteractiveComponentSize(),
    ) {
        Text(
            text = label,
            style = SupportTextTokens.bodySm,
            color = if (selected) SupportTheme.colors.onPrimaryTint else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            maxLines = 1,
        )
    }
}
