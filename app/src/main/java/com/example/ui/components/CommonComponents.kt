package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.formatUsd
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun PackPackTopBar(
    balanceUsd: Double,
    onDemoRefillClick: () -> Unit,
    onGuideClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GoldContainer)
                    .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoGraph,
                    contentDescription = "বাংলা কটেক্স লোগো",
                    tint = GoldPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = "বাংলা কটেক্স",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "ডেমো ক্যান্ডেল গেম",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldPrimary
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = NavySurfaceElevated,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(14.dp))
                    .clickable(onClick = onDemoRefillClick)
                    .minimumInteractiveComponentSize()
                    .testTag("top_balance_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = "ডেমো ব্যালেন্স",
                        tint = BullishGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = balanceUsd.formatUsd(),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    Icon(
                        imageVector = Icons.Rounded.AddCircleOutline,
                        contentDescription = "ডেমো ডলার রিফিল",
                        tint = GoldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            IconButton(
                onClick = onGuideClick,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(NavySurfaceElevated)
                    .testTag("learning_guide_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "খেলা ও শেখার নিয়ম",
                    tint = TextSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DemoRefillDialog(
    currentBalanceUsd: Double,
    onConfirmAmount: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    val initial = currentBalanceUsd.coerceIn(10.0, 1000.0).toFloat()
    var sliderValue by remember { mutableFloatStateOf(if (initial < 10f) 100f else initial) }
    val presets = listOf(10, 50, 100, 250, 500, 1000)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = "ডেমো ডলার সেট করুন ($10 - $1000)",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "নতুনরা ১০ থেকে ১০০০ ফেক ডলার নিয়ে ক্যান্ডেল আপ-ডাউন প্র্যাকটিস ও শিখতে পারবেন।",
                    style = MaterialTheme.typography.bodyMedium
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NavySurfaceElevated)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = sliderValue.roundToInt().toDouble().formatUsd(),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.headlineMedium,
                        color = GoldPrimary
                    )
                }
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = 10f..1000f,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldPrimary,
                        activeTrackColor = GoldPrimary
                    ),
                    modifier = Modifier.testTag("demo_refill_slider")
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { amount ->
                        val selected = sliderValue.roundToInt() == amount
                        FilterChip(
                            selected = selected,
                            onClick = { sliderValue = amount.toFloat() },
                            label = { Text("$$amount") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldPrimary
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmAmount(sliderValue.roundToInt().toDouble())
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = GoldDark
                ),
                modifier = Modifier.testTag("confirm_demo_refill_button")
            ) {
                Text("সেট করুন")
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
fun LearningGuideDialog(onDismiss: () -> Unit) {
    var showInstallGuideTab by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (showInstallGuideTab) Icons.Rounded.InstallMobile else Icons.Rounded.VerifiedUser,
                    contentDescription = "বাংলা কটেক্স নির্দেশিকা",
                    tint = BullishGreen
                )
                Text(
                    text = if (showInstallGuideTab) "ফোনে APK ও Play Store গাইড" else "বাংলা কটেক্স — শেখার ও খেলার নিয়ম",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !showInstallGuideTab,
                        onClick = { showInstallGuideTab = false },
                        label = { Text("খেলার নিয়ম") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = GoldPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("guide_tab_rules")
                    )
                    FilterChip(
                        selected = showInstallGuideTab,
                        onClick = { showInstallGuideTab = true },
                        label = { Text("APK ও ইনস্টল") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = GoldPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("guide_tab_install")
                    )
                }

                if (!showInstallGuideTab) {
                    Text(
                        text = "১. ক্যান্ডেলস্টিক খেলা: স্বর্ণ, রুপা, অয়েল বা শেয়ার সূচকের সিমুলেটেড দাম উপরে (সবুজ) নাকি নিচে (লাল) যাবে তা অনুমান করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "২. ১০-১০০০ ফেক ডলার ডেমো: প্র্যাকটিসের জন্য যেকোনো সময় ১০ থেকে ১০০০ ভার্চুয়াল ডলার সেট করতে পারবেন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "৩. বিকাশ ও নগদ সিমুলেশন: ওয়ালেট ট্যাবে নিজের নাম্বার ও সেন্ড মানি/ক্যাশ আউট সেট করে ডেমো ডিপোজিট ও উইথড্র অনুশীলন করা যায়।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "৪. রেফার ও মাসিক বোনাস: বন্ধুকে রেফার কোড দিয়ে ১০% ডেমো কমিশন এবং প্রতি মাসে লয়্যালটি বোনাস সংগ্রহ করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "বৈধতা নোটিশ: এটি সম্পূর্ণ শিক্ষামূলক ও বিনোদনমূলক ডেমো গেম। এতে কোনো আসল টাকা লেনদেন বা আসল আর্থিক ঝুঁকি নেই।",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else {
                    Text(
                        text = "১. সরাসরি GitHub দিয়ে APK (ফোনে বা পিসিতে):",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldPrimary
                    )
                    Text(
                        text = "AI Studio-র উপরের ডানদিকে GitHub আইকনে ক্লিক করে প্রজেক্টটি GitHub-এ Push করুন। প্রজেক্টের ভেতরে স্বয়ংক্রিয় Build APK ওয়ার্কফ্লো যোগ করা আছে—GitHub Actions ট্যাব থেকে কয়েক মিনিটেই BanglaCortex-debug.apk ডাউনলোড করতে পারবেন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "২. ZIP ডাউনলোড ও Android Studio:",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldPrimary
                    )
                    Text(
                        text = "এক্সপোর্ট/ডাউনলোড মেনু থেকে প্রজেক্টের ZIP নামিয়ে কম্পিউটারে Android Studio-তে খুলুন এবং Build > Build APK(s) দিয়ে .apk অথবা Generate Signed App Bundle দিয়ে Play Store-এর জন্য .aab তৈরি করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Surface(
                        color = NavySurfaceElevated,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "ফোনে APK ইনস্টল: ফাইলটিতে ট্যাপ করে 'Install unknown apps' অনুমতি চালু করলেই অন্য অ্যাপের মতো ইনস্টল হবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = BullishGreen,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = GoldDark
                )
            ) {
                Text("বুঝেছি")
            }
        }
    )
}
