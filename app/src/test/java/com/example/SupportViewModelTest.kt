package com.example

import com.example.model.AppScreen
import com.example.model.HistoryFilter
import com.example.model.OrderFilter
import com.example.model.OrderTrackingStatus
import com.example.model.RefundMethod
import com.example.model.SupportMessage
import com.example.model.ThreadStatus
import com.example.viewmodel.SupportViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SupportViewModelTest {

    @Test
    fun rescheduleDeliveryUpdatesActiveOrderHeadline() {
        val vm = SupportViewModel()
        val initialCard = vm.uiState.value.activeThread?.messages
            ?.filterIsInstance<SupportMessage.OrderStatusCard>()
            ?.first()
        assertEquals(OrderTrackingStatus.IN_TRANSIT, initialCard?.tracking?.status)
        assertEquals("Tue, Dec 1 · by 6:00 PM", initialCard?.tracking?.estimatedDeliveryDate)

        vm.openRescheduleSheet()
        vm.selectRescheduleDate(vm.availableDates[2])
        vm.selectRescheduleWindow(vm.availableWindows[2])
        vm.confirmReschedule()

        val state = vm.uiState.value
        val updatedCard = state.activeThread?.messages
            ?.filterIsInstance<SupportMessage.OrderStatusCard>()
            ?.first()
        assertTrue(state.rescheduleState.isConfirmed)
        assertEquals(OrderTrackingStatus.RESCHEDULED, updatedCard?.tracking?.status)
        assertEquals("Thu, Dec 3 · 5:00 PM – 8:00 PM", updatedCard?.tracking?.estimatedDeliveryDate)
        assertTrue(state.activeThread?.orderStatusSummary?.contains("Thu, Dec 3") == true)
    }

    @Test
    fun seededThreadsIncludeInTransitDeliveredAndDelayedStatuses() {
        val vm = SupportViewModel()
        val statuses = vm.uiState.value.threads
            .flatMap { it.messages }
            .filterIsInstance<SupportMessage.OrderStatusCard>()
            .map { it.tracking.status }
            .toSet()
        assertTrue(statuses.contains(OrderTrackingStatus.IN_TRANSIT))
        assertTrue(statuses.contains(OrderTrackingStatus.DELIVERED))
        assertTrue(statuses.contains(OrderTrackingStatus.DELAYED))
    }

    @Test
    fun accountOrdersContainMultipleStatusesAndFilterCleanly() {
        val vm = SupportViewModel()
        val allOrders = vm.uiState.value.accountOrders
        assertTrue(allOrders.size >= 5)
        assertTrue(allOrders.any { it.status == OrderTrackingStatus.IN_TRANSIT })
        assertTrue(allOrders.any { it.status == OrderTrackingStatus.DELIVERED })
        assertTrue(allOrders.any { it.status == OrderTrackingStatus.DELAYED })

        vm.updateOrderFilter(OrderFilter.DELIVERED)
        val delivered = vm.uiState.value.filteredAccountOrders
        assertEquals(3, delivered.size)
        assertTrue(delivered.all { it.status == OrderTrackingStatus.DELIVERED })

        vm.updateOrderFilter(OrderFilter.DELAYED)
        assertEquals(1, vm.uiState.value.filteredAccountOrders.size)
        assertEquals("#9105", vm.uiState.value.filteredAccountOrders.first().orderNumber)
    }

    @Test
    fun reschedulingSpecificAccountOrderSyncsOrderAndInvoiceState() {
        val vm = SupportViewModel()
        vm.openRescheduleSheet("#9105")
        vm.selectRescheduleDate(vm.availableDates[1])
        vm.selectRescheduleWindow(vm.availableWindows[0])
        vm.confirmReschedule()

        val updated9105 = vm.uiState.value.accountOrders.first { it.orderNumber == "#9105" }
        assertEquals(OrderTrackingStatus.RESCHEDULED, updated9105.status)
        assertEquals("Wed, Dec 2 · 8:00 AM – 12:00 PM", updated9105.estimatedDeliveryDate)

        vm.downloadInvoice("#8104")
        val updated8104 = vm.uiState.value.accountOrders.first { it.orderNumber == "#8104" }
        assertTrue(updated8104.invoiceDownloaded)
    }

    @Test
    fun instantRefundSwitchesMethodAndMarksIssued() {
        val vm = SupportViewModel()
        vm.navigateTo(AppScreen.INSTANT_REFUND)
        vm.selectRefundMethod(RefundMethod.STORE_CREDIT)
        vm.issueRefund()

        val state = vm.uiState.value
        assertEquals(AppScreen.INSTANT_REFUND, state.currentScreen)
        assertEquals(RefundMethod.STORE_CREDIT, state.refundState.selectedMethod)
        assertTrue(state.refundState.isRefundIssued)
        assertEquals(ThreadStatus.RESOLVED, state.threads.first().status)
    }

    @Test
    fun historyFilterAndSearchFilterThreadsAccurately() {
        val vm = SupportViewModel()
        vm.updateHistoryFilter(HistoryFilter.ACTIVE)
        assertEquals(1, vm.uiState.value.filteredThreads.size)

        vm.updateHistoryFilter(HistoryFilter.ALL)
        vm.updateHistorySearch("8104")
        assertEquals(1, vm.uiState.value.filteredThreads.size)
        assertEquals("thread_8104", vm.uiState.value.filteredThreads.first().id)
    }

    @Test
    fun humanAgentEscalationUpdatesBannerAndThreadMessages() {
        val vm = SupportViewModel()
        val initialCount = vm.uiState.value.activeThread?.messages?.size ?: 0
        vm.openEscalationSheet()
        vm.selectEscalationReason("Damaged item")
        vm.updateEscalationNote("Gate code 4419")
        vm.startLiveHumanChat()

        val state = vm.uiState.value
        assertTrue(state.escalationState.isConnected)
        assertEquals(initialCount + 1, state.activeThread?.messages?.size)
    }
}
