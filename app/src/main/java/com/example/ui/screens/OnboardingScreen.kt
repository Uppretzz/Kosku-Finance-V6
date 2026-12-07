package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassInputField
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassLayer
import com.example.ui.components.squircleShape
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAppearancePrefs
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountBody
import com.example.ui.theme.MonoAmountTitle
import com.example.util.Formatters
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OnboardingScreen(
    onCompleteOnboarding: (name: String, age: Int, cashBalance: Long, bankBalance: Long) -> Unit,
) {
    val strings = LocalAppStrings.current
    val colors = LocalKosKuColors.current
    val appearance = LocalAppearancePrefs.current

    var step by remember { mutableIntStateOf(0) }
    var userName by remember { mutableStateOf("") }
    var userAgeText by remember { mutableStateOf("") }
    var cashBalanceText by remember { mutableStateOf("0") }
    var bankBalanceText by remember { mutableStateOf("0") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val transitionDuration = if (appearance.animationsEnabled) 260 else 0

    LiquidGlassBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val forward = targetState >= initialState
                    val enter = fadeIn(tween(transitionDuration)) +
                        slideInHorizontally(tween(transitionDuration)) { full ->
                            if (forward) full / 7 else -full / 7
                        }
                    val exit = fadeOut(tween(transitionDuration)) +
                        slideOutHorizontally(tween(transitionDuration)) { full ->
                            if (forward) -full / 7 else full / 7
                        }
                    ((enter togetherWith exit) using SizeTransform(clip = false)).apply {
                        targetContentZIndex = 1f
                    }
                },
                label = "onboarding_step",
            ) { currentStep ->
                when (currentStep) {
                    // Page 1: Minimalist Liquid Glass Welcome Screen
                    0 -> {
                        val orbitPhase = if (appearance.animationsEnabled) {
                            val infinite = rememberInfiniteTransition(label = "welcome_orbit")
                            val angle by infinite.animateFloat(
                                initialValue = 0f,
                                targetValue = (2f * Math.PI).toFloat(),
                                animationSpec = infiniteRepeatable(
                                    animation = tween(durationMillis = 12000, easing = LinearEasing),
                                    repeatMode = RepeatMode.Restart,
                                ),
                                label = "orbit_angle",
                            )
                            angle
                        } else {
                            0.65f
                        }

                        // Proportionally centered hero + START CTA directly below description (no bottom edge pinning)
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 460.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = maxHeight)
                                    .verticalScroll(rememberScrollState())
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                // Minimalist geometric rings, horizon waves & subtle floating coin motifs
                                Box(
                                    modifier = Modifier.size(230.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val c = Offset(size.width / 2f, size.height / 2f)
                                        val ringColor = if (colors.isDark) Color.White else Color(0xFF333C4B)
                                        val waveColor = if (colors.isDark) Color.White else Color(0xFF4C5667)

                                        drawCircle(
                                            color = ringColor.copy(alpha = 0.08f),
                                            radius = size.minDimension * 0.46f,
                                            center = c,
                                            style = Stroke(width = 1.6f),
                                        )
                                        drawCircle(
                                            color = ringColor.copy(alpha = 0.14f),
                                            radius = size.minDimension * 0.36f,
                                            center = c,
                                            style = Stroke(width = 1.4f),
                                        )

                                        val horizonY = size.height * 0.68f
                                        val horizonPath = Path().apply {
                                            moveTo(size.width * 0.08f, horizonY)
                                            cubicTo(
                                                size.width * 0.34f,
                                                horizonY - 14f,
                                                size.width * 0.66f,
                                                horizonY + 14f,
                                                size.width * 0.92f,
                                                horizonY - 4f,
                                            )
                                        }
                                        drawPath(
                                            path = horizonPath,
                                            color = waveColor.copy(alpha = 0.16f),
                                            style = Stroke(width = 2.0f),
                                        )

                                        val orbitR1 = size.minDimension * 0.46f
                                        val dot1 = Offset(
                                            c.x + cos(orbitPhase) * orbitR1,
                                            c.y + sin(orbitPhase) * orbitR1,
                                        )
                                        val dot2 = Offset(
                                            c.x + cos(orbitPhase + 2.4f) * (size.minDimension * 0.36f),
                                            c.y + sin(orbitPhase + 2.4f) * (size.minDimension * 0.36f),
                                        )
                                        drawCircle(color = ringColor.copy(alpha = 0.28f), radius = 6.5f, center = dot1)
                                        drawCircle(color = ringColor.copy(alpha = 0.14f), radius = 12f, center = dot1)
                                        drawCircle(color = ringColor.copy(alpha = 0.22f), radius = 4.5f, center = dot2)
                                    }

                                    LiquidGlassLayer(
                                        config = appearance.surfaceGlass,
                                        isButtonLayer = false,
                                        shape = RoundedCornerShape(32.dp),
                                        elevation = 10.dp,
                                        modifier = Modifier.size(134.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.kosku_logo_original),
                                            contentDescription = "KosKu Finance Logo",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(16.dp)
                                                .clip(RoundedCornerShape(20.dp)),
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))
                                Text(
                                    text = strings.appName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.secondaryText,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = strings.welcomeTagline,
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primaryText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("onboarding_welcome_text"),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = strings.welcomeSubtitle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.secondaryText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                )
                                Spacer(modifier = Modifier.height(26.dp))

                                // Proportional, rounded Liquid Glass START button centered directly below description
                                GlassButton(
                                    onClick = {
                                        errorMessage = null
                                        step = 1
                                    },
                                    isPrimary = true,
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 13.dp),
                                    modifier = Modifier.widthIn(min = 184.dp, max = 228.dp),
                                    testTag = "onboarding_start_button",
                                ) {
                                    Text(strings.startButton, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Page 2: Personal Info (Data Diri)
                    1 -> {
                        val nameHasError = errorMessage == strings.nameRequiredError
                        val ageHasError = errorMessage == strings.validAgeError

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 480.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            OnboardingStepHeader(
                                currentStep = 1,
                                totalSteps = 2,
                                stepLabel = strings.stepProgressLabel(1, 2),
                                onBack = {
                                    errorMessage = null
                                    step = 0
                                },
                                backContentDesc = strings.backButton,
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = maxHeight)
                                        .verticalScroll(rememberScrollState())
                                        .padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(14.dp),
                                    ) {
                                Text(
                                    text = strings.personalInfoTitle,
                                    style = MaterialTheme.typography.displayMedium,
                                    color = colors.primaryText,
                                )
                                Text(
                                    text = strings.personalInfoSubtitle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.secondaryText,
                                )

                                GlassCard(shape = RoundedCornerShape(24.dp)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                        GlassInputField(
                                            value = userName,
                                            onValueChange = {
                                                userName = it
                                                errorMessage = null
                                            },
                                            label = strings.userNameLabel,
                                            placeholder = strings.userNamePlaceholder,
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Rounded.Person,
                                                    contentDescription = null,
                                                    tint = colors.secondaryText,
                                                )
                                            },
                                            isError = nameHasError,
                                            supportingText = if (nameHasError) errorMessage else null,
                                            testTag = "onboarding_name_input",
                                        )
                                        GlassInputField(
                                            value = userAgeText,
                                            onValueChange = {
                                                userAgeText = it.filter { c -> c.isDigit() }.take(3)
                                                errorMessage = null
                                            },
                                            label = strings.userAgeLabel,
                                            placeholder = strings.userAgePlaceholder,
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Rounded.Badge,
                                                    contentDescription = null,
                                                    tint = colors.secondaryText,
                                                )
                                            },
                                            isError = ageHasError,
                                            supportingText = if (ageHasError) errorMessage else null,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            testTag = "onboarding_age_input",
                                        )
                                    }
                                }
                                    }

                                    Spacer(modifier = Modifier.height(22.dp))

                                    GlassButton(
                                        onClick = {
                                            val cleanName = userName.trim()
                                            val parsedAge = userAgeText.toIntOrNull()
                                            if (cleanName.isEmpty()) {
                                                errorMessage = strings.nameRequiredError
                                                return@GlassButton
                                            }
                                            if (parsedAge == null || parsedAge !in 1..120) {
                                                errorMessage = strings.validAgeError
                                                return@GlassButton
                                            }
                                            errorMessage = null
                                            step = 2
                                        },
                                        isPrimary = true,
                                        shape = RoundedCornerShape(50),
                                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 13.dp),
                                        modifier = Modifier.widthIn(min = 188.dp, max = 236.dp),
                                        testTag = "onboarding_profile_confirm_button",
                                    ) {
                                        Text(strings.confirmButton, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Page 3: Initial Balances (Saldo Awal + Summary)
                    else -> {
                        val cashParsed = cashBalanceText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                        val bankParsed = bankBalanceText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                        val totalStarting = cashParsed + bankParsed
                        val parsedAge = userAgeText.toIntOrNull() ?: 18

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 480.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            OnboardingStepHeader(
                                currentStep = 2,
                                totalSteps = 2,
                                stepLabel = strings.stepProgressLabel(2, 2),
                                onBack = {
                                    errorMessage = null
                                    step = 1
                                },
                                backContentDesc = strings.backButton,
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = maxHeight)
                                        .verticalScroll(rememberScrollState())
                                        .padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                Text(
                                    text = strings.initialBalanceTitle,
                                    style = MaterialTheme.typography.displayMedium,
                                    color = colors.primaryText,
                                )
                                Text(
                                    text = strings.initialBalanceSubtitle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.secondaryText,
                                )

                                // Cash Wallet Setup Card
                                val walletBadgeShape = squircleShape(36.dp)
                                GlassCard(shape = RoundedCornerShape(22.dp), contentPadding = PaddingValues(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(walletBadgeShape)
                                                .background(colors.primaryText.copy(alpha = 0.09f))
                                                .border(0.8.dp, colors.hairline, walletBadgeShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Payments,
                                                contentDescription = null,
                                                tint = colors.primaryText,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(strings.cashBalanceInputLabel, style = MaterialTheme.typography.titleMedium)
                                            Text(strings.cashCardSubtitle, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    GlassInputField(
                                        value = cashBalanceText,
                                        onValueChange = {
                                            cashBalanceText = it.filter { c -> c.isDigit() }.take(13)
                                            errorMessage = null
                                        },
                                        label = strings.cashBalanceInputLabel,
                                        prefix = { Text("Rp ", style = MonoAmountBody, color = colors.secondaryText) },
                                        supportingText = Formatters.formatRupiah(cashParsed),
                                        textStyle = MonoAmountTitle,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        testTag = "onboarding_cash_input",
                                    )
                                }

                                // Rekening / Digital Wallet Setup Card
                                GlassCard(shape = RoundedCornerShape(22.dp), contentPadding = PaddingValues(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(walletBadgeShape)
                                                .background(colors.primaryText.copy(alpha = 0.09f))
                                                .border(0.8.dp, colors.hairline, walletBadgeShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AccountBalance,
                                                contentDescription = null,
                                                tint = colors.primaryText,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(strings.bankBalanceInputLabel, style = MaterialTheme.typography.titleMedium)
                                            Text(strings.bankCardSubtitle, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    GlassInputField(
                                        value = bankBalanceText,
                                        onValueChange = {
                                            bankBalanceText = it.filter { c -> c.isDigit() }.take(13)
                                            errorMessage = null
                                        },
                                        label = strings.bankBalanceInputLabel,
                                        prefix = { Text("Rp ", style = MonoAmountBody, color = colors.secondaryText) },
                                        supportingText = Formatters.formatRupiah(bankParsed),
                                        textStyle = MonoAmountTitle,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        testTag = "onboarding_bank_input",
                                    )
                                }

                                // Pre-confirmation Summary Card
                                GlassCard(
                                    shape = RoundedCornerShape(22.dp),
                                    contentPadding = PaddingValues(16.dp),
                                    testTag = "onboarding_summary_card",
                                ) {
                                    Text(
                                        text = strings.onboardingSummaryTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.secondaryText,
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    SummaryRow(
                                        label = userName.trim().ifEmpty { "-" },
                                        value = "$parsedAge ${strings.yearsOldSuffix}",
                                        valueStyle = MaterialTheme.typography.bodyMedium,
                                    )
                                    SummaryRow(
                                        label = strings.cashLabel,
                                        value = Formatters.formatRupiah(cashParsed),
                                        valueStyle = MonoAmountBody,
                                    )
                                    SummaryRow(
                                        label = strings.digitalLabel,
                                        value = Formatters.formatRupiah(bankParsed),
                                        valueStyle = MonoAmountBody,
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        color = colors.hairline.copy(alpha = 0.65f),
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = strings.onboardingTotalBalanceLabel,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.primaryText,
                                        )
                                        Text(
                                            text = Formatters.formatRupiah(totalStarting),
                                            style = MonoAmountTitle,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.primaryText,
                                        )
                                    }
                                }

                                        if (errorMessage != null) {
                                            Text(
                                                text = errorMessage!!,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.expense,
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(20.dp))

                                    GlassButton(
                                        onClick = {
                                            val cash = cashBalanceText.filter { it.isDigit() }.toLongOrNull()
                                            val bank = bankBalanceText.filter { it.isDigit() }.toLongOrNull()
                                            if (cash == null || bank == null || cash < 0L || bank < 0L) {
                                                errorMessage = strings.validBalanceError
                                                return@GlassButton
                                            }
                                            val cleanName = userName.trim()
                                            onCompleteOnboarding(cleanName, parsedAge, cash, bank)
                                        },
                                        isPrimary = true,
                                        shape = RoundedCornerShape(50),
                                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 13.dp),
                                        modifier = Modifier.widthIn(min = 192.dp, max = 244.dp),
                                        testTag = "onboarding_balance_confirm_button",
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(strings.confirmButton, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepHeader(
    currentStep: Int,
    totalSteps: Int,
    stepLabel: String,
    onBack: () -> Unit,
    backContentDesc: String,
) {
    val colors = LocalKosKuColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassIconButton(
                onClick = onBack,
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = backContentDesc,
                size = 44.dp,
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.secondaryBg.copy(alpha = 0.72f))
                    .border(0.9.dp, colors.hairline, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = stepLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (idx in 1..totalSteps) {
                val active = idx <= currentStep
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (active) colors.primaryText else colors.hairline.copy(alpha = 0.7f),
                        ),
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueStyle: androidx.compose.ui.text.TextStyle,
) {
    val colors = LocalKosKuColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.secondaryText,
        )
        Text(
            text = value,
            style = valueStyle,
            color = colors.primaryText,
            fontWeight = FontWeight.Medium,
        )
    }
}
