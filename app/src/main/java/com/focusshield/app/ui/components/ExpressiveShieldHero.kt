package com.focusshield.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Hero Moment #1 — M3 Expressive Spatial Spring Shield Toggle.
 * Uses Expressive Fast Spatial spring (damping 0.6f, stiffness 800f) for shape & scale morphing
 * and Effects spring (damping 1.0f, zero overshoot) for color transitions.
 */
@Composable
fun ExpressiveShieldHero(
    isProtected: Boolean,
    isServiceActive: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    val containerColor by animateColorAsState(
        targetValue = if (isProtected && isServiceActive) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = spring(dampingRatio = 1.0f, stiffness = 1600f),
        label = "heroContainerColor"
    )

    val badgeColor by animateColorAsState(
        targetValue = if (isProtected && isServiceActive) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        animationSpec = spring(dampingRatio = 1.0f, stiffness = 1600f),
        label = "heroBadgeColor"
    )

    val badgeCorner by animateDpAsState(
        targetValue = if (isProtected) 28.dp else 16.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 800f),
        label = "heroShapeMorph"
    )

    val badgeScale by animateFloatAsState(
        targetValue = if (isProtected) 1.04f else 0.96f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 800f),
        label = "heroScale"
    )

    val badgeRotation by animateFloatAsState(
        targetValue = if (isProtected) 0f else -10f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 380f),
        label = "heroRotation"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggle()
                }
                .padding(22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = if (isProtected && isServiceActive) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    }
                ) {
                    Text(
                        text = when {
                            !isServiceActive -> "অ্যাক্সেসিবিলিটি চালু করুন"
                            isProtected -> "সুরক্ষা চালু আছে"
                            else -> "সুরক্ষা সাময়িক বন্ধ"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isProtected && isServiceActive) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isProtected) "রিলস-মুক্ত ফোকাস" else "ফোকাস শিল্ড বিরতিতে",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (isProtected) {
                        "YouTube, Instagram, Facebook ও TikTok-এর শর্ট ভিডিও অটো-ব্লক হবে।"
                    } else {
                        "ট্যাপ করে পুনরায় রিলস ব্লকার চালু করুন।"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .size(76.dp)
                    .scale(badgeScale)
                    .rotate(badgeRotation)
                    .clip(RoundedCornerShape(badgeCorner))
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isProtected) Icons.Rounded.Shield else Icons.Rounded.PauseCircle,
                    contentDescription = "সুরক্ষা টগল",
                    tint = if (isProtected && isServiceActive) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    },
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}
