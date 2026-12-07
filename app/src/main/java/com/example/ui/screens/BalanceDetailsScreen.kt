package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.WalletEntity
import com.example.data.local.entity.WalletType
import com.example.ui.DashboardSummary
import com.example.ui.components.AnimatedGlassModalHost
import com.example.ui.components.CategoryIcons
import com.example.ui.components.GlassAppBar
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.WalletFormDialog
import com.example.ui.components.squircleShape
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountDisplay
import com.example.ui.theme.MonoAmountTitle
import com.example.util.Formatters

@Composable
fun BalanceDetailsScreen(
    summary: DashboardSummary,
    onBack: () -> Unit,
    onCreateWallet: (name: String, type: String, subType: String, balance: Long) -> Unit,
    onUpdateWallet: (WalletEntity) -> Unit,
    onDeleteWallet: (WalletEntity) -> Unit,
    onQuickTransfer: () -> Unit,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingWallet by remember { mutableStateOf<WalletEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        GlassAppBar(
            title = strings.balanceAndWallets,
            subtitle = strings.cashAndDigitalBreakdown,
            navigationIcon = {
                GlassIconButton(
                    onClick = onBack,
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.closeButton,
                    testTag = "wallets_back_button",
                )
            },
            actions = {
                GlassIconButton(
                    onClick = { showCreateDialog = true },
                    icon = Icons.Rounded.Add,
                    contentDescription = strings.addWallet,
                    testTag = "add_wallet_button",
                )
            },
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                GlassCard(testTag = "wallets_total_card") {
                    Text(strings.totalCombinedBalance, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = Formatters.formatRupiah(summary.totalBalance),
                        style = MonoAmountDisplay,
                        color = colors.primaryText,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("A. ${strings.cashBalanceSection}", style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                            Text(Formatters.formatRupiah(summary.cashBalance), style = MonoAmountTitle, color = colors.primaryText)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("B. ${strings.digitalBalanceSection}", style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                            Text(Formatters.formatRupiah(summary.digitalBalance), style = MonoAmountTitle, color = colors.primaryText)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        GlassButton(
                            onClick = onQuickTransfer,
                            isPrimary = false,
                            modifier = Modifier.weight(1f),
                            testTag = "wallets_transfer_button",
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.transfer)
                        }
                        GlassButton(
                            onClick = { showCreateDialog = true },
                            isPrimary = true,
                            modifier = Modifier.weight(1f),
                            testTag = "wallets_new_button",
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.addWallet)
                        }
                    }
                }
            }

            // A. Cash Wallets
            item {
                Text(
                    text = "${strings.cashBalanceSection} (${Formatters.formatRupiah(summary.cashBalance)})",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.primaryText,
                )
            }
            items(summary.cashWallets, key = { it.id }) { wallet ->
                WalletRowCard(
                    wallet = wallet,
                    onEdit = { editingWallet = wallet },
                    onDelete = { onDeleteWallet(wallet) },
                )
            }

            // B. Digital Wallets
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${strings.digitalBalanceSection} (${Formatters.formatRupiah(summary.digitalBalance)})",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.primaryText,
                )
            }
            if (summary.digitalWallets.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            text = strings.noDigitalWallets,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText,
                        )
                    }
                }
            } else {
                items(summary.digitalWallets, key = { it.id }) { wallet ->
                    WalletRowCard(
                        wallet = wallet,
                        onEdit = { editingWallet = wallet },
                        onDelete = { onDeleteWallet(wallet) },
                    )
                }
            }
        }
    }

    val walletDialogTarget: Pair<Boolean, WalletEntity?>? = when {
        editingWallet != null -> true to editingWallet
        showCreateDialog -> false to null
        else -> null
    }
    AnimatedGlassModalHost(targetState = walletDialogTarget) { (isEdit, target), visible, onExitFinished ->
        WalletFormDialog(
            existingWallet = target,
            onDismiss = {
                showCreateDialog = false
                editingWallet = null
            },
            onSave = { name, type, subType, balance ->
                if (isEdit && target != null) {
                    onUpdateWallet(target.copy(name = name, subType = subType, balance = balance))
                } else {
                    onCreateWallet(name, type, subType, balance)
                }
                showCreateDialog = false
                editingWallet = null
            },
            visible = visible,
            onExitFinished = onExitFinished,
        )
    }
}

@Composable
private fun WalletRowCard(
    wallet: WalletEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val typeDisplay = if (wallet.type == WalletType.CASH) strings.walletTypeCash else strings.walletTypeDigital
    GlassCard(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        testTag = "wallet_card_${wallet.id}",
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(squircleShape(44.dp))
                    .background(colors.secondaryBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = CategoryIcons.forWalletSubType(wallet.subType, wallet.type),
                    contentDescription = wallet.subType,
                    tint = colors.primaryText,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = wallet.name + if (wallet.isDefault) " (${strings.defaultTag})" else "",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryText,
                )
                Text(
                    text = "${wallet.subType} • $typeDisplay",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText,
                )
            }
            Text(
                text = Formatters.formatRupiah(wallet.balance),
                style = MonoAmountTitle,
                color = colors.primaryText,
            )
            IconButton(
                onClick = onEdit,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("edit_wallet_${wallet.id}"),
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = strings.editWallet, tint = colors.secondaryText)
            }
            if (!wallet.isDefault) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("delete_wallet_${wallet.id}"),
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.deleteButton, tint = colors.expense)
                }
            }
        }
    }
}
