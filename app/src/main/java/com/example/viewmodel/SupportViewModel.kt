package com.example.viewmodel

import android.Manifest
import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.LiveVoiceSupportManager
import com.example.ai.SupportAiRepository
import com.example.model.AppScreen
import com.example.model.ConversationThread
import com.example.model.DeliveryDateOption
import com.example.model.DeliveryStepState
import com.example.model.DeliveryWindowOption
import com.example.model.HistoryFilter
import com.example.model.LiveVoiceStatus
import com.example.model.LiveVoiceUiState
import com.example.model.OrderFilter
import com.example.model.OrderTrackingData
import com.example.model.OrderTrackingStatus
import com.example.model.RefundMethod
import com.example.model.SupportMessage
import com.example.model.SupportUiState
import com.example.model.ThreadStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "SupportViewModel"

class SupportViewModel(
    private val aiRepository: SupportAiRepository = SupportAiRepository(),
    private val liveVoiceManager: LiveVoiceSupportManager = LiveVoiceSupportManager(),
) : ViewModel() {

    val availableDates = listOf(
        DeliveryDateOption("Tomorrow", "Dec 1", "Tue, Dec 1"),
        DeliveryDateOption("Wed", "Dec 2", "Wed, Dec 2"),
        DeliveryDateOption("Thu", "Dec 3", "Thu, Dec 3"),
    )

    val availableWindows = listOf(
        DeliveryWindowOption("morning", "Morning", "8:00 AM – 12:00 PM"),
        DeliveryWindowOption("afternoon", "Afternoon", "12:00 PM – 4:00 PM"),
        DeliveryWindowOption("evening", "Evening", "5:00 PM – 8:00 PM"),
    )

    val dropOffOptions = listOf("Leave at front door", "Require signature")
    val escalationReasons = listOf("Delivery exception", "Change address", "Damaged item", "Other")
    val refundReasons = listOf("Arrived late", "Wrong item", "Changed mind")

    private val _uiState = MutableStateFlow(
        SupportUiState(
            threads = createInitialThreads(),
            accountOrders = createInitialOrders(),
        ),
    )
    val uiState: StateFlow<SupportUiState> = _uiState.asStateFlow()

    @SuppressLint("MissingPermission")
    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    fun startLiveVoiceConversation() {
        val currentStatus = _uiState.value.liveVoiceState.status
        if (currentStatus == LiveVoiceStatus.CONNECTING || currentStatus == LiveVoiceStatus.ACTIVE) {
            stopLiveVoiceConversation()
            return
        }

        _uiState.update {
            it.copy(
                liveVoiceState = LiveVoiceUiState(status = LiveVoiceStatus.CONNECTING),
            )
        }

        viewModelScope.launch {
            try {
                liveVoiceManager.startSession()
                _uiState.update {
                    it.copy(
                        liveVoiceState = LiveVoiceUiState(status = LiveVoiceStatus.ACTIVE),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start Live API voice session", e)
                _uiState.update {
                    it.copy(
                        liveVoiceState = LiveVoiceUiState(
                            status = LiveVoiceStatus.ERROR,
                            errorMessage = e.localizedMessage ?: "Live voice connection failed.",
                        ),
                    )
                }
            }
        }
    }

    fun stopLiveVoiceConversation() {
        _uiState.update {
            it.copy(liveVoiceState = LiveVoiceUiState(status = LiveVoiceStatus.IDLE))
        }
        viewModelScope.launch {
            liveVoiceManager.stopSession()
        }
    }

    override fun onCleared() {
        super.onCleared()
        kotlinx.coroutines.runBlocking {
            liveVoiceManager.stopSession()
        }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun updateComposerText(text: String) {
        _uiState.update { it.copy(composerText = text) }
    }

    fun updateRefundComposerText(text: String) {
        _uiState.update { it.copy(refundComposerText = text) }
    }

    fun attachBitmap(bitmap: Bitmap?) {
        _uiState.update { it.copy(pendingAttachment = bitmap) }
    }

    fun updateHistorySearch(query: String) {
        _uiState.update { it.copy(historySearchQuery = query) }
    }

    fun updateHistoryFilter(filter: HistoryFilter) {
        _uiState.update { it.copy(historyFilter = filter) }
    }

    fun updateOrderFilter(filter: OrderFilter) {
        _uiState.update { it.copy(orderFilter = filter) }
    }

    fun selectThread(threadId: String) {
        _uiState.update {
            it.copy(
                activeThreadId = threadId,
                currentScreen = AppScreen.ASSISTANT,
            )
        }
    }

    fun startNewConversation() {
        val newId = "thread_${UUID.randomUUID().toString().take(6)}"
        val newThread = ConversationThread(
            id = newId,
            title = "New support request",
            subtitle = "Instant Assistant ready · Just now",
            status = ThreadStatus.ACTIVE,
            resolveDurationLabel = null,
            orderId = "#8492",
            orderTier = "Express",
            orderStatusSummary = "Shipped · Arrives tomorrow 6:00 PM",
            verificationSummary = "Account & Payment (0.4s)",
            messages = listOf(
                SupportMessage.VerificationPill(
                    id = "pill_welcome_$newId",
                    text = "Instant Assistant ready · Avg. resolve 15s",
                ),
                SupportMessage.AiAnswerCard(
                    id = "card_welcome_$newId",
                    headline = "How can I help resolve your issue right now?",
                    body = "Tap a quick-start intent above or type your order ID, billing question, or attach a photo.",
                ),
            ),
        )
        _uiState.update { state ->
            state.copy(
                threads = listOf(newThread) + state.threads,
                activeThreadId = newId,
                currentScreen = AppScreen.ASSISTANT,
            )
        }
    }

    fun handleQuickIntent(intentLabel: String) {
        when (intentLabel) {
            "Track Order" -> {
                val has8492 = _uiState.value.threads.any { it.id == "thread_8492" }
                if (has8492) {
                    selectThread("thread_8492")
                } else {
                    sendAssistantMessage("Where is my order #8492?")
                }
            }
            "Instant Refund" -> navigateTo(AppScreen.INSTANT_REFUND)
            "Billing Issue" -> sendAssistantMessage("I have a billing issue with my recent order charge.")
            "Reset Password" -> sendAssistantMessage("I need to reset my password and recover 2FA access.")
        }
    }

    fun sendAssistantMessage(overrideText: String? = null) {
        val state = _uiState.value
        val text = (overrideText ?: state.composerText).trim()
        val attachment = if (overrideText == null) state.pendingAttachment else null
        if (text.isEmpty() && attachment == null) return
        if (state.isSendingMessage) return

        val promptText = text.ifEmpty { "Please inspect this attached image and help me resolve the issue." }
        val activeId = state.activeThreadId
        val activeThread = state.activeThread ?: return

        val userMsgId = "usr_${UUID.randomUUID()}"
        val pillMsgId = "pill_${UUID.randomUUID()}"
        val aiMsgId = "ai_${UUID.randomUUID()}"

        val userBubble = SupportMessage.UserBubble(
            id = userMsgId,
            text = promptText,
            attachedImage = attachment,
        )
        val loadingPill = SupportMessage.VerificationPill(
            id = pillMsgId,
            text = "Analyzing with Instant AI…",
            isLoading = true,
        )
        val streamingCard = SupportMessage.AiAnswerCard(
            id = aiMsgId,
            headline = "Checking your request…",
            body = "",
            isStreaming = true,
        )

        val historyPairs = buildHistoryPairs(activeThread.messages)
        val updatedTitle = if (activeThread.title == "New support request") {
            promptText.take(42)
        } else {
            activeThread.title
        }

        _uiState.update { s ->
            s.copy(
                composerText = if (overrideText == null) "" else s.composerText,
                pendingAttachment = if (overrideText == null) null else s.pendingAttachment,
                isSendingMessage = true,
                threads = s.threads.map { t ->
                    if (t.id == activeId) {
                        t.copy(
                            title = updatedTitle,
                            messages = t.messages + userBubble + loadingPill + streamingCard,
                        )
                    } else {
                        t
                    }
                },
            )
        }

        val startTimeMs = System.currentTimeMillis()

        viewModelScope.launch {
            try {
                var finalFullText = ""
                aiRepository.streamReply(
                    history = historyPairs,
                    userMessage = promptText,
                    attachedBitmap = attachment,
                ).collect { accumulated ->
                    finalFullText = accumulated
                    val (headline, body) = splitHeadlineAndBody(accumulated)
                    updateMessageInThread(activeId, aiMsgId) {
                        SupportMessage.AiAnswerCard(
                            id = aiMsgId,
                            headline = headline,
                            body = body,
                            isStreaming = true,
                            showRefundCta = accumulated.contains("refund", ignoreCase = true),
                            showRescheduleCta = accumulated.contains("reschedule", ignoreCase = true),
                        )
                    }
                }

                val elapsedSec = ((System.currentTimeMillis() - startTimeMs) / 1000.0)
                    .coerceAtLeast(0.2)
                val formattedDuration = String.format("%.1fs", elapsedSec)
                val (headline, body) = splitHeadlineAndBody(finalFullText)

                _uiState.update { s ->
                    s.copy(
                        isSendingMessage = false,
                        threads = s.threads.map { t ->
                            if (t.id == activeId) {
                                val updatedMessages = t.messages.map { msg ->
                                    when (msg.id) {
                                        pillMsgId -> SupportMessage.VerificationPill(
                                            id = pillMsgId,
                                            text = "Resolved by Instant AI in $formattedDuration",
                                            isLoading = false,
                                        )
                                        aiMsgId -> SupportMessage.AiAnswerCard(
                                            id = aiMsgId,
                                            headline = headline,
                                            body = body,
                                            isStreaming = false,
                                            showRefundCta = finalFullText.contains("refund", ignoreCase = true),
                                            showRescheduleCta = finalFullText.contains("reschedule", ignoreCase = true),
                                        )
                                        else -> msg
                                    }
                                } + SupportMessage.ResolutionFeedback(id = "fb_${UUID.randomUUID()}")
                                t.copy(
                                    subtitle = "$headline · Just now",
                                    messages = updatedMessages,
                                )
                            } else {
                                t
                            }
                        },
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI request timed out", e)
                replaceStreamingWithError(
                    threadId = activeId,
                    pillMsgId = pillMsgId,
                    aiMsgId = aiMsgId,
                    errorMessage = "Request timed out after 60 seconds. Please try again or tap Human Agent.",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI generation failed", e)
                replaceStreamingWithError(
                    threadId = activeId,
                    pillMsgId = pillMsgId,
                    aiMsgId = aiMsgId,
                    errorMessage = e.localizedMessage ?: "Unable to reach Instant AI right now. Please try again.",
                )
            }
        }
    }

    fun markFeedbackResolved(feedbackId: String) {
        val activeId = _uiState.value.activeThreadId
        _uiState.update { s ->
            s.copy(
                threads = s.threads.map { t ->
                    if (t.id == activeId) {
                        val updatedMsgs = t.messages.map { msg ->
                            if (msg is SupportMessage.ResolutionFeedback && msg.id == feedbackId) {
                                msg.copy(isResolved = true)
                            } else {
                                msg
                            }
                        }
                        t.copy(
                            status = ThreadStatus.RESOLVED,
                            resolveDurationLabel = t.resolveDurationLabel ?: "12s",
                            messages = updatedMsgs,
                        )
                    } else {
                        t
                    }
                },
            )
        }
    }

    fun downloadInvoice(orderNumber: String) {
        val activeId = _uiState.value.activeThreadId
        _uiState.update { s ->
            s.copy(
                accountOrders = s.accountOrders.map { order ->
                    if (order.orderNumber == orderNumber) {
                        order.copy(invoiceDownloaded = true)
                    } else {
                        order
                    }
                },
                threads = s.threads.map { t ->
                    val updatedMsgs = t.messages.map { msg ->
                        if (msg is SupportMessage.OrderStatusCard && msg.tracking.orderNumber == orderNumber) {
                            msg.copy(tracking = msg.tracking.copy(invoiceDownloaded = true))
                        } else {
                            msg
                        }
                    }
                    if (t.id == activeId) {
                        val hasBanner = t.messages.any {
                            it is SupportMessage.ConfirmationBanner &&
                                it.title.contains("Invoice") &&
                                it.title.contains(orderNumber)
                        }
                        val extraBanner = if (!hasBanner) {
                            listOf(
                                SupportMessage.ConfirmationBanner(
                                    id = "inv_${UUID.randomUUID()}",
                                    title = "Invoice PDF ready for Order $orderNumber",
                                    subtitle = "Receipt #INV-${orderNumber.removePrefix("#")} saved and sent to your email.",
                                ),
                            )
                        } else {
                            emptyList()
                        }
                        t.copy(messages = updatedMsgs + extraBanner)
                    } else {
                        t.copy(messages = updatedMsgs)
                    }
                },
            )
        }
    }

    // --- Reschedule Modal Actions ---
    fun openRescheduleSheet(orderNumber: String? = null) {
        val targetOrder = orderNumber
            ?: _uiState.value.activeThread?.orderId?.takeIf { it.startsWith("#") }
            ?: "#8492"
        _uiState.update { s ->
            s.copy(
                rescheduleState = s.rescheduleState.copy(
                    isOpen = true,
                    orderNumber = targetOrder,
                    isConfirmed = false,
                ),
            )
        }
    }

    fun closeRescheduleSheet() {
        _uiState.update { s ->
            s.copy(rescheduleState = s.rescheduleState.copy(isOpen = false))
        }
    }

    fun selectRescheduleDate(option: DeliveryDateOption) {
        _uiState.update { s ->
            s.copy(rescheduleState = s.rescheduleState.copy(selectedDate = option, isConfirmed = false))
        }
    }

    fun selectRescheduleWindow(option: DeliveryWindowOption) {
        _uiState.update { s ->
            s.copy(rescheduleState = s.rescheduleState.copy(selectedWindow = option, isConfirmed = false))
        }
    }

    fun selectDropOffPreference(pref: String) {
        _uiState.update { s ->
            s.copy(rescheduleState = s.rescheduleState.copy(dropOffPreference = pref, isConfirmed = false))
        }
    }

    fun confirmReschedule() {
        val rState = _uiState.value.rescheduleState
        val summary = "${rState.selectedDate.fullDate} · ${rState.selectedWindow.timeRange}"
        val targetOrder = rState.orderNumber

        _uiState.update { s ->
            s.copy(
                rescheduleState = rState.copy(isConfirmed = true),
                accountOrders = s.accountOrders.map { order ->
                    if (order.orderNumber == targetOrder) {
                        order.copy(
                            headline = "Updated: $summary",
                            status = OrderTrackingStatus.RESCHEDULED,
                            estimatedDeliveryDate = summary,
                            rescheduledSummary = "${rState.dropOffPreference} · $summary",
                        )
                    } else {
                        order
                    }
                },
                threads = s.threads.map { t ->
                    val matchesOrder = t.orderId == targetOrder ||
                        t.messages.any {
                            it is SupportMessage.OrderStatusCard && it.tracking.orderNumber == targetOrder
                        }
                    if (matchesOrder) {
                        val updatedMessages = t.messages.map { msg ->
                            if (msg is SupportMessage.OrderStatusCard && msg.tracking.orderNumber == targetOrder) {
                                msg.copy(
                                    tracking = msg.tracking.copy(
                                        headline = "Updated: $summary",
                                        status = OrderTrackingStatus.RESCHEDULED,
                                        estimatedDeliveryDate = summary,
                                        rescheduledSummary = "${rState.dropOffPreference} · $summary",
                                    ),
                                )
                            } else {
                                msg
                            }
                        }
                        t.copy(
                            subtitle = "$summary · Just now",
                            orderStatusSummary = "Rescheduled · $summary",
                            messages = updatedMessages,
                        )
                    } else {
                        t
                    }
                },
            )
        }
    }

    // --- Human Agent Escalation Sheet Actions ---
    fun openEscalationSheet() {
        _uiState.update { s ->
            s.copy(escalationState = s.escalationState.copy(isOpen = true))
        }
    }

    fun closeEscalationSheet() {
        _uiState.update { s ->
            s.copy(escalationState = s.escalationState.copy(isOpen = false))
        }
    }

    fun selectEscalationReason(reason: String) {
        _uiState.update { s ->
            s.copy(escalationState = s.escalationState.copy(selectedReason = reason))
        }
    }

    fun updateEscalationNote(note: String) {
        _uiState.update { s ->
            s.copy(escalationState = s.escalationState.copy(note = note))
        }
    }

    fun startLiveHumanChat() {
        val eState = _uiState.value.escalationState
        val activeId = _uiState.value.activeThreadId
        val activeOrder = _uiState.value.activeThread?.orderId ?: "#8492"
        val noteSuffix = if (eState.note.isNotBlank()) " Note: \"${eState.note.trim()}\"" else ""

        _uiState.update { s ->
            s.copy(
                escalationState = eState.copy(isConnected = true),
                threads = s.threads.map { t ->
                    if (t.id == activeId) {
                        val banner = SupportMessage.ConfirmationBanner(
                            id = "esc_${UUID.randomUUID()}",
                            title = "Connected to Maya R. · Senior Specialist",
                            subtitle = "Context shared for $activeOrder (${eState.selectedReason}).$noteSuffix",
                        )
                        t.copy(messages = t.messages + banner)
                    } else {
                        t
                    }
                },
            )
        }
    }

    // --- Instant Refund Screen Actions ---
    fun selectRefundMethod(method: RefundMethod) {
        _uiState.update { s ->
            s.copy(refundState = s.refundState.copy(selectedMethod = method))
        }
    }

    fun selectRefundReason(reason: String) {
        _uiState.update { s ->
            s.copy(refundState = s.refundState.copy(selectedReason = reason))
        }
    }

    fun issueRefund() {
        val rState = _uiState.value.refundState
        val amountText = if (rState.selectedMethod == RefundMethod.ORIGINAL_CARD) "$148.00" else "$155.40"
        _uiState.update { s ->
            s.copy(
                refundState = rState.copy(isRefundIssued = true, isExchangeRequested = false),
                threads = s.threads.map { t ->
                    if (t.id == "thread_8492") {
                        t.copy(
                            status = ThreadStatus.RESOLVED,
                            resolveDurationLabel = "14s",
                            subtitle = "$amountText refund issued (#RF-9041) · Just now",
                        )
                    } else {
                        t
                    }
                },
            )
        }
    }

    fun requestExchangeInstead() {
        _uiState.update { s ->
            s.copy(
                refundState = s.refundState.copy(isExchangeRequested = true),
            )
        }
    }

    fun sendRefundFollowUp(overrideText: String? = null, attachedBitmap: Bitmap? = null) {
        val state = _uiState.value
        val text = (overrideText ?: state.refundComposerText).trim()
        if (text.isEmpty() && attachedBitmap == null) return
        if (state.refundState.isAiResponding) return

        val prompt = text.ifEmpty { "Please review this attached item photo for my refund." }
        val userId = "rf_usr_${UUID.randomUUID()}"
        val aiId = "rf_ai_${UUID.randomUUID()}"

        val userBubble = SupportMessage.UserBubble(id = userId, text = prompt, attachedImage = attachedBitmap)
        val loadingCard = SupportMessage.AiAnswerCard(
            id = aiId,
            headline = "Checking refund policy…",
            body = "",
            isStreaming = true,
        )

        _uiState.update { s ->
            s.copy(
                refundComposerText = if (overrideText == null) "" else s.refundComposerText,
                refundState = s.refundState.copy(
                    isAiResponding = true,
                    followUpMessages = s.refundState.followUpMessages + userBubble + loadingCard,
                ),
            )
        }

        viewModelScope.launch {
            try {
                var fullText = ""
                aiRepository.streamReply(
                    history = listOf(
                        "user" to "I need a refund for order #8492",
                        "model" to "$148.00 is auto-approved for instant refund to Visa 4821 or $155.40 Store Credit.",
                    ),
                    userMessage = prompt,
                    attachedBitmap = attachedBitmap,
                ).collect { accumulated ->
                    fullText = accumulated
                    val (headline, body) = splitHeadlineAndBody(accumulated)
                    _uiState.update { s ->
                        s.copy(
                            refundState = s.refundState.copy(
                                followUpMessages = s.refundState.followUpMessages.map { m ->
                                    if (m.id == aiId) {
                                        SupportMessage.AiAnswerCard(
                                            id = aiId,
                                            headline = headline,
                                            body = body,
                                            isStreaming = true,
                                        )
                                    } else {
                                        m
                                    }
                                },
                            ),
                        )
                    }
                }
                val (headline, body) = splitHeadlineAndBody(fullText)
                _uiState.update { s ->
                    s.copy(
                        refundState = s.refundState.copy(
                            isAiResponding = false,
                            followUpMessages = s.refundState.followUpMessages.map { m ->
                                if (m.id == aiId) {
                                    SupportMessage.AiAnswerCard(
                                        id = aiId,
                                        headline = headline,
                                        body = body,
                                        isStreaming = false,
                                    )
                                } else {
                                    m
                                }
                            },
                        ),
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Refund AI follow-up timed out", e)
                updateRefundError(aiId, "Request timed out after 60 seconds. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Refund AI follow-up failed", e)
                updateRefundError(aiId, e.localizedMessage ?: "Unable to connect to Instant AI.")
            }
        }
    }

    private fun updateRefundError(aiId: String, message: String) {
        _uiState.update { s ->
            s.copy(
                refundState = s.refundState.copy(
                    isAiResponding = false,
                    followUpMessages = s.refundState.followUpMessages.map { m ->
                        if (m.id == aiId) SupportMessage.ErrorBanner(id = aiId, message = message) else m
                    },
                ),
            )
        }
    }

    private fun updateMessageInThread(
        threadId: String,
        messageId: String,
        transform: (SupportMessage) -> SupportMessage,
    ) {
        _uiState.update { s ->
            s.copy(
                threads = s.threads.map { t ->
                    if (t.id == threadId) {
                        t.copy(messages = t.messages.map { if (it.id == messageId) transform(it) else it })
                    } else {
                        t
                    }
                },
            )
        }
    }

    private fun replaceStreamingWithError(
        threadId: String,
        pillMsgId: String,
        aiMsgId: String,
        errorMessage: String,
    ) {
        _uiState.update { s ->
            s.copy(
                isSendingMessage = false,
                threads = s.threads.map { t ->
                    if (t.id == threadId) {
                        val updated = t.messages
                            .filterNot { it.id == pillMsgId }
                            .map { msg ->
                                if (msg.id == aiMsgId) {
                                    SupportMessage.ErrorBanner(id = aiMsgId, message = errorMessage)
                                } else {
                                    msg
                                }
                            }
                        t.copy(messages = updated)
                    } else {
                        t
                    }
                },
            )
        }
    }

    private fun buildHistoryPairs(messages: List<SupportMessage>): List<Pair<String, String>> {
        val pairs = mutableListOf<Pair<String, String>>()
        for (msg in messages) {
            when (msg) {
                is SupportMessage.UserBubble -> pairs.add("user" to msg.text)
                is SupportMessage.OrderStatusCard -> pairs.add(
                    "model" to "Order ${msg.tracking.orderNumber}: ${msg.tracking.headline}",
                )
                is SupportMessage.AiAnswerCard -> if (!msg.isStreaming && msg.body.isNotBlank()) {
                    pairs.add("model" to "${msg.headline}\n${msg.body}")
                }
                else -> Unit
            }
        }
        return pairs
    }

    private fun splitHeadlineAndBody(raw: String): Pair<String, String> {
        val cleaned = raw.replace("**", "").trim()
        val lines = cleaned.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return "Instant Assistant" to ""
        val firstLine = lines.first().trimStart('#', '*', '-', ' ').trim()
        val rest = lines.drop(1).joinToString("\n").trim()
        return firstLine to rest
    }

    private fun createInitialThreads(): List<ConversationThread> {
        return listOf(
            ConversationThread(
                id = "thread_8492",
                title = "Where is my order #8492?",
                subtitle = "Arriving tomorrow by 6:00 PM · Just now",
                status = ThreadStatus.ACTIVE,
                resolveDurationLabel = null,
                orderId = "#8492",
                orderTier = "Express",
                orderStatusSummary = "Shipped · Arrives tomorrow 6:00 PM",
                verificationSummary = "Account & Payment (0.4s)",
                messages = listOf(
                    SupportMessage.UserBubble(
                        id = "u_8492",
                        text = "Where is my order #8492?",
                    ),
                    SupportMessage.VerificationPill(
                        id = "p_8492",
                        text = "Verified Order #8492 in 0.4s",
                    ),
                    SupportMessage.OrderStatusCard(
                        id = "c_8492",
                        tracking = OrderTrackingData(
                            orderNumber = "#8492",
                            serviceTier = "Express",
                            headline = "Arriving tomorrow by 6:00 PM via Express",
                            status = OrderTrackingStatus.IN_TRANSIT,
                            estimatedDeliveryDate = "Tue, Dec 1 · by 6:00 PM",
                            carrierName = "Express Courier",
                            trackingCode = "EXP-8492-US",
                            stepOrdered = DeliveryStepState.COMPLETED,
                            stepShipped = DeliveryStepState.COMPLETED,
                            stepOutForDelivery = DeliveryStepState.CURRENT,
                        ),
                    ),
                    SupportMessage.ResolutionFeedback(id = "fb_8492"),
                ),
            ),
            ConversationThread(
                id = "thread_8104",
                title = "Instant refund for #8104",
                subtitle = "$64.00 refunded to Visa •••• 4821 · Nov 24",
                status = ThreadStatus.RESOLVED,
                resolveDurationLabel = "12s",
                orderId = "#8104",
                orderTier = "Standard",
                orderStatusSummary = "Refunded $64.00 · Nov 24",
                verificationSummary = "Account & Payment (0.3s)",
                messages = listOf(
                    SupportMessage.UserBubble(id = "u_8104", text = "I'd like an instant refund for order #8104."),
                    SupportMessage.VerificationPill(id = "p_8104", text = "Verified Order #8104 in 0.3s"),
                    SupportMessage.AiAnswerCard(
                        id = "c_8104",
                        headline = "$64.00 refunded to Visa •••• 4821",
                        body = "Confirmation #RF-8104 sent to your email. Funds settle in 1–3 business days.",
                    ),
                    SupportMessage.ResolutionFeedback(id = "fb_8104", isResolved = true),
                ),
            ),
            ConversationThread(
                id = "thread_7920",
                title = "Invoice download for #7920",
                subtitle = "Delivered · PDF receipt emailed · Nov 18",
                status = ThreadStatus.RESOLVED,
                resolveDurationLabel = "8s",
                orderId = "#7920",
                orderTier = "Express",
                orderStatusSummary = "Delivered · Nov 18",
                verificationSummary = "Account & Billing (0.2s)",
                messages = listOf(
                    SupportMessage.UserBubble(id = "u_7920", text = "Send me the PDF invoice for order #7920."),
                    SupportMessage.VerificationPill(id = "p_7920", text = "Generated PDF invoice in 0.2s"),
                    SupportMessage.OrderStatusCard(
                        id = "c_7920_order",
                        tracking = OrderTrackingData(
                            orderNumber = "#7920",
                            serviceTier = "Express",
                            headline = "Delivered to front door on Nov 18",
                            status = OrderTrackingStatus.DELIVERED,
                            estimatedDeliveryDate = "Nov 18 · Delivered 2:14 PM",
                            carrierName = "Express Courier",
                            trackingCode = "EXP-7920-US",
                            stepOrdered = DeliveryStepState.COMPLETED,
                            stepShipped = DeliveryStepState.COMPLETED,
                            stepOutForDelivery = DeliveryStepState.COMPLETED,
                            invoiceDownloaded = true,
                        ),
                    ),
                    SupportMessage.AiAnswerCard(
                        id = "c_7920",
                        headline = "PDF receipt for #7920 emailed",
                        body = "Invoice #INV-7920 ($92.50) has been delivered to your primary account email.",
                    ),
                    SupportMessage.ResolutionFeedback(id = "fb_7920", isResolved = true),
                ),
            ),
            ConversationThread(
                id = "thread_9105",
                title = "Weather delay on order #9105",
                subtitle = "Delayed · New ETA Thu, Dec 3 · Nov 28",
                status = ThreadStatus.RESOLVED,
                resolveDurationLabel = "15s",
                orderId = "#9105",
                orderTier = "Priority",
                orderStatusSummary = "Delayed · Est. Thu, Dec 3",
                verificationSummary = "Carrier Feed Synced (0.3s)",
                messages = listOf(
                    SupportMessage.UserBubble(id = "u_9105", text = "Why is order #9105 delayed?"),
                    SupportMessage.VerificationPill(id = "p_9105", text = "Checked carrier alert for #9105 in 0.3s"),
                    SupportMessage.OrderStatusCard(
                        id = "c_9105_order",
                        tracking = OrderTrackingData(
                            orderNumber = "#9105",
                            serviceTier = "Priority",
                            headline = "Delayed due to regional weather hold",
                            status = OrderTrackingStatus.DELAYED,
                            estimatedDeliveryDate = "Thu, Dec 3 · Updated ETA",
                            carrierName = "Priority Air",
                            trackingCode = "PRI-9105-US",
                            stepOrdered = DeliveryStepState.COMPLETED,
                            stepShipped = DeliveryStepState.COMPLETED,
                            stepOutForDelivery = DeliveryStepState.CURRENT,
                        ),
                    ),
                    SupportMessage.ResolutionFeedback(id = "fb_9105", isResolved = true),
                ),
            ),
            ConversationThread(
                id = "thread_2fa",
                title = "Password reset & 2FA recovery",
                subtitle = "Verified via SMS · Nov 09",
                status = ThreadStatus.RESOLVED,
                resolveDurationLabel = "19s",
                orderId = "Account",
                orderTier = "Security",
                orderStatusSummary = "2FA & Password Restored · Nov 09",
                verificationSummary = "SMS Identity Check (0.5s)",
                messages = listOf(
                    SupportMessage.UserBubble(id = "u_2fa", text = "Help me reset my password and 2FA."),
                    SupportMessage.VerificationPill(id = "p_2fa", text = "Verified identity via SMS in 0.5s"),
                    SupportMessage.AiAnswerCard(
                        id = "c_2fa",
                        headline = "Password reset link & 2FA backup codes sent",
                        body = "Your new authenticator device is active and old sessions were signed out.",
                    ),
                    SupportMessage.ResolutionFeedback(id = "fb_2fa", isResolved = true),
                ),
            ),
        )
    }

    private fun createInitialOrders(): List<OrderTrackingData> {
        return listOf(
            OrderTrackingData(
                orderNumber = "#8492",
                serviceTier = "Express",
                headline = "Arriving tomorrow by 6:00 PM via Express",
                status = OrderTrackingStatus.IN_TRANSIT,
                estimatedDeliveryDate = "Tue, Dec 1 · by 6:00 PM",
                carrierName = "Express Courier",
                trackingCode = "EXP-8492-US",
                stepOrdered = DeliveryStepState.COMPLETED,
                stepShipped = DeliveryStepState.COMPLETED,
                stepOutForDelivery = DeliveryStepState.CURRENT,
            ),
            OrderTrackingData(
                orderNumber = "#9105",
                serviceTier = "Priority",
                headline = "Delayed due to regional weather hold",
                status = OrderTrackingStatus.DELAYED,
                estimatedDeliveryDate = "Thu, Dec 3 · Updated ETA",
                carrierName = "Priority Air",
                trackingCode = "PRI-9105-US",
                stepOrdered = DeliveryStepState.COMPLETED,
                stepShipped = DeliveryStepState.COMPLETED,
                stepOutForDelivery = DeliveryStepState.CURRENT,
            ),
            OrderTrackingData(
                orderNumber = "#7920",
                serviceTier = "Express",
                headline = "Delivered to front door on Nov 18",
                status = OrderTrackingStatus.DELIVERED,
                estimatedDeliveryDate = "Nov 18 · Delivered 2:14 PM",
                carrierName = "Express Courier",
                trackingCode = "EXP-7920-US",
                stepOrdered = DeliveryStepState.COMPLETED,
                stepShipped = DeliveryStepState.COMPLETED,
                stepOutForDelivery = DeliveryStepState.COMPLETED,
                invoiceDownloaded = true,
            ),
            OrderTrackingData(
                orderNumber = "#8104",
                serviceTier = "Standard",
                headline = "Delivered · $64.00 refunded to Visa •••• 4821",
                status = OrderTrackingStatus.DELIVERED,
                estimatedDeliveryDate = "Nov 24 · Delivered 11:05 AM",
                carrierName = "Standard Ground",
                trackingCode = "GND-8104-US",
                stepOrdered = DeliveryStepState.COMPLETED,
                stepShipped = DeliveryStepState.COMPLETED,
                stepOutForDelivery = DeliveryStepState.COMPLETED,
            ),
            OrderTrackingData(
                orderNumber = "#7645",
                serviceTier = "Standard",
                headline = "Delivered to locker on Nov 04",
                status = OrderTrackingStatus.DELIVERED,
                estimatedDeliveryDate = "Nov 04 · Delivered 4:40 PM",
                carrierName = "Parcel Locker",
                trackingCode = "LKR-7645-US",
                stepOrdered = DeliveryStepState.COMPLETED,
                stepShipped = DeliveryStepState.COMPLETED,
                stepOutForDelivery = DeliveryStepState.COMPLETED,
            ),
        )
    }
}
