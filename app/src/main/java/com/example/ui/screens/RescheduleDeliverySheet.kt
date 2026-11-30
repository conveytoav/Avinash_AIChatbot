package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.CheckCircle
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DeliveryDateOption
import com.example.model.DeliveryWindowOption
import com.example.model.RescheduleUiState
import com.example.ui.components.ConfirmationBanner
import com.example.ui.components.StatusDotBadge
import com.example.ui.theme.SupportTextTokens
import com.example.ui.theme.SupportTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RescheduleDeliverySheet(
    rescheduleState: RescheduleUiState,
    dateOptions: List<DeliveryDateOption>,
    windowOptions: List<DeliveryWindowOption>,
    dropOffOptions: List<String>,
    onDismiss: () -> Unit,
    onSelectDate: (DeliveryDateOption) -> Unit,
    onSelectWindow: (DeliveryWindowOption) -> Unit,
    onSelectDropOff: (String) -> Unit,
    onConfirmNewWindow: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
            // Header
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
                        text = stringResource(R.string.reschedule_title),
                        style = SupportTextTokens.headlineMd,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatusDotBadge(text = stringResource(R.string.reschedule_free_change))
                        Text(
                            text = stringResource(R.string.reschedule_order_label_format, rescheduleState.orderNumber),
                            style = SupportTextTokens.monoSm,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_reschedule_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_close_reschedule),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            HorizontalDivider(color = SupportTheme.colors.outlineVariant, thickness = 1.dp)

            // Main Content
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // 1. Date Picker (3-column equal-height grid)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.reschedule_select_date),
                        style = SupportTextTokens.labelMd,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        dateOptions.forEach { dateOption ->
                            val selected = rescheduleState.selectedDate.fullDate == dateOption.fullDate
                            Surface(
                                onClick = { onSelectDate(dateOption) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 72.dp)
                                    .testTag("date_option_${dateOption.dateLabel}"),
                                shape = RoundedCornerShape(16.dp),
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
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = dateOption.dayLabel,
                                        style = SupportTextTokens.labelSm,
                                        color = if (selected) {
                                            SupportTheme.colors.onPrimaryTint
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                    Text(
                                        text = dateOption.dateLabel,
                                        style = SupportTextTokens.headlineSm,
                                        color = if (selected) {
                                            SupportTheme.colors.onPrimaryTint
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Time Window Picker
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.reschedule_delivery_window),
                        style = SupportTextTokens.labelMd,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        windowOptions.forEach { windowOption ->
                            val selected = rescheduleState.selectedWindow.id == windowOption.id
                            Surface(
                                onClick = { onSelectWindow(windowOption) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 60.dp)
                                    .testTag("window_option_${windowOption.id}"),
                                shape = RoundedCornerShape(16.dp),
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
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = windowOption.title,
                                            style = SupportTextTokens.labelMd,
                                            color = if (selected) {
                                                SupportTheme.colors.onPrimaryTint
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                        )
                                        Text(
                                            text = windowOption.timeRange,
                                            style = SupportTextTokens.monoSm,
                                            color = if (selected) {
                                                SupportTheme.colors.onPrimaryTint
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }

                                    if (selected) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surface,
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.CheckCircle,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                                Text(
                                                    text = stringResource(R.string.window_selected),
                                                    style = SupportTextTokens.labelSm,
                                                    color = SupportTheme.colors.onPrimaryTint,
                                                )
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = stringResource(R.string.window_available),
                                            style = SupportTextTokens.labelSm,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Drop-off Preference
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.reschedule_dropoff_pref),
                        style = SupportTextTokens.labelMd,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        dropOffOptions.forEach { pref ->
                            val selected = rescheduleState.dropOffPreference == pref
                            Surface(
                                onClick = { onSelectDropOff(pref) },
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
                                    text = pref,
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

                // Confirmation Banner
                AnimatedVisibility(visible = rescheduleState.isConfirmed) {
                    ConfirmationBanner(
                        title = stringResource(R.string.reschedule_confirmed_title_format, rescheduleState.orderNumber),
                        subtitle = "${rescheduleState.selectedDate.fullDate} · ${rescheduleState.selectedWindow.timeRange}",
                    )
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
                    onClick = onConfirmNewWindow,
                    enabled = !rescheduleState.isConfirmed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("confirm_new_window_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.action_confirm_new_window),
                        style = SupportTextTokens.labelMd,
                    )
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("keep_original_window_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SupportTheme.colors.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.action_keep_original),
                        style = SupportTextTokens.labelMd,
                    )
                }
            }
        }
    }
}
