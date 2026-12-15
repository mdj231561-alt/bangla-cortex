package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowCircleDown
import androidx.compose.material.icons.rounded.ArrowCircleUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.PackPackRepository
import com.example.data.local.WalletProfileEntity
import com.example.domain.PaymentMethod
import com.example.domain.formatBdt
import com.example.domain.formatUsd
import com.example.ui.theme.BearishRed
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BkashPinkContainer
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.NagadOrangeContainer
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalletScreen(
    profile: WalletProfileEntity?,
    onOpenDemoRefill: () -> Unit,
    onUpdatePaymentSettings: (PaymentMethod, String, String, () -> Unit) -> Unit,
    onDepositDemo: (PaymentMethod, Double, String, String, (String) -> Unit) -> Unit,
    onWithdrawDemo: (PaymentMethod, Double, String, String, (String) -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current

    var isDepositTab by remember { mutableStateOf(true) }
    var selectedMethod by remember { mutableStateOf(PaymentMethod.BKASH) }

    val savedBkashNumber = profile?.bkashNumber ?: "01711000111"
    val savedBkashMode = profile?.bkashTransferMode ?: "SEND_MONEY"
    val savedNagadNumber = profile?.nagadNumber ?: "01811000222"
    val savedNagadMode = profile?.nagadTransferMode ?: "CASH_OUT"

    val activeSavedNumber = if (selectedMethod == PaymentMethod.BKASH) savedBkashNumber else savedNagadNumber
    val activeSavedMode = if (selectedMethod == PaymentMethod.BKASH) savedBkashMode else savedNagadMode

    var phoneInput by remember { mutableStateOf(activeSavedNumber) }
    var transferMode by remember { mutableStateOf(activeSavedMode) }
    var amountInput by remember { mutableStateOf("50") }
    var showPinDialog by remember { mutableStateOf(false) }
    var simulatedPin by remember { mutableStateOf("") }
    var lastReceiptTrx by remember { mutableStateOf<String?>(null) }

    var editingGateway by remember { mutableStateOf<PaymentMethod?>(null) }

    LaunchedEffect(selectedMethod, activeSavedNumber, activeSavedMode) {
        phoneInput = activeSavedNumber
        transferMode = activeSavedMode
    }

    val balanceUsd = profile?.balanceUsd ?: 100.0
    val parsedAmount = amountInput.toDoubleOrNull() ?: 0.0
    val bdtApprox = parsedAmount * PackPackRepository.BDT_PER_USD

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Balance Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(NavySurfaceElevated, NavySurface)
                        )
                    )
                    .border(1.dp, GoldPrimary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = "ওয়ালেট",
                            tint = GoldPrimary
                        )
                        Text(
                            text = "মোট ডেমো ব্যালেন্স",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "ভার্চুয়াল USD",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = balanceUsd.formatUsd(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary
                )
                Text(
                    text = "আনুমানিক সমমূল্য: ${(balanceUsd * PackPackRepository.BDT_PER_USD).formatBdt()} (ডেমো রেট ৳১২০/$১)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMiniBox(
                        label = "মোট ডিপোজিট",
                        value = (profile?.totalDepositedUsd ?: 0.0).formatUsd(),
                        accent = BullishGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniBox(
                        label = "মোট উইথড্র",
                        value = (profile?.totalWithdrawnUsd ?: 0.0).formatUsd(),
                        accent = BearishRed,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = onOpenDemoRefill,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = GoldDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("wallet_demo_refill_button")
                ) {
                    Text(
                        text = "$10 - $1000 ফ্রি ডেমো ডলার সেট করুন",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Configurable bKash & Nagad Number + Mode Setup Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NavySurface)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "পেমেন্ট সেটিংস",
                        tint = GoldPrimary
                    )
                    Column {
                        Text(
                            text = "বিকাশ ও নগদ নাম্বার সেটিংস",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "যেকোনো সময় নাম্বার এবং সেন্ড মানি / ক্যাশ আউট সেট করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                SavedGatewayRow(
                    title = "বিকাশ (bKash)",
                    number = savedBkashNumber,
                    mode = savedBkashMode,
                    accent = BkashPink,
                    container = BkashPinkContainer,
                    onCopy = {
                        clipboard.setText(AnnotatedString(savedBkashNumber))
                        onShowMessage("বিকাশ নাম্বার $savedBkashNumber কপি হয়েছে")
                    },
                    onEdit = { editingGateway = PaymentMethod.BKASH },
                    modifier = Modifier.testTag("edit_bkash_settings_row")
                )

                SavedGatewayRow(
                    title = "নগদ (Nagad)",
                    number = savedNagadNumber,
                    mode = savedNagadMode,
                    accent = NagadOrange,
                    container = NagadOrangeContainer,
                    onCopy = {
                        clipboard.setText(AnnotatedString(savedNagadNumber))
                        onShowMessage("নগদ নাম্বার $savedNagadNumber কপি হয়েছে")
                    },
                    onEdit = { editingGateway = PaymentMethod.NAGAD },
                    modifier = Modifier.testTag("edit_nagad_settings_row")
                )
            }

            // Deposit / Withdraw Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavySurface)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SegmentTabButton(
                    title = "ডিপোজিট (Deposit)",
                    icon = Icons.Rounded.ArrowCircleDown,
                    selected = isDepositTab,
                    accent = BullishGreen,
                    onClick = { isDepositTab = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_deposit")
                )
                SegmentTabButton(
                    title = "উইথড্র (Withdraw)",
                    icon = Icons.Rounded.ArrowCircleUp,
                    selected = !isDepositTab,
                    accent = GoldPrimary,
                    onClick = { isDepositTab = false },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_withdraw")
                )
            }

            // Payment Method Selection & Send Money / Cash Out Selector
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NavySurface)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isDepositTab) "পেমেন্ট মাধ্যম বেছে নিন (সিমুলেশন)" else "উইথড্র মাধ্যম বেছে নিন (সিমুলেশন)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GatewayCard(
                        title = "বিকাশ (bKash)",
                        subtitle = if (savedBkashMode == "CASH_OUT") "ক্যাশ আউট • $savedBkashNumber" else "সেন্ড মানি • $savedBkashNumber",
                        selected = selectedMethod == PaymentMethod.BKASH,
                        accent = BkashPink,
                        container = BkashPinkContainer,
                        onClick = { selectedMethod = PaymentMethod.BKASH },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gateway_bkash")
                    )
                    GatewayCard(
                        title = "নগদ (Nagad)",
                        subtitle = if (savedNagadMode == "CASH_OUT") "ক্যাশ আউট • $savedNagadNumber" else "সেন্ড মানি • $savedNagadNumber",
                        selected = selectedMethod == PaymentMethod.NAGAD,
                        accent = NagadOrange,
                        container = NagadOrangeContainer,
                        onClick = { selectedMethod = PaymentMethod.NAGAD },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gateway_nagad")
                    )
                }

                // Transfer Mode Switcher: Send Money vs Cash Out
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "লেনদেনের ধরন সেট করুন",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val gatewayAccent = if (selectedMethod == PaymentMethod.BKASH) BkashPink else NagadOrange
                        TransferModeChip(
                            title = "সেন্ড মানি (Send Money)",
                            selected = transferMode == "SEND_MONEY",
                            accent = gatewayAccent,
                            onClick = { transferMode = "SEND_MONEY" },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_send_money")
                        )
                        TransferModeChip(
                            title = "ক্যাশ আউট (Cash Out)",
                            selected = transferMode == "CASH_OUT",
                            accent = gatewayAccent,
                            onClick = { transferMode = "CASH_OUT" },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_cash_out")
                        )
                    }
                }

                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { if (it.length <= 11 && it.all(Char::isDigit)) phoneInput = it },
                    label = {
                        Text(
                            if (isDepositTab) {
                                "${selectedMethod.nameBn} ${if (transferMode == "CASH_OUT") "এজেন্ট/ক্যাশ আউট" else "সেন্ড মানি"} নম্বর"
                            } else {
                                "আপনার ${selectedMethod.nameBn} রিসিভার নম্বর"
                            }
                        )
                    },
                    placeholder = { Text("017XXXXXXXX") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    trailingIcon = {
                        IconButton(onClick = { editingGateway = selectedMethod }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "নাম্বার পরিবর্তন",
                                tint = GoldPrimary
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (selectedMethod == PaymentMethod.BKASH) BkashPink else NagadOrange,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wallet_phone_input")
                )

                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { if (it.length <= 5) amountInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("পরিমাণ ($10 - $1000 ডেমো ডলার)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = {
                        val modeDesc = if (transferMode == "CASH_OUT") "ক্যাশ আউট" else "সেন্ড মানি"
                        Text(
                            text = "সমমূল্য: ${bdtApprox.formatBdt()} ($modeDesc ডেমো)",
                            color = TextSecondary
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wallet_amount_input")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(10, 50, 100, 250, 500, 1000).forEach { preset ->
                        FilterChip(
                            selected = parsedAmount.toInt() == preset,
                            onClick = { amountInput = preset.toString() },
                            label = { Text("$$preset") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldPrimary
                            )
                        )
                    }
                }

                val buttonColor = if (selectedMethod == PaymentMethod.BKASH) BkashPink else NagadOrange
                val modeNameBn = if (transferMode == "CASH_OUT") "ক্যাশ আউট" else "সেন্ড মানি"
                Button(
                    onClick = {
                        simulatedPin = ""
                        showPinDialog = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_wallet_action_button")
                ) {
                    Text(
                        text = if (isDepositTab) {
                            "${selectedMethod.nameBn} ($modeNameBn) ডিপোজিট করুন"
                        } else {
                            "${selectedMethod.nameBn} ($modeNameBn) উইথড্র করুন"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                lastReceiptTrx?.let { trx ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(NavySurfaceElevated)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "সফল রসিদ",
                            tint = BullishGreen
                        )
                        Text(
                            text = "সর্বশেষ ডেমো লেনদেন সফল! TRX ID: $trx",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BullishGreen
                        )
                    }
                }
            }

            // Legal & Fair Play Disclaimer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GoldContainer.copy(alpha = 0.7f))
                    .border(1.dp, GoldPrimary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = "বৈধ ডেমো নীতিমালা",
                    tint = GoldPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "নিরাপদ ও বৈধ ডেমো ওয়ালেট: এখানে প্রদর্শিত বিকাশ ও নগদ ডিপোজিট/উইথড্র এবং নাম্বার সেটিংস শুধুমাত্র প্র্যাকটিস সিমুলেশন। কোনো আসল টাকা কাটা বা পাঠানো হয় না।",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldPrimary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    // Edit bKash / Nagad Number & Transfer Mode Dialog
    editingGateway?.let { gateway ->
        val currentNum = if (gateway == PaymentMethod.BKASH) savedBkashNumber else savedNagadNumber
        val currentMode = if (gateway == PaymentMethod.BKASH) savedBkashMode else savedNagadMode
        PaymentSettingsDialog(
            method = gateway,
            initialNumber = currentNum,
            initialMode = currentMode,
            onSave = { newNum, newMode ->
                onUpdatePaymentSettings(gateway, newNum, newMode) {
                    editingGateway = null
                }
            },
            onDismiss = { editingGateway = null }
        )
    }

    if (showPinDialog) {
        val modeLabel = if (transferMode == "CASH_OUT") "ক্যাশ আউট" else "সেন্ড মানি"
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = NavySurface,
            title = {
                Text(
                    text = "${selectedMethod.nameBn} ($modeLabel) ডেমো যাচাই",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "পরিমাণ: ${parsedAmount.formatUsd()} (${bdtApprox.formatBdt()})\nধরন: $modeLabel\nনম্বর: $phoneInput",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "সতর্কতা: এটি ডেমো সিমুলেশন — কখনোই আসল বিকাশ/নগদ পিন দেবেন না। পরীক্ষার জন্য যেকোনো ৪-৫ সংখ্যা (যেমন 12345) লিখুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldPrimary
                    )
                    OutlinedTextField(
                        value = simulatedPin,
                        onValueChange = { if (it.length <= 5 && it.all(Char::isDigit)) simulatedPin = it },
                        label = { Text("ডেমো পিন (৪-৫ সংখ্যা)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("simulated_pin_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (simulatedPin.length >= 4) {
                            showPinDialog = false
                            if (isDepositTab) {
                                onDepositDemo(selectedMethod, parsedAmount, phoneInput, transferMode) { trx ->
                                    lastReceiptTrx = trx
                                }
                            } else {
                                onWithdrawDemo(selectedMethod, parsedAmount, phoneInput, transferMode) { trx ->
                                    lastReceiptTrx = trx
                                }
                            }
                        }
                    },
                    enabled = simulatedPin.length >= 4,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedMethod == PaymentMethod.BKASH) BkashPink else NagadOrange,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_pin_button")
                ) {
                    Text("নিশ্চিত করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("বাতিল", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SavedGatewayRow(
    title: String,
    number: String,
    mode: String,
    accent: Color,
    container: Color,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val modeLabel = if (mode == "CASH_OUT") "ক্যাশ আউট" else "সেন্ড মানি"
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NavySurfaceElevated)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Surface(
                    color = container,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = modeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = number,
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "$title নাম্বার কপি",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            OutlinedButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "$title পরিবর্তন",
                    tint = GoldPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("পরিবর্তন", color = GoldPrimary, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun PaymentSettingsDialog(
    method: PaymentMethod,
    initialNumber: String,
    initialMode: String,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var number by remember { mutableStateOf(initialNumber) }
    var mode by remember { mutableStateOf(initialMode) }
    val accent = if (method == PaymentMethod.BKASH) BkashPink else NagadOrange

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurface,
        title = {
            Text(
                text = "${method.nameBn} সেটিংস পরিবর্তন",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = number,
                    onValueChange = { if (it.length <= 11 && it.all(Char::isDigit)) number = it },
                    label = { Text("নতুন ${method.nameBn} নাম্বার (১১ সংখ্যা)") },
                    placeholder = { Text("017XXXXXXXX") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_phone_input")
                )

                Text(
                    text = "ডিফল্ট লেনদেনের ধরন:",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TransferModeChip(
                        title = "সেন্ড মানি",
                        selected = mode == "SEND_MONEY",
                        accent = accent,
                        onClick = { mode = "SEND_MONEY" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_mode_send_money")
                    )
                    TransferModeChip(
                        title = "ক্যাশ আউট",
                        selected = mode == "CASH_OUT",
                        accent = accent,
                        onClick = { mode = "CASH_OUT" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_mode_cash_out")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(number, mode) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("save_gateway_settings_button")
            ) {
                Text("সেভ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun TransferModeChip(
    title: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else NavySurfaceElevated,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else OutlineSubtle,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else TextSecondary
            )
        }
    }
}

@Composable
private fun StatMiniBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(NavySurface)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            color = accent
        )
    }
}

@Composable
private fun SegmentTabButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) NavySurfaceElevated else Color.Transparent,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) accent else TextMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) TextPrimary else TextMuted
            )
        }
    }
}

@Composable
private fun GatewayCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) container else NavySurfaceElevated)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else OutlineSubtle,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else TextPrimary
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) accent else TextMuted
        )
    }
}
