package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryIcons {
    fun forKey(iconKey: String?): ImageVector = when (iconKey) {
        "allowance" -> Icons.Rounded.AccountBalanceWallet
        "salary" -> Icons.Rounded.Work
        "bonus" -> Icons.Rounded.AttachMoney
        "gift" -> Icons.Rounded.CardGiftcard
        "business" -> Icons.Rounded.Storefront
        "other_income" -> Icons.Rounded.Payments
        "food" -> Icons.Rounded.Restaurant
        "transport" -> Icons.Rounded.DirectionsCar
        "home" -> Icons.Rounded.Bed
        "laundry" -> Icons.Rounded.LocalLaundryService
        "education" -> Icons.Rounded.School
        "shopping" -> Icons.Rounded.ShoppingBag
        "entertainment" -> Icons.Rounded.Movie
        "health" -> Icons.Rounded.MedicalServices
        "bills" -> Icons.Rounded.ReceiptLong
        "savings" -> Icons.Rounded.Savings
        "other_expense" -> Icons.Rounded.Category
        "transfer" -> Icons.Rounded.SwapHoriz
        else -> Icons.Rounded.Category
    }

    fun forWalletSubType(subType: String, type: String): ImageVector = when {
        type == "CASH" -> Icons.Rounded.Payments
        subType.equals("Bank", ignoreCase = true) -> Icons.Rounded.AccountBalance
        else -> Icons.Rounded.PhoneAndroid
    }
}
