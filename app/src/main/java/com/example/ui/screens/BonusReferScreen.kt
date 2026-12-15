package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.WalletProfileEntity
import com.example.domain.currentMonthKeyAndNameBn
import com.example.domain.formatUsd
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.BullishGreenContainer
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BonusReferScreen(
    profile: WalletProfileEntity?,
    onClaimMonthlyBonus: () -> Unit,
    onApplyReferralCode: (String, () -> Unit) -> Unit,
    onSimulateReferralPartner: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val (currentMonthKey, currentMonthNameBn) = remember { currentMonthKeyAndNameBn() }

    val referralCode = profile?.referralCode ?: "PACK2026"
    val totalRounds = (profile?.winsCount ?: 0) + (profile?.lossesCount ?: 0) + (profile?.drawsCount ?: 0)
    val bonusTierUsd = when {
        totalRounds >= 20 -> 250.0
        totalRounds >= 5 -> 120.0
        else -> 50.0
    }
    val bonusTierName = when {
        totalRounds >= 20 -> "গোল্ড টিয়ার"
        totalRounds >= 5 -> "সিলভার টিয়ার"
        else -> "বেসিক টিয়ার"
    }
    val isBonusClaimedThisMonth = profile?.lastBonusMonth == currentMonthKey

    var friendCodeInput by remember { mutableStateOf("") }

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
            // Hero Banner using generated illustration
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gold_market_hero),
                    contentDescription = "বাংলা কটেক্স গোল্ড মার্কেট এবং বোনাস ব্যানার",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ObsidianBg.copy(alpha = 0.92f),
                                    ObsidianBg.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(18.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = GoldContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "বাংলা কটেক্স রিওয়ার্ডস",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "মাসিক ডলার বোনাস ও\nরেফারেল কমিশন",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "প্রতি মাসে বোনাস এবং বন্ধুকে রেফার করে ১০% কমিশন",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Monthly Dollar Bonus Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NavySurface)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "মাসিক বোনাস",
                            tint = GoldPrimary
                        )
                        Column {
                            Text(
                                text = "মাসিক ডলার বোনাস",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "$currentMonthNameBn • $bonusTierName",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "+${bonusTierUsd.formatUsd()}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Text(
                    text = "গেমে যত বেশি ক্যান্ডেল রাউন্ড খেলবেন, প্রতি মাসে বোনাস তত বাড়বে: বেসিক ($50), ৫+ রাউন্ডে সিলভার ($120), ২০+ রাউন্ডে গোল্ড ($250)।",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "মোট খেলা রাউন্ড: $totalRounds",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                    Text(
                        text = "মোট মাসিক বোনাস: ${(profile?.totalMonthlyBonusUsd ?: 0.0).formatUsd()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BullishGreen
                    )
                }

                Button(
                    onClick = onClaimMonthlyBonus,
                    enabled = !isBonusClaimedThisMonth,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = GoldDark,
                        disabledContainerColor = BullishGreenContainer,
                        disabledContentColor = BullishGreen
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("claim_monthly_bonus_button")
                ) {
                    if (isBonusClaimedThisMonth) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "সংগৃহীত",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("$currentMonthNameBn বোনাস সংগৃহীত হয়েছে")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = "বোনাস সংগ্রহ",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${bonusTierUsd.formatUsd()} মাসিক বোনাস সংগ্রহ করুন")
                    }
                }
            }

            // Referral & Commission Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NavySurface)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GroupAdd,
                        contentDescription = "রেফারেল কমিশন",
                        tint = BullishGreen
                    )
                    Column {
                        Text(
                            text = "রেফার করে কমিশন পান (১০%)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "আপনার কোড ব্যবহার করলে বন্ধু পাবে $25 এবং আপনি পাবেন কমিশন",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(NavySurfaceElevated)
                        .border(1.dp, GoldPrimary.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "আপনার রেফারেল কোড",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = referralCode,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineSmall,
                            color = GoldPrimary
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(referralCode))
                                onShowMessage("রেফারেল কোড $referralCode কপি করা হয়েছে")
                            },
                            modifier = Modifier.testTag("copy_referral_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "কপি",
                                modifier = Modifier.size(16.dp),
                                tint = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("কপি", color = TextPrimary)
                        }

                        Button(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "বাংলা কটেক্স ক্যান্ডেল গেমে যোগ দিন! আমার রেফারেল কোড $referralCode ব্যবহার করলে সাথে সাথে $25 ডেমো বোনাস পাবেন।"
                                    )
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "রেফারেল কোড শেয়ার করুন"))
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BullishGreen,
                                contentColor = Color(0xFF042213)
                            ),
                            modifier = Modifier.testTag("share_referral_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "শেয়ার",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("শেয়ার")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = NavySurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "মোট রেফার বন্ধু",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(
                                text = "${profile?.referredCount ?: 0} জন",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                    Surface(
                        color = NavySurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "মোট কমিশন আয়",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(
                                text = (profile?.totalReferralCommissionUsd ?: 0.0).formatUsd(),
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BullishGreen
                            )
                        }
                    }
                }

                // Apply friend's code
                if (profile?.appliedReferralCode.isNullOrBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = friendCodeInput,
                            onValueChange = { friendCodeInput = it.uppercase().take(12) },
                            label = { Text("বন্ধুর রেফার কোড লিখুন") },
                            placeholder = { Text("যেমন PACK1234") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = OutlineSubtle,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("apply_referral_input")
                        )
                        Button(
                            onClick = {
                                onApplyReferralCode(friendCodeInput) { friendCodeInput = "" }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = GoldDark
                            ),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("apply_referral_submit")
                        ) {
                            Text("প্রয়োগ")
                        }
                    }
                } else {
                    Text(
                        text = "ব্যবহৃত রেফারেল কোড: ${profile.appliedReferralCode} (+$25 সংগৃহীত)",
                        style = MaterialTheme.typography.bodySmall,
                        color = BullishGreen
                    )
                }

                OutlinedButton(
                    onClick = onSimulateReferralPartner,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("simulate_referral_commission_button")
                ) {
                    Text(
                        text = "ডেমো রেফারেল কমিশন (+$15) যোগ করে দেখুন",
                        color = GoldPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
