package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AppIconGlyph
import com.example.data.model.PureApp
import com.example.data.model.VerificationBadge
import com.example.ui.theme.PureStoreExtras
import java.util.Locale

fun iconForGlyph(glyph: AppIconGlyph): ImageVector = when (glyph) {
    AppIconGlyph.NOTEBOOK -> Icons.AutoMirrored.Filled.MenuBook
    AppIconGlyph.LEAF -> Icons.Filled.Eco
    AppIconGlyph.GAMEPAD -> Icons.Filled.SportsEsports
    AppIconGlyph.BRUSH -> Icons.Filled.Brush
    AppIconGlyph.CLOUD -> Icons.Filled.Cloud
    AppIconGlyph.WALLET -> Icons.Filled.Wallet
    AppIconGlyph.MUSIC -> Icons.Filled.MusicNote
    AppIconGlyph.CAMERA -> Icons.Filled.CameraAlt
    AppIconGlyph.CALENDAR -> Icons.Filled.CalendarMonth
    AppIconGlyph.COMPASS -> Icons.Filled.Explore
    AppIconGlyph.TIMER -> Icons.Filled.Timer
    AppIconGlyph.RADIO -> Icons.Filled.Radio
    AppIconGlyph.BOOK -> Icons.Filled.MenuBook
    AppIconGlyph.GRID -> Icons.Filled.GridView
}

@Composable
fun AppIconTile(
    glyph: AppIconGlyph,
    tileColor: Color,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    cornerRadius: Dp = 14.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        tileColor,
                        tileColor.copy(alpha = 0.86f)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.16f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = iconForGlyph(glyph),
            contentDescription = contentDescription,
            tint = Color(0xFFFAF7F2),
            modifier = Modifier.size(size * 0.48f)
        )
    }
}

@Composable
fun VerificationBadgeChip(
    badge: VerificationBadge,
    modifier: Modifier = Modifier
) {
    val extras = PureStoreExtras.colors
    val isPending = badge == VerificationBadge.PENDING_AUDIT
    val bgColor = if (isPending) extras.ochreBg else extras.badgeBg
    val borderColor = if (isPending) extras.ochreBorder else extras.badgeBorder
    val textColor = if (isPending) extras.ochreText else extras.badgeText

    val icon = when (badge) {
        VerificationBadge.HUMAN_CODE -> Icons.Filled.Verified
        VerificationBadge.NO_GEN_AI_ASSETS -> Icons.Filled.Brush
        VerificationBadge.OPEN_SOURCE -> Icons.Filled.Code
        VerificationBadge.HAND_DRAWN -> Icons.Filled.Brush
        VerificationBadge.LIVE_RECORDED -> Icons.Filled.GraphicEq
        VerificationBadge.PENDING_AUDIT -> Icons.Filled.Schedule
    }

    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = badge.label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StarRatingPill(
    rating: Double,
    modifier: Modifier = Modifier
) {
    val extras = PureStoreExtras.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = "Rating",
            tint = extras.ochreText,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = String.format(Locale.US, "%.1f", rating),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PureAppCard(
    app: PureApp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showSubmittedTime: Boolean = false
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("app_card_${app.id}")
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, PureStoreExtras.colors.hairlineBorder),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                AppIconTile(
                    glyph = app.iconGlyph,
                    tileColor = app.iconTileColor,
                    contentDescription = "${app.name} icon",
                    size = 54.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (showSubmittedTime) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = app.submittedDateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = PureStoreExtras.colors.ochreText
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${app.developerName} · ${app.category.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = app.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                app.badges.forEach { badge ->
                    VerificationBadgeChip(badge = badge)
                }
            }
        }
    }
}

@Composable
fun EditorialEmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null,
    ctaTestTag: String = "empty_state_cta",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, PureStoreExtras.colors.hairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PureStoreExtras.colors.badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (ctaLabel != null && onCtaClick != null) {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onCtaClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag(ctaTestTag)
                ) {
                    Text(ctaLabel)
                }
            }
        }
    }
}

@Composable
fun EditorialIllustrationBanner(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 16f / 9f
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }

    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
    )
}

@Composable
fun NoAiPledgeDialog(
    onDismiss: () -> Unit,
    onReadManifesto: () -> Unit
) {
    val extras = PureStoreExtras.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(extras.badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        title = {
            Text(
                text = "The No-AI Pledge",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Every app listed on PureStore commits to four verifiable standards:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                PledgeLine("1. Code", "Written and architected by human engineers.")
                PledgeLine("2. Visuals", "No generative AI icons, illustrations, or sprites.")
                PledgeLine("3. Audio", "Live recorded, synthesized manually, or silent.")
                PledgeLine("4. Transparency", "Audited by volunteer editors & open to reports.")
            }
        },
        confirmButton = {
            Button(
                onClick = onReadManifesto,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("pledge_dialog_manifesto_button")
            ) {
                Text("Read Manifesto")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
private fun PledgeLine(label: String, detail: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
