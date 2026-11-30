package com.example.model

import android.graphics.Bitmap

enum class AppScreen {
    ASSISTANT,
    INSTANT_REFUND,
    ORDERS_OVERVIEW,
}

enum class ThreadStatus {
    ACTIVE,
    RESOLVED,
}

enum class HistoryFilter {
    ALL,
    RESOLVED,
    ACTIVE,
}

enum class OrderFilter {
    ALL,
    IN_TRANSIT,
    DELIVERED,
    DELAYED,
}

enum class RefundMethod {
    ORIGINAL_CARD,
    STORE_CREDIT,
}

enum class DeliveryStepState {
    COMPLETED,
    CURRENT,
    UPCOMING,
}

enum class OrderTrackingStatus(val label: String) {
    ORDERED("Order Placed"),
    IN_TRANSIT("In Transit"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    DELAYED("Delayed"),
    RESCHEDULED("Rescheduled"),
}

enum class LiveVoiceStatus {
    IDLE,
    CONNECTING,
    ACTIVE,
    ERROR,
}

data class LiveVoiceUiState(
    val status: LiveVoiceStatus = LiveVoiceStatus.IDLE,
    val errorMessage: String? = null,
)

data class DeliveryDateOption(
    val dayLabel: String,
    val dateLabel: String,
    val fullDate: String,
)

data class DeliveryWindowOption(
    val id: String,
    val title: String,
    val timeRange: String,
)

data class OrderTrackingData(
    val orderNumber: String,
    val serviceTier: String,
    val headline: String,
    val status: OrderTrackingStatus = OrderTrackingStatus.IN_TRANSIT,
    val estimatedDeliveryDate: String = "Tue, Dec 1 · by 6:00 PM",
    val carrierName: String = "Express Courier",
    val trackingCode: String = "EXP-8492-US",
    val stepOrdered: DeliveryStepState = DeliveryStepState.COMPLETED,
    val stepShipped: DeliveryStepState = DeliveryStepState.COMPLETED,
    val stepOutForDelivery: DeliveryStepState = DeliveryStepState.CURRENT,
    val rescheduledSummary: String? = null,
    val invoiceDownloaded: Boolean = false,
)

sealed interface SupportMessage {
    val id: String

    data class UserBubble(
        override val id: String,
        val text: String,
        val attachedImage: Bitmap? = null,
    ) : SupportMessage

    data class VerificationPill(
        override val id: String,
        val text: String,
        val isLoading: Boolean = false,
    ) : SupportMessage

    data class OrderStatusCard(
        override val id: String,
        val tracking: OrderTrackingData,
    ) : SupportMessage

    data class AiAnswerCard(
        override val id: String,
        val headline: String,
        val body: String,
        val isStreaming: Boolean = false,
        val showRefundCta: Boolean = false,
        val showRescheduleCta: Boolean = false,
    ) : SupportMessage

    data class ResolutionFeedback(
        override val id: String,
        val isResolved: Boolean = false,
    ) : SupportMessage

    data class ConfirmationBanner(
        override val id: String,
        val title: String,
        val subtitle: String,
    ) : SupportMessage

    data class ErrorBanner(
        override val id: String,
        val message: String,
    ) : SupportMessage
}

data class ConversationThread(
    val id: String,
    val title: String,
    val subtitle: String,
    val status: ThreadStatus,
    val resolveDurationLabel: String?,
    val orderId: String,
    val orderTier: String,
    val orderStatusSummary: String,
    val verificationSummary: String,
    val messages: List<SupportMessage>,
)

data class RescheduleUiState(
    val isOpen: Boolean = false,
    val orderNumber: String = "#8492",
    val selectedDate: DeliveryDateOption = DeliveryDateOption("Wed", "Dec 2", "Wed, Dec 2"),
    val selectedWindow: DeliveryWindowOption = DeliveryWindowOption("afternoon", "Afternoon", "12:00 PM – 4:00 PM"),
    val dropOffPreference: String = "Leave at front door",
    val isConfirmed: Boolean = false,
)

data class EscalationUiState(
    val isOpen: Boolean = false,
    val selectedReason: String = "Delivery exception",
    val note: String = "",
    val isConnected: Boolean = false,
)

data class RefundUiState(
    val selectedMethod: RefundMethod = RefundMethod.ORIGINAL_CARD,
    val selectedReason: String = "Arrived late",
    val isRefundIssued: Boolean = false,
    val isExchangeRequested: Boolean = false,
    val followUpMessages: List<SupportMessage> = emptyList(),
    val isAiResponding: Boolean = false,
)

data class SupportUiState(
    val currentScreen: AppScreen = AppScreen.ASSISTANT,
    val threads: List<ConversationThread> = emptyList(),
    val activeThreadId: String = "thread_8492",
    val accountOrders: List<OrderTrackingData> = emptyList(),
    val orderFilter: OrderFilter = OrderFilter.ALL,
    val historySearchQuery: String = "",
    val historyFilter: HistoryFilter = HistoryFilter.ALL,
    val composerText: String = "",
    val pendingAttachment: Bitmap? = null,
    val isSendingMessage: Boolean = false,
    val rescheduleState: RescheduleUiState = RescheduleUiState(),
    val escalationState: EscalationUiState = EscalationUiState(),
    val refundState: RefundUiState = RefundUiState(),
    val refundComposerText: String = "",
    val liveVoiceState: LiveVoiceUiState = LiveVoiceUiState(),
) {
    val activeThread: ConversationThread?
        get() = threads.find { it.id == activeThreadId } ?: threads.firstOrNull()

    val filteredAccountOrders: List<OrderTrackingData>
        get() = when (orderFilter) {
            OrderFilter.ALL -> accountOrders
            OrderFilter.IN_TRANSIT -> accountOrders.filter {
                it.status == OrderTrackingStatus.IN_TRANSIT ||
                    it.status == OrderTrackingStatus.OUT_FOR_DELIVERY ||
                    it.status == OrderTrackingStatus.RESCHEDULED ||
                    it.status == OrderTrackingStatus.ORDERED
            }
            OrderFilter.DELIVERED -> accountOrders.filter { it.status == OrderTrackingStatus.DELIVERED }
            OrderFilter.DELAYED -> accountOrders.filter { it.status == OrderTrackingStatus.DELAYED }
        }

    val filteredThreads: List<ConversationThread>
        get() {
            val q = historySearchQuery.trim().lowercase()
            return threads.filter { thread ->
                val matchesFilter = when (historyFilter) {
                    HistoryFilter.ALL -> true
                    HistoryFilter.RESOLVED -> thread.status == ThreadStatus.RESOLVED
                    HistoryFilter.ACTIVE -> thread.status == ThreadStatus.ACTIVE
                }
                val matchesQuery = q.isEmpty() ||
                    thread.title.lowercase().contains(q) ||
                    thread.subtitle.lowercase().contains(q) ||
                    thread.orderId.lowercase().contains(q)
                matchesFilter && matchesQuery
            }
        }
}
