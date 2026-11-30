package com.example

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.model.AppScreen
import com.example.ui.screens.ConversationHistoryDrawerContent
import com.example.ui.screens.HumanAgentEscalationSheet
import com.example.ui.screens.InstantAssistantScreen
import com.example.ui.screens.InstantRefundScreen
import com.example.ui.screens.OrdersOverviewScreen
import com.example.ui.screens.RescheduleDeliverySheet
import com.example.ui.theme.InstantSupportTheme
import com.example.viewmodel.SupportViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before Compose UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            InstantSupportTheme {
                InstantSupportRoot()
            }
        }
    }
}

@Composable
fun InstantSupportRoot(
    supportViewModel: SupportViewModel = viewModel(),
) {
    val uiState by supportViewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            val bitmap = decodeScaledBitmap(context, uri)
            if (bitmap != null) {
                supportViewModel.attachBitmap(bitmap)
            } else {
                Toast.makeText(context, "Could not load selected image.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        if (isGranted &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            supportViewModel.startLiveVoiceConversation()
        } else {
            Toast.makeText(
                context,
                "Microphone permission is required for live voice conversations.",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    val launchLiveVoice: () -> Unit = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            supportViewModel.startLiveVoiceConversation()
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val voiceInputLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spokenText.isNullOrEmpty()) {
                if (uiState.currentScreen == AppScreen.ASSISTANT) {
                    supportViewModel.updateComposerText(spokenText)
                } else {
                    supportViewModel.updateRefundComposerText(spokenText)
                }
            }
        }
    }

    val launchVoiceRecognizer: () -> Unit = {
        val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Describe your order issue")
        }
        try {
            voiceInputLauncher.launch(speechIntent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "Voice input is unavailable on this device.",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    val launchImagePicker: () -> Unit = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = uiState.currentScreen == AppScreen.ASSISTANT,
        drawerContent = {
            ConversationHistoryDrawerContent(
                uiState = uiState,
                onCloseDrawer = { scope.launch { drawerState.close() } },
                onSearchChange = supportViewModel::updateHistorySearch,
                onFilterSelect = supportViewModel::updateHistoryFilter,
                onThreadSelect = { threadId ->
                    supportViewModel.selectThread(threadId)
                    scope.launch { drawerState.close() }
                },
                onStartNewConversation = {
                    supportViewModel.startNewConversation()
                    scope.launch { drawerState.close() }
                },
                onOpenOrdersOverview = {
                    supportViewModel.navigateTo(AppScreen.ORDERS_OVERVIEW)
                    scope.launch { drawerState.close() }
                },
            )
        },
    ) {
        Crossfade(
            targetState = uiState.currentScreen,
            label = "screen_crossfade",
        ) { screen ->
            when (screen) {
                AppScreen.ASSISTANT -> {
                    InstantAssistantScreen(
                        uiState = uiState,
                        onOpenHistory = { scope.launch { drawerState.open() } },
                        onOpenHumanAgent = supportViewModel::openEscalationSheet,
                        onOpenOrdersOverview = {
                            supportViewModel.navigateTo(AppScreen.ORDERS_OVERVIEW)
                        },
                        onQuickIntentClick = supportViewModel::handleQuickIntent,
                        onRescheduleClick = supportViewModel::openRescheduleSheet,
                        onDownloadInvoiceClick = supportViewModel::downloadInvoice,
                        onMarkResolvedClick = supportViewModel::markFeedbackResolved,
                        onComposerChange = supportViewModel::updateComposerText,
                        onSendClick = { supportViewModel.sendAssistantMessage() },
                        onSuggestionClick = { suggestion ->
                            supportViewModel.sendAssistantMessage(suggestion)
                        },
                        onVoiceClick = launchLiveVoice,
                        onStopLiveVoice = supportViewModel::stopLiveVoiceConversation,
                        onAttachClick = launchImagePicker,
                        onRemoveAttachment = { supportViewModel.attachBitmap(null) },
                        onOpenRefundScreen = { supportViewModel.navigateTo(AppScreen.INSTANT_REFUND) },
                    )
                }

                AppScreen.INSTANT_REFUND -> {
                    InstantRefundScreen(
                        refundState = uiState.refundState,
                        refundReasons = supportViewModel.refundReasons,
                        composerText = uiState.refundComposerText,
                        pendingAttachment = uiState.pendingAttachment,
                        onBackClick = { supportViewModel.navigateTo(AppScreen.ASSISTANT) },
                        onOpenHumanAgent = supportViewModel::openEscalationSheet,
                        onSelectMethod = supportViewModel::selectRefundMethod,
                        onSelectReason = supportViewModel::selectRefundReason,
                        onIssueRefund = supportViewModel::issueRefund,
                        onExchangeInstead = supportViewModel::requestExchangeInstead,
                        onComposerChange = supportViewModel::updateRefundComposerText,
                        onSendFollowUp = {
                            val bitmap = uiState.pendingAttachment
                            supportViewModel.attachBitmap(null)
                            supportViewModel.sendRefundFollowUp(attachedBitmap = bitmap)
                        },
                        onVoiceClick = launchVoiceRecognizer,
                        onAttachClick = launchImagePicker,
                        onRemoveAttachment = { supportViewModel.attachBitmap(null) },
                    )
                }

                AppScreen.ORDERS_OVERVIEW -> {
                    OrdersOverviewScreen(
                        allOrders = uiState.accountOrders,
                        filteredOrders = uiState.filteredAccountOrders,
                        selectedFilter = uiState.orderFilter,
                        onSelectFilter = supportViewModel::updateOrderFilter,
                        onRescheduleOrder = supportViewModel::openRescheduleSheet,
                        onDownloadInvoice = supportViewModel::downloadInvoice,
                        onBackClick = { supportViewModel.navigateTo(AppScreen.ASSISTANT) },
                        onOpenHumanAgent = supportViewModel::openEscalationSheet,
                    )
                }
            }
        }
    }

    if (uiState.rescheduleState.isOpen) {
        RescheduleDeliverySheet(
            rescheduleState = uiState.rescheduleState,
            dateOptions = supportViewModel.availableDates,
            windowOptions = supportViewModel.availableWindows,
            dropOffOptions = supportViewModel.dropOffOptions,
            onDismiss = supportViewModel::closeRescheduleSheet,
            onSelectDate = supportViewModel::selectRescheduleDate,
            onSelectWindow = supportViewModel::selectRescheduleWindow,
            onSelectDropOff = supportViewModel::selectDropOffPreference,
            onConfirmNewWindow = supportViewModel::confirmReschedule,
        )
    }

    if (uiState.escalationState.isOpen) {
        HumanAgentEscalationSheet(
            escalationState = uiState.escalationState,
            activeThread = uiState.activeThread,
            reasons = supportViewModel.escalationReasons,
            onDismiss = supportViewModel::closeEscalationSheet,
            onSelectReason = supportViewModel::selectEscalationReason,
            onNoteChange = supportViewModel::updateEscalationNote,
            onStartLiveChat = supportViewModel::startLiveHumanChat,
        )
    }
}

private fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        }
        val maxDim = 1024
        var sampleSize = 1
        while (options.outWidth / sampleSize > maxDim || options.outHeight / sampleSize > maxDim) {
            sampleSize *= 2
        }
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        }
    } catch (_: Exception) {
        null
    }
}
