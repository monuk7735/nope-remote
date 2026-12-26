package com.monuk7735.nope.remote.composables

import android.content.Context
import android.content.SharedPreferences
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.monuk7735.nope.remote.R
import com.monuk7735.nope.remote.androidtv.pairing.AndroidTvPairingManager
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient
import com.monuk7735.nope.remote.androidtv.ssl.AndroidTvSslManager
import com.monuk7735.nope.remote.database.RemoteDatabase
import com.monuk7735.nope.remote.models.database.SavedTvDeviceDBModel
import com.monuk7735.nope.remote.utils.VibrationHelper
import kotlin.math.abs
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class PairingStatus {
    IDLE,
    PAIRING,
    CANCELLED,
    FAILED,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AndroidTvRemoteScreen(
    host: String,
    deviceName: String,
    onBack: () -> Unit,
    onRegisterVolumeHandler: (((KeyEvent) -> Boolean)?) -> Unit = {},
) {
    val context = LocalContext.current
    var client by remember { mutableStateOf<AndroidTvClient?>(null) }
    var pairingManager by remember { mutableStateOf<AndroidTvPairingManager?>(null) }

    LaunchedEffect(host) {
        val (c, p) = withContext(Dispatchers.IO) {
            val ssl = AndroidTvSslManager.getInstance(context)
            Pair(AndroidTvClient(ssl), AndroidTvPairingManager(ssl))
        }
        client = c
        pairingManager = p
    }

    val currentClient = client
    val currentPairingManager = pairingManager

    if (currentClient == null || currentPairingManager == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = deviceName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back",
                            )
                        }
                    },
                )
            },
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(48.dp))
                    Text(
                        text = "Loading remote...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    } else {
        AndroidTvRemoteContent(
            host = host,
            deviceName = deviceName,
            onBack = onBack,
            client = currentClient,
            pairingManager = currentPairingManager,
            onRegisterVolumeHandler = onRegisterVolumeHandler,
        )
    }
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalComposeUiApi::class,
)
@Composable
private fun AndroidTvRemoteContent(
    host: String,
    deviceName: String,
    onBack: () -> Unit,
    client: AndroidTvClient,
    pairingManager: AndroidTvPairingManager,
    onRegisterVolumeHandler: (((KeyEvent) -> Boolean)?) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember(context) { RemoteDatabase.getDatabase(context) }
    val tvDeviceState by db.wifiRemoteDao().getWifiRemoteByHostFlow(host).collectAsState(
        initial = null,
    )
    val baseTvDevice = tvDeviceState ?: remember(host, deviceName) {
        SavedTvDeviceDBModel(name = deviceName, host = host)
    }

    val prefs = remember {
        context.getSharedPreferences(
            context.getString(R.string.shared_pref_app_settings),
            Context.MODE_PRIVATE,
        )
    }

    var dpadMode by remember {
        mutableStateOf(prefs.getInt("pref_android_tv_dpad_mode", 0))
    }

    var isEditingLayout by remember { mutableStateOf(false) }
    var localTvDevice by remember { mutableStateOf<SavedTvDeviceDBModel?>(null) }
    var gridHCount by remember { mutableIntStateOf(baseTvDevice.gridHCount) }
    var gridVCount by remember { mutableIntStateOf(baseTvDevice.gridVCount) }
    var showGridSettings by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showValidationErrorDialog by remember { mutableStateOf(false) }
    var validationErrorMessage by remember { mutableStateOf("") }
    var layoutLimits by remember { mutableStateOf(Rect(Offset.Zero, 0f)) }
    var showTouchpad by remember(dpadMode) { mutableStateOf(dpadMode == 1) }

    val hasChanges = isEditingLayout &&
        (
            localTvDevice != baseTvDevice ||
                gridHCount != baseTvDevice.gridHCount ||
                gridVCount != baseTvDevice.gridVCount
            )

    BackHandler(enabled = isEditingLayout) {
        if (hasChanges) {
            showDiscardDialog = true
        } else {
            isEditingLayout = false
            localTvDevice = null
        }
    }

    DisposableEffect(prefs) {
        val listener =
            SharedPreferences.OnSharedPreferenceChangeListener { sp, key ->
                if (key == "pref_android_tv_dpad_mode") {
                    dpadMode = sp.getInt("pref_android_tv_dpad_mode", 0)
                }
            }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    val vibrator = remember(context) {
        VibrationHelper.getVibrator(context)
    }

    fun vibrate() {
        VibrationHelper.vibrate(context, vibrator, 35)
    }

    fun sendKey(key: Remotemessage.RemoteKeyCode) {
        vibrate()
        client.sendKey(key)
    }

    val connectionState by client.connectionState.collectAsState()

    DisposableEffect(connectionState) {
        onRegisterVolumeHandler { event ->
            val volumeKeysEnabled = prefs.getBoolean("pref_android_tv_volume_keys", true)
            if (!volumeKeysEnabled ||
                connectionState !is AndroidTvClient.ConnectionState.Connected
            ) {
                return@onRegisterVolumeHandler false
            }

            if (event.action == KeyEvent.ACTION_DOWN) {
                when (event.keyCode) {
                    KeyEvent.KEYCODE_VOLUME_UP -> {
                        sendKey(Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_UP)
                    }
                    KeyEvent.KEYCODE_VOLUME_DOWN -> {
                        sendKey(Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_DOWN)
                    }
                }
            }
            true
        }
        onDispose {
            onRegisterVolumeHandler(null)
        }
    }

    var isPaired by remember { mutableStateOf(false) }
    var pairingStatus by remember { mutableStateOf(PairingStatus.IDLE) }
    var pairingErrorMessage by remember { mutableStateOf<String?>(null) }

    var showKeyboardDialog by remember { mutableStateOf(false) }
    var textToSend by remember { mutableStateOf("") }
    var isDirectInput by remember { mutableStateOf(true) }

    // Pairing dialog state
    var showPairingDialog by remember { mutableStateOf(false) }
    var isPairingLoading by remember { mutableStateOf(false) }
    var pairingPin by remember { mutableStateOf("") }
    var pairingError by remember { mutableStateOf<String?>(null) }
    var activePairingSession by remember {
        mutableStateOf<AndroidTvPairingManager.ActivePairingSession?>(null)
    }

    DisposableEffect(host) {
        client.connect(host)
        onDispose {
            client.disconnect()
            activePairingSession?.close()
        }
    }

    fun startPairing() {
        client.disconnect()
        pairingStatus = PairingStatus.PAIRING
        isPairingLoading = true
        pairingError = null
        showPairingDialog = true
        pairingPin = ""
        scope.launch {
            try {
                val session = pairingManager.startPairing(host)
                activePairingSession = session
                isPairingLoading = false
            } catch (e: Exception) {
                isPairingLoading = false
                pairingStatus = PairingStatus.FAILED
                val (_, desc) = AndroidTvClient.formatConnectionError(e, host)
                pairingErrorMessage = desc
                showPairingDialog = false
            }
        }
    }

    fun submitPin(pin: String) {
        val session = activePairingSession ?: return
        isPairingLoading = true
        pairingError = null
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    session.submitPin(pin)
                    true
                } catch (e: Exception) {
                    pairingError = e.message ?: "Incorrect pairing code"
                    false
                }
            }
            isPairingLoading = false
            if (result) {
                session.close()
                activePairingSession = null
                showPairingDialog = false
                pairingStatus = PairingStatus.IDLE
                isPaired = true
                Toast.makeText(context, "Pairing successful", Toast.LENGTH_SHORT).show()
                client.connect(host)
            } else {
                pairingStatus = PairingStatus.FAILED
                pairingErrorMessage = pairingError ?: "Pairing failed"
            }
        }
    }

    LaunchedEffect(connectionState) {
        when (connectionState) {
            is AndroidTvClient.ConnectionState.Connected -> {
                isPaired = true
                pairingStatus = PairingStatus.IDLE
                showPairingDialog = false
            }
            is AndroidTvClient.ConnectionState.NeedsPairing -> {
                isPaired = false
                if (pairingStatus != PairingStatus.CANCELLED &&
                    pairingStatus != PairingStatus.FAILED
                ) {
                    startPairing()
                }
            }
            else -> {}
        }
    }

    if (showGridSettings) {
        AndroidTvGridSettingsDialog(
            hCount = gridHCount,
            vCount = gridVCount,
            onHCountChange = { gridHCount = it },
            onVCountChange = { gridVCount = it },
            onDismissRequest = { showGridSettings = false },
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard Changes?") },
            text = { Text("Are you sure? You'll lose all your unsaved layout changes.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        isEditingLayout = false
                        localTvDevice = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text("Discard")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Keep Editing")
                }
            },
            shape = RoundedCornerShape(28.dp),
        )
    }

    if (showValidationErrorDialog) {
        AlertDialog(
            onDismissRequest = { showValidationErrorDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = { Text("Cannot Save Layout") },
            text = { Text(validationErrorMessage) },
            confirmButton = {
                TextButton(onClick = { showValidationErrorDialog = false }) {
                    Text("OK")
                }
            },
            shape = RoundedCornerShape(28.dp),
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditingLayout) "Edit Layout" else deviceName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (isEditingLayout) {
                                if (hasChanges) {
                                    showDiscardDialog = true
                                } else {
                                    isEditingLayout = false
                                    localTvDevice = null
                                }
                            } else {
                                onBack()
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                actions = {
                    if (isEditingLayout) {
                        IconButton(onClick = { showGridSettings = true }) {
                            Icon(
                                imageVector = Icons.Outlined.GridOn,
                                contentDescription = "Grid Settings",
                            )
                        }
                        IconButton(
                            onClick = {
                                val currentDevice = localTvDevice ?: baseTvDevice
                                val onScreen = currentDevice.getEffectiveOnScreenButtons()

                                val outOfBoundsButtons = onScreen.filter {
                                    it.gridCol == null ||
                                        it.gridCol !in 0 until gridHCount ||
                                        it.gridRow == null ||
                                        it.gridRow !in 0 until gridVCount
                                }

                                val collidingSlots = onScreen.filter {
                                    it.gridCol != null &&
                                        it.gridRow != null &&
                                        it.gridCol in 0 until gridHCount &&
                                        it.gridRow in 0 until gridVCount
                                }.groupBy { it.gridCol to it.gridRow }
                                    .filter { it.value.size > 1 }

                                val reservedCornerButtons = onScreen.filter {
                                    it.gridCol != null &&
                                        it.gridRow != null &&
                                        (
                                            (it.gridCol == 0 && it.gridRow == gridVCount - 1) ||
                                                (
                                                    it.gridCol == gridHCount - 1 &&
                                                        it.gridRow == gridVCount - 1
                                                    )
                                            )
                                }

                                if (outOfBoundsButtons.isNotEmpty() ||
                                    collidingSlots.isNotEmpty() ||
                                    reservedCornerButtons.isNotEmpty()
                                ) {
                                    val message = buildString {
                                        if (outOfBoundsButtons.isNotEmpty()) {
                                            val names = outOfBoundsButtons.take(3)
                                                .joinToString { it.name }
                                            val extra = if (outOfBoundsButtons.size > 3) {
                                                " and ${outOfBoundsButtons.size - 3} more"
                                            } else {
                                                ""
                                            }
                                            val btnCount = outOfBoundsButtons.size
                                            append(
                                                "$btnCount button(s) ($names$extra) " +
                                                    "are outside the current " +
                                                    "${gridHCount}x$gridVCount grid. ",
                                            )
                                        }
                                        if (collidingSlots.isNotEmpty()) {
                                            append(
                                                "Some buttons are overlapping " +
                                                    "in the same grid cell. ",
                                            )
                                        }
                                        if (reservedCornerButtons.isNotEmpty()) {
                                            append(
                                                "Bottom-left and bottom-right corners are reserved for Number and More Buttons. ",
                                            )
                                        }
                                        append(
                                            "Please place all buttons into " +
                                                "valid, empty grid cells or remove " +
                                                "them before saving.",
                                        )
                                    }
                                    validationErrorMessage = message
                                    showValidationErrorDialog = true
                                } else {
                                    val deviceToSave = currentDevice.copy(
                                        onScreenButtons =
                                        currentDevice.getEffectiveOnScreenButtons(),
                                        offScreenButtons =
                                        currentDevice.getEffectiveOffScreenButtons(),
                                        gridHCount = gridHCount,
                                        gridVCount = gridVCount,
                                    )
                                    scope.launch(Dispatchers.IO) {
                                        db.wifiRemoteDao().insertOrUpdate(deviceToSave)
                                    }
                                    isEditingLayout = false
                                    localTvDevice = null
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Save,
                                contentDescription = "Save",
                            )
                        }
                    } else {
                        if (dpadMode == 1) {
                            IconButton(onClick = { showTouchpad = !showTouchpad }) {
                                Icon(
                                    imageVector = if (showTouchpad) {
                                        Icons.Outlined.GridOn
                                    } else {
                                        Icons.Outlined.TouchApp
                                    },
                                    contentDescription = "Switch Layout",
                                )
                            }
                        }
                        if (isPaired) {
                            IconButton(
                                onClick = {
                                    localTvDevice = baseTvDevice.copy(
                                        onScreenButtons =
                                        baseTvDevice.getEffectiveOnScreenButtons(),
                                        offScreenButtons =
                                        baseTvDevice.getEffectiveOffScreenButtons(),
                                    )
                                    gridHCount = baseTvDevice.gridHCount
                                    gridVCount = baseTvDevice.gridVCount
                                    isEditingLayout = true
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit Layout",
                                )
                            }
                            when (connectionState) {
                                is AndroidTvClient.ConnectionState.Connected -> {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFF4CAF50).copy(alpha = 0.15f),
                                        contentColor = Color(0xFF2E7D32),
                                        modifier = Modifier.padding(end = 12.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(
                                                horizontal = 10.dp,
                                                vertical = 6.dp,
                                            ),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF4CAF50)),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Connected",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                }
                                is AndroidTvClient.ConnectionState.Connecting -> {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(
                                            alpha = 0.5f,
                                        ),
                                        modifier = Modifier.padding(end = 12.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(
                                                horizontal = 10.dp,
                                                vertical = 6.dp,
                                            ),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(12.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Connecting...",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        }
                                    }
                                }
                                else -> {
                                    OutlinedButton(
                                        onClick = { client.connect(host) },
                                        contentPadding = PaddingValues(
                                            horizontal = 12.dp,
                                            vertical = 4.dp,
                                        ),
                                        shape = CircleShape,
                                        modifier = Modifier.padding(end = 12.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Reconnect",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
            )
        },
    ) { paddingValues ->
        if (isPaired) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .onGloballyPositioned { coordinates ->
                        layoutLimits = coordinates.boundsInWindow()
                    },
            ) {
                if (isEditingLayout) {
                    localTvDevice?.let { dev ->
                        AndroidTvEditableRemote(
                            tvDevice = dev,
                            onUpdate = { updated -> localTvDevice = updated },
                            layoutLimits = layoutLimits,
                            hCount = gridHCount,
                            vCount = gridVCount,
                        )
                    }
                } else if (showTouchpad && dpadMode == 1) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Top: Power in top center
                        RemoteButtonSingle(
                            name = "Power",
                            icon = Icons.Outlined.PowerSettingsNew,
                            offsetX = 0f,
                            offsetY = 0f,
                            contentColor = MaterialTheme.colorScheme.error,
                            onClick = { sendKey(Remotemessage.RemoteKeyCode.KEYCODE_POWER) },
                        )

                        // Gesture Touchpad
                        AndroidTvTouchpad(
                            onSendKey = { sendKey(it) },
                        )

                        // System Row: Joined Back | Home | Menu
                        RemoteSystemButtonsRow(
                            onBack = { sendKey(Remotemessage.RemoteKeyCode.KEYCODE_BACK) },
                            onHome = { sendKey(Remotemessage.RemoteKeyCode.KEYCODE_HOME) },
                            onMenu = { sendKey(Remotemessage.RemoteKeyCode.KEYCODE_MENU) },
                            modifier = Modifier.fillMaxWidth(0.92f),
                        )

                        // Bottom Controls: Keyboard on left, Joined Volume in center, Extras on right
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RemoteButtonSingle(
                                name = "Keyboard",
                                icon = Icons.Outlined.Keyboard,
                                offsetX = 0f,
                                offsetY = 0f,
                                onClick = {
                                    vibrate()
                                    showKeyboardDialog = true
                                },
                            )

                            RemoteVolumePill(
                                onVolumeUp = {
                                    sendKey(Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_UP)
                                },
                                onVolumeDown = {
                                    sendKey(Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_DOWN)
                                },
                            )

                            val offScreenNonDigits = baseTvDevice.getAllOffScreenNonDigits()
                            if (offScreenNonDigits.isNotEmpty()) {
                                AndroidTvButtonExtra(
                                    extraButtons = offScreenNonDigits,
                                    size = 64.dp,
                                    onClick = { button ->
                                        if (button.isKeyboardAction()) {
                                            showKeyboardDialog = true
                                        } else {
                                            button.getRemoteKeyCode()?.let { sendKey(it) }
                                        }
                                    },
                                )
                            } else {
                                Spacer(modifier = Modifier.size(64.dp))
                            }
                        }
                    }
                } else {
                    AndroidTvUniversalRemote(
                        tvDevice = baseTvDevice,
                        layoutLimits = layoutLimits,
                        onSendKey = { sendKey(it) },
                        onOpenKeyboard = { showKeyboardDialog = true },
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    when (pairingStatus) {
                        PairingStatus.PAIRING -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(48.dp),
                                strokeWidth = 4.dp,
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "Pairing",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Follow the prompt on your TV screen to pair",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                        PairingStatus.CANCELLED -> {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(72.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Tv,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(36.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "Pairing Cancelled",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Pairing is required to control this TV.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedButton(
                                    onClick = onBack,
                                    shape = RoundedCornerShape(24.dp),
                                ) {
                                    Text("Go Back")
                                }
                                Button(
                                    onClick = { startPairing() },
                                    shape = RoundedCornerShape(24.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Pair TV")
                                }
                            }
                        }
                        PairingStatus.FAILED -> {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.size(72.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(36.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            val isNotFound = pairingErrorMessage
                                ?.contains("find or reach", ignoreCase = true) == true
                            Text(
                                text = if (isNotFound) "Device Not Found" else "Pairing Failed",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = pairingErrorMessage
                                    ?: "Could not pair with the TV. Please try again.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedButton(
                                    onClick = onBack,
                                    shape = RoundedCornerShape(24.dp),
                                ) {
                                    Text("Go Back")
                                }
                                Button(
                                    onClick = { startPairing() },
                                    shape = RoundedCornerShape(24.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Try Again")
                                }
                            }
                        }
                        PairingStatus.IDLE -> {
                            val state = connectionState
                            if (state is AndroidTvClient.ConnectionState.Error) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.size(72.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.ErrorOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.size(36.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = state.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedButton(
                                        onClick = onBack,
                                        shape = RoundedCornerShape(24.dp),
                                    ) {
                                        Text("Go Back")
                                    }
                                    Button(
                                        onClick = { client.connect(host) },
                                        shape = RoundedCornerShape(24.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Retry")
                                    }
                                }
                            } else {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(48.dp),
                                    strokeWidth = 4.dp,
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = "Connecting...",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Keyboard Text Input Dialog
    if (showKeyboardDialog) {
        val clipboardManager = LocalClipboardManager.current
        val keyboardController = LocalSoftwareKeyboardController.current
        val directFocusRequester = remember { FocusRequester() }
        var directInputBuffer by remember {
            mutableStateOf(TextFieldValue(text = " ", selection = TextRange(1)))
        }
        var directPreviewText by remember { mutableStateOf("") }
        var directInputTick by remember { mutableIntStateOf(0) }

        LaunchedEffect(isDirectInput) {
            if (isDirectInput) {
                delay(100)
                directFocusRequester.requestFocus()
                keyboardController?.show()
            }
        }

        LaunchedEffect(directInputTick) {
            if (directInputTick > 0 && directPreviewText.isNotEmpty()) {
                delay(1000L)
                directPreviewText = ""
                directInputBuffer = TextFieldValue(text = " ", selection = TextRange(1))
            }
        }

        AlertDialog(
            onDismissRequest = {
                textToSend = ""
                directPreviewText = ""
                directInputBuffer = TextFieldValue(text = " ", selection = TextRange(1))
                showKeyboardDialog = false
            },
            title = { Text("Keyboard Input") },
            text = {
                Column {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = isDirectInput,
                            onClick = {
                                if (!isDirectInput) {
                                    isDirectInput = true
                                    textToSend = ""
                                    directPreviewText = ""
                                    directInputBuffer = TextFieldValue(
                                        text = " ",
                                        selection = TextRange(1),
                                    )
                                }
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        ) {
                            Text("Direct")
                        }
                        SegmentedButton(
                            selected = !isDirectInput,
                            onClick = {
                                if (isDirectInput) {
                                    isDirectInput = false
                                    textToSend = ""
                                    directPreviewText = ""
                                }
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        ) {
                            Text("Text Box")
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (isDirectInput) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                .clickable {
                                    directFocusRequester.requestFocus()
                                    keyboardController?.show()
                                }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicTextField(
                                value = directInputBuffer,
                                onValueChange = { newValue ->
                                    if (!newValue.text.startsWith(" ")) {
                                        // Sentinel space was deleted -> user pressed Backspace
                                        vibrate()
                                        client.sendBackspace()
                                        directInputBuffer = TextFieldValue(
                                            text = " ",
                                            selection = TextRange(1),
                                        )
                                        if (directPreviewText.isNotEmpty()) {
                                            directPreviewText = directPreviewText.dropLast(1)
                                        }
                                        directInputTick++
                                    } else {
                                        val oldActual = directInputBuffer.text.drop(1)
                                        val newActual = newValue.text.drop(1)
                                        val diff = AndroidTvClient.computeTextDiff(
                                            oldActual,
                                            newActual,
                                        )
                                        directInputBuffer = newValue
                                        repeat(diff.backspaces) {
                                            client.sendBackspace()
                                        }
                                        if (diff.textToInsert.isNotEmpty()) {
                                            client.sendText(diff.textToInsert)
                                        }
                                        directPreviewText = newActual
                                        directInputTick++
                                    }
                                },
                                modifier = Modifier
                                    .size(1.dp)
                                    .alpha(0f)
                                    .focusRequester(directFocusRequester),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        vibrate()
                                        client.sendKey(Remotemessage.RemoteKeyCode.KEYCODE_ENTER)
                                        directPreviewText = ""
                                        directInputBuffer = TextFieldValue(
                                            text = " ",
                                            selection = TextRange(1),
                                        )
                                    },
                                ),
                            )
                            androidx.compose.animation.AnimatedVisibility(
                                visible = directPreviewText.isNotEmpty(),
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                Text(
                                    text = directPreviewText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (directPreviewText.isEmpty()) {
                                Text(
                                    text = "Type on your keyboard...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Type or paste text, then tap Send to TV.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = textToSend,
                            onValueChange = { textToSend = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search or type here...") },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        val clipText = clipboardManager.getText()?.text
                                        if (!clipText.isNullOrEmpty()) {
                                            textToSend += clipText
                                        }
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentPaste,
                                        contentDescription = "Paste from clipboard",
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (textToSend.isNotEmpty()) {
                                        vibrate()
                                        client.sendText(textToSend)
                                        textToSend = ""
                                    }
                                },
                            ),
                        )
                    }
                }
            },
            confirmButton = {
                if (!isDirectInput) {
                    Button(
                        onClick = {
                            if (textToSend.isNotEmpty()) {
                                vibrate()
                                client.sendText(textToSend)
                                textToSend = ""
                            }
                        },
                        enabled = textToSend.isNotEmpty(),
                    ) {
                        Text("Send to TV")
                    }
                }
            },
            dismissButton = {
                if (!isDirectInput) {
                    TextButton(
                        onClick = {
                            textToSend = ""
                            showKeyboardDialog = false
                        },
                    ) {
                        Text("Cancel")
                    }
                }
            },
        )
    }

    // Pairing Dialog
    if (showPairingDialog) {
        AlertDialog(
            onDismissRequest = {
                activePairingSession?.close()
                activePairingSession = null
                showPairingDialog = false
                pairingStatus = PairingStatus.CANCELLED
            },
            title = { Text("Pairing with TV") },
            text = {
                Column {
                    if (isPairingLoading && activePairingSession == null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Initiating connection with TV...")
                        }
                    } else {
                        Text(
                            text = "Enter the 6-character alphanumeric code " +
                                "displayed on your TV screen:",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = pairingPin,
                            onValueChange = {
                                if (it.length <= 6) pairingPin = it.uppercase()
                            },
                            label = { Text("6-character code") },
                            placeholder = { Text("e.g. 1A2B3C") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            isError = pairingError != null,
                        )
                        if (pairingError != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = pairingError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (activePairingSession != null) {
                    Button(
                        onClick = { submitPin(pairingPin) },
                        enabled = pairingPin.length == 6 && !isPairingLoading,
                    ) {
                        if (isPairingLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Text("Pair")
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        activePairingSession?.close()
                        activePairingSession = null
                        showPairingDialog = false
                        pairingStatus = PairingStatus.CANCELLED
                    },
                ) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun AndroidTvButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        modifier = Modifier.size(56.dp),
        tonalElevation = 2.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

private enum class TouchpadDirection {
    UP,
    DOWN,
    LEFT,
    RIGHT,
}

@Composable
private fun AndroidTvTouchpad(
    onSendKey: (Remotemessage.RemoteKeyCode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()
    var isTouched by remember { mutableStateOf(false) }
    var touchPos by remember { mutableStateOf<Offset?>(null) }
    var activeDirection by remember { mutableStateOf<TouchpadDirection?>(null) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    Box(
        modifier = modifier
            .fillMaxWidth(0.85f)
            .height(230.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .border(
                width = 1.5.dp,
                color =
                if (isTouched) {
                    primaryColor.copy(alpha = 0.6f)
                } else {
                    outlineColor.copy(alpha = 0.8f)
                },
                shape = RoundedCornerShape(32.dp),
            )
            .pointerInput(Unit) {
                val touchSlop = viewConfiguration.touchSlop
                val swipeThreshold = 36.dp.toPx()
                val continuousStep = 52.dp.toPx()

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downTime = System.currentTimeMillis()
                    val startPos = down.position
                    var lastTriggerPos = down.position
                    var totalMoved = 0f
                    var isSwipeTriggered = false

                    touchPos = down.position
                    isTouched = true

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val current = event.changes.firstOrNull { it.id == down.id } ?: break

                        if (!current.pressed) {
                            val duration = System.currentTimeMillis() - downTime
                            if (!isSwipeTriggered && totalMoved < touchSlop && duration < 600) {
                                onSendKey(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER)
                            }
                            current.consume()
                            break
                        }

                        val currentPos = current.position
                        touchPos = currentPos

                        val dxTotal = currentPos.x - startPos.x
                        val dyTotal = currentPos.y - startPos.y
                        val distTotal = sqrt(dxTotal * dxTotal + dyTotal * dyTotal)
                        if (distTotal > totalMoved) totalMoved = distTotal

                        val dxStep = currentPos.x - lastTriggerPos.x
                        val dyStep = currentPos.y - lastTriggerPos.y

                        val thresholdToUse =
                            if (!isSwipeTriggered) swipeThreshold else continuousStep

                        if (abs(dxStep) >= thresholdToUse || abs(dyStep) >= thresholdToUse) {
                            if (abs(dxStep) > abs(dyStep)) {
                                if (dxStep > 0) {
                                    activeDirection = TouchpadDirection.RIGHT
                                    onSendKey(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT)
                                } else {
                                    activeDirection = TouchpadDirection.LEFT
                                    onSendKey(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_LEFT)
                                }
                            } else {
                                if (dyStep > 0) {
                                    activeDirection = TouchpadDirection.DOWN
                                    onSendKey(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_DOWN)
                                } else {
                                    activeDirection = TouchpadDirection.UP
                                    onSendKey(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_UP)
                                }
                            }
                            isSwipeTriggered = true
                            lastTriggerPos = currentPos
                            current.consume()

                            coroutineScope.launch {
                                delay(200)
                                activeDirection = null
                            }
                        }
                    }

                    isTouched = false
                    touchPos = null
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        // Visual touch indicator / trail
        Canvas(modifier = Modifier.fillMaxSize()) {
            touchPos?.let { pos ->
                drawCircle(
                    color = primaryColor.copy(alpha = 0.15f),
                    radius = 36.dp.toPx(),
                    center = pos,
                )
                drawCircle(
                    color = primaryColor.copy(alpha = 0.5f),
                    radius = 8.dp.toPx(),
                    center = pos,
                )
            }
        }

        // Top Chevron (Up)
        Icon(
            imageVector = Icons.Outlined.KeyboardArrowUp,
            contentDescription = "Up",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
                .size(32.dp),
            tint = if (activeDirection == TouchpadDirection.UP) {
                primaryColor
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
            },
        )

        // Bottom Chevron (Down)
        Icon(
            imageVector = Icons.Outlined.KeyboardArrowDown,
            contentDescription = "Down",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
                .size(32.dp),
            tint = if (activeDirection == TouchpadDirection.DOWN) {
                primaryColor
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
            },
        )

        // Left Chevron (Left)
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
            contentDescription = "Left",
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp)
                .size(32.dp),
            tint = if (activeDirection == TouchpadDirection.LEFT) {
                primaryColor
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
            },
        )

        // Right Chevron (Right)
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = "Right",
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp)
                .size(32.dp),
            tint = if (activeDirection == TouchpadDirection.RIGHT) {
                primaryColor
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
            },
        )

        // Center Hint / Status
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        if (isTouched) {
                            primaryColor.copy(alpha = 0.2f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        },
                    )
                    .border(
                        1.dp,
                        if (isTouched) {
                            primaryColor
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        },
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.TouchApp,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    tint =
                    if (isTouched) {
                        primaryColor
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    },
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Swipe to move • Tap for OK",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            )
        }
    }
}
