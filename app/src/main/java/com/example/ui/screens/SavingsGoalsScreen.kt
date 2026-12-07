package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.local.entity.SavingsGoalEntity
import com.example.data.local.entity.WalletEntity
import com.example.ui.components.AnimatedGlassModalHost
import com.example.ui.components.GlassAppBar
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDatePickerDialog
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassInputField
import com.example.ui.components.SelectableGlassChip
import com.example.ui.components.squircleShape
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAppearancePrefs
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountBody
import com.example.util.Formatters
import com.example.util.WishlistPhotoStorage
import java.io.File

@Composable
fun SavingsGoalsScreen(
    goals: List<SavingsGoalEntity>,
    wallets: List<WalletEntity>,
    onBack: () -> Unit,
    onSaveGoal: (
        existingId: Long?,
        name: String,
        target: Long,
        saved: Long,
        targetDateMillis: Long?,
        imagePath: String?,
        previousImagePath: String?,
    ) -> Unit,
    onContribute: (goal: SavingsGoalEntity, amount: Long, walletIdForTransaction: Long?) -> Unit,
    onDeleteGoal: (SavingsGoalEntity) -> Unit,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val appearance = LocalAppearancePrefs.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var contributingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        GlassAppBar(
            title = strings.wishlistTitle,
            subtitle = strings.wishlistSubtitle,
            navigationIcon = {
                GlassIconButton(
                    onClick = onBack,
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.closeButton,
                    testTag = "savings_back_button",
                )
            },
            actions = {
                GlassIconButton(
                    onClick = { showCreateDialog = true },
                    icon = Icons.Rounded.Add,
                    contentDescription = strings.newGoalTitle,
                    testTag = "add_goal_button",
                )
            },
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (goals.isEmpty()) {
                item {
                    GlassCard(testTag = "savings_empty_state") {
                        Text(strings.noGoalsYet, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.noGoalsDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        GlassButton(onClick = { showCreateDialog = true }, isPrimary = true, testTag = "create_first_goal_button") {
                            Text(strings.createGoalButton)
                        }
                    }
                }
            } else {
                items(goals, key = { it.id }) { goal ->
                    val pct = if (goal.targetAmount > 0L) ((goal.savedAmount * 100L) / goal.targetAmount).toInt().coerceAtLeast(0) else 0
                    val clampedFraction = (pct / 100f).coerceIn(0f, 1f)
                    val photoFile = remember(goal.imagePath) {
                        goal.imagePath?.let { File(it) }?.takeIf { it.exists() }
                    }

                    GlassCard(testTag = "goal_card_${goal.id}") {
                        if (photoFile != null) {
                            AsyncImage(
                                model = photoFile,
                                contentDescription = goal.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(156.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, colors.hairline, RoundedCornerShape(16.dp))
                                    .testTag("goal_photo_${goal.id}"),
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(goal.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = goal.targetDateMillis?.let {
                                        "${strings.dateLabel}: ${Formatters.formatDateShort(it, appearance.language)}"
                                    } ?: strings.notSet,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.secondaryText,
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { editingGoal = goal },
                                    modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = strings.editButton, tint = colors.secondaryText)
                                }
                                IconButton(
                                    onClick = { onDeleteGoal(goal) },
                                    modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.deleteButton, tint = colors.expense)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(colors.secondaryBg),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(clampedFraction)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(if (pct >= 100) colors.income else colors.primaryText),
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${Formatters.formatRupiah(goal.savedAmount)} / ${Formatters.formatRupiah(goal.targetAmount)}",
                                style = MonoAmountBody,
                            )
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (pct >= 100) colors.income else colors.primaryText,
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        GlassButton(
                            onClick = { contributingGoal = goal },
                            isPrimary = false,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "contribute_goal_${goal.id}",
                        ) {
                            Text(strings.addSavingsProgress)
                        }
                    }
                }
            }
        }
    }

    val goalFormTarget: Pair<Boolean, SavingsGoalEntity?>? = when {
        editingGoal != null -> true to editingGoal
        showCreateDialog -> false to null
        else -> null
    }
    AnimatedGlassModalHost(targetState = goalFormTarget) { (_, targetGoal), visible, onExitFinished ->
        GoalFormDialog(
            existing = targetGoal,
            onDismiss = {
                showCreateDialog = false
                editingGoal = null
            },
            onSave = { name, target, saved, dateMillis, imagePath ->
                onSaveGoal(
                    targetGoal?.id,
                    name,
                    target,
                    saved,
                    dateMillis,
                    imagePath,
                    targetGoal?.imagePath,
                )
                showCreateDialog = false
                editingGoal = null
            },
            visible = visible,
            onExitFinished = onExitFinished,
        )
    }

    AnimatedGlassModalHost(targetState = contributingGoal) { goal, visible, onExitFinished ->
        ContributeGoalDialog(
            goal = goal,
            wallets = wallets,
            onDismiss = { contributingGoal = null },
            onContribute = { amount, walletId ->
                onContribute(goal, amount, walletId)
                contributingGoal = null
            },
            visible = visible,
            onExitFinished = onExitFinished,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalFormDialog(
    existing: SavingsGoalEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, target: Long, saved: Long, targetDateMillis: Long?, imagePath: String?) -> Unit,
    visible: Boolean = true,
    onExitFinished: () -> Unit = {},
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val appearance = LocalAppearancePrefs.current
    val context = LocalContext.current

    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var targetText by remember(existing) { mutableStateOf(existing?.targetAmount?.toString() ?: "") }
    var savedText by remember(existing) { mutableStateOf(existing?.savedAmount?.toString() ?: "0") }
    var targetDateMillis by remember(existing) { mutableStateOf(existing?.targetDateMillis) }
    var selectedImagePath by remember(existing) { mutableStateOf(existing?.imagePath) }
    var pendingCameraTempFile by remember { mutableStateOf<File?>(null) }
    var photoPermissionMessage by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val copied = WishlistPhotoStorage.copyFromUri(context, uri)
            if (copied != null) {
                if (selectedImagePath != null && selectedImagePath != existing?.imagePath) {
                    WishlistPhotoStorage.deletePhotoIfManaged(selectedImagePath)
                }
                selectedImagePath = copied
                photoPermissionMessage = null
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val tempFile = pendingCameraTempFile
        pendingCameraTempFile = null
        if (success && tempFile != null) {
            val savedPath = WishlistPhotoStorage.persistCameraFile(context, tempFile)
            if (savedPath != null) {
                if (selectedImagePath != null && selectedImagePath != existing?.imagePath) {
                    WishlistPhotoStorage.deletePhotoIfManaged(selectedImagePath)
                }
                selectedImagePath = savedPath
                photoPermissionMessage = null
            }
        } else {
            tempFile?.delete()
        }
    }

    fun launchCamera() {
        val (uri, tempFile) = WishlistPhotoStorage.createCameraTempUri(context)
        pendingCameraTempFile = tempFile
        cameraLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            photoPermissionMessage = null
            launchCamera()
        } else {
            photoPermissionMessage = strings.cameraPermissionDenied
        }
    }

    GlassDialog(
        visible = visible,
        onDismissRequest = {
            if (selectedImagePath != null && selectedImagePath != existing?.imagePath) {
                WishlistPhotoStorage.deletePhotoIfManaged(selectedImagePath)
            }
            onDismiss()
        },
        onExitFinished = onExitFinished,
        title = if (existing != null) strings.editGoalTitle else strings.newGoalTitle,
    ) {
        // Photo picker & preview section
        Text(strings.itemPhotoLabel, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
        Spacer(modifier = Modifier.height(6.dp))

        val previewFile = remember(selectedImagePath) {
            selectedImagePath?.let { File(it) }?.takeIf { it.exists() }
        }
        if (previewFile != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, colors.hairline, RoundedCornerShape(14.dp)),
            ) {
                AsyncImage(
                    model = previewFile,
                    contentDescription = strings.itemPhotoLabel,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("goal_photo_preview"),
                )
                IconButton(
                    onClick = {
                        if (selectedImagePath != existing?.imagePath) {
                            WishlistPhotoStorage.deletePhotoIfManaged(selectedImagePath)
                        }
                        selectedImagePath = null
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(32.dp)
                        .clip(squircleShape(32.dp))
                        .background(colors.primaryBg.copy(alpha = 0.85f))
                        .testTag("remove_goal_photo_button"),
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = strings.removePhoto,
                        tint = colors.expense,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GlassButton(
                onClick = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                isPrimary = false,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                testTag = "pick_goal_gallery_button",
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (previewFile != null) strings.changePhoto else strings.chooseFromGallery, maxLines = 1)
            }
            GlassButton(
                onClick = {
                    val hasCam = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                        PackageManager.PERMISSION_GRANTED
                    if (hasCam) {
                        launchCamera()
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                isPrimary = false,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                testTag = "pick_goal_camera_button",
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.takeCameraPhoto, maxLines = 1)
            }
        }

        if (photoPermissionMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(photoPermissionMessage!!, style = MaterialTheme.typography.bodySmall, color = colors.warning)
        }

        Spacer(modifier = Modifier.height(10.dp))
        GlassInputField(
            value = name,
            onValueChange = {
                name = it
                error = null
            },
            label = strings.itemNameLabel,
            placeholder = strings.itemNamePlaceholder,
            testTag = "goal_name_input",
        )
        Spacer(modifier = Modifier.height(10.dp))
        GlassInputField(
            value = targetText,
            onValueChange = {
                targetText = it.filter { c -> c.isDigit() }.take(13)
                error = null
            },
            label = strings.targetPriceLabel,
            prefix = { Text("Rp ", style = MonoAmountBody, color = colors.secondaryText) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            testTag = "goal_target_input",
        )
        Spacer(modifier = Modifier.height(10.dp))
        GlassInputField(
            value = savedText,
            onValueChange = { savedText = it.filter { c -> c.isDigit() }.take(13) },
            label = strings.currentSavedLabel,
            prefix = { Text("Rp ", style = MonoAmountBody, color = colors.secondaryText) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            testTag = "goal_saved_input",
        )
        Spacer(modifier = Modifier.height(10.dp))
        GlassCard(
            onClick = { showDatePicker = true },
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(strings.targetDateOptional, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                    Text(
                        targetDateMillis?.let { Formatters.formatDateShort(it, appearance.language) } ?: strings.notSet,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Icon(Icons.Rounded.CalendarMonth, contentDescription = strings.dateLabel)
            }
        }
        if (error != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(error!!, style = MaterialTheme.typography.bodyMedium, color = colors.expense)
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GlassButton(
                onClick = {
                    if (selectedImagePath != null && selectedImagePath != existing?.imagePath) {
                        WishlistPhotoStorage.deletePhotoIfManaged(selectedImagePath)
                    }
                    onDismiss()
                },
                isPrimary = false,
                modifier = Modifier.weight(1f),
            ) {
                Text(strings.cancelButton)
            }
            GlassButton(
                onClick = {
                    val t = targetText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                    val s = savedText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                    if (name.isBlank()) {
                        error = strings.nameRequiredError
                        return@GlassButton
                    }
                    if (t <= 0L) {
                        error = strings.amountError
                        return@GlassButton
                    }
                    onSave(name.trim(), t, s, targetDateMillis, selectedImagePath)
                },
                isPrimary = true,
                modifier = Modifier.weight(1f),
                testTag = "save_goal_button",
            ) {
                Text(strings.saveButton)
            }
        }
    }

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = targetDateMillis ?: System.currentTimeMillis())
    LaunchedEffect(showDatePicker) {
        if (showDatePicker) {
            datePickerState.selectedDateMillis = targetDateMillis ?: System.currentTimeMillis()
        }
    }
    GlassDatePickerDialog(
        visible = showDatePicker,
        state = datePickerState,
        confirmLabel = strings.selectButton,
        dismissLabel = strings.clearButton,
        onConfirm = {
            targetDateMillis = datePickerState.selectedDateMillis
            showDatePicker = false
        },
        onDismissButtonClick = {
            targetDateMillis = null
            showDatePicker = false
        },
        onDismissRequest = { showDatePicker = false },
    )
}

@Composable
private fun ContributeGoalDialog(
    goal: SavingsGoalEntity,
    wallets: List<WalletEntity>,
    onDismiss: () -> Unit,
    onContribute: (amount: Long, walletIdForTransaction: Long?) -> Unit,
    visible: Boolean = true,
    onExitFinished: () -> Unit = {},
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    var amountText by remember(goal) { mutableStateOf("") }
    var recordTransaction by remember(goal) { mutableStateOf(false) }
    var selectedWalletId by remember(wallets) { mutableStateOf(wallets.firstOrNull()?.id) }
    var error by remember { mutableStateOf<String?>(null) }

    GlassDialog(
        visible = visible,
        onDismissRequest = onDismiss,
        onExitFinished = onExitFinished,
        title = strings.addToGoalTitle(goal.name),
    ) {
        GlassInputField(
            value = amountText,
            onValueChange = {
                amountText = it.filter { c -> c.isDigit() }.take(13)
                error = null
            },
            label = strings.amountLabel,
            prefix = { Text("Rp ", style = MonoAmountBody, color = colors.secondaryText) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            testTag = "goal_contribute_input",
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.recordAsWalletTx, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = if (recordTransaction) strings.subtractWalletHint else strings.progressOnlyHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondaryText,
                )
            }
            Switch(checked = recordTransaction, onCheckedChange = { recordTransaction = it })
        }
        if (recordTransaction && wallets.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                wallets.forEach { w ->
                    SelectableGlassChip(
                        label = w.name,
                        selected = selectedWalletId == w.id,
                        onClick = { selectedWalletId = w.id },
                        yieldToParentScroll = true,
                    )
                }
            }
        }
        if (error != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(error!!, style = MaterialTheme.typography.bodyMedium, color = colors.expense)
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GlassButton(onClick = onDismiss, isPrimary = false, modifier = Modifier.weight(1f)) {
                Text(strings.cancelButton)
            }
            GlassButton(
                onClick = {
                    val amt = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                    if (amt <= 0L) {
                        error = strings.amountError
                        return@GlassButton
                    }
                    onContribute(amt, if (recordTransaction) selectedWalletId else null)
                },
                isPrimary = true,
                modifier = Modifier.weight(1f),
                testTag = "confirm_goal_contribute_button",
            ) {
                Text(strings.addButton)
            }
        }
    }
}
