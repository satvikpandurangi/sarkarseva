package com.sarkarseva.app.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarkarseva.app.ui.theme.SevaColors

fun openExternalUrl(context: Context, rawUrl: String) {
    val cleanUrl = rawUrl.trim()
    if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
        Toast.makeText(context, "Invalid link URL", Toast.LENGTH_SHORT).show()
        return
    }
    val uri = Uri.parse(cleanUrl)
    runCatching {
        val customTabs = CustomTabsIntent.Builder().setShowTitle(true).build()
        customTabs.launchUrl(context, uri)
    }.onFailure {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "No browser app found to open link", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(999.dp),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun VerdictBadge(status: String, modifier: Modifier = Modifier) {
    val (label, bg, fg) = when (status) {
        "all_checked_conditions_met" -> Triple("Conditions Met", SevaColors.EmeraldSoft, SevaColors.Emerald)
        "needs_information" -> Triple("Needs Verification", SevaColors.AmberSoft, SevaColors.Amber)
        "not_eligible" -> Triple("Not Eligible", SevaColors.CrimsonSoft, SevaColors.Crimson)
        else -> Triple("Manual Review", SevaColors.SlateSoft, SevaColors.Slate)
    }
    StatusPill(text = label, containerColor = bg, contentColor = fg, modifier = modifier)
}

@Composable
fun SaveIconButton(
    saved: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onToggle, modifier = modifier) {
        Icon(
            imageVector = if (saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
            contentDescription = if (saved) "Remove bookmark" else "Save scheme",
            tint = if (saved) SevaColors.Primary else SevaColors.MutedInk,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfficialLinksRow(
    schemeUrl: String?,
    portalUrls: List<String>,
    schemeButtonLabel: String,
    portalButtonLabel: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val portals = portalUrls.distinct().filter { it.isNotBlank() }
    if (schemeUrl.isNullOrBlank() && portals.isEmpty()) return

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!schemeUrl.isNullOrBlank()) {
            OutlinedButton(
                onClick = { openExternalUrl(context, schemeUrl) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                border = BorderStroke(1.dp, SevaColors.Primary),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = SevaColors.Primary,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = schemeButtonLabel,
                    fontSize = 12.sp,
                    color = SevaColors.Primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        portals.forEachIndexed { index, portal ->
            Button(
                onClick = { openExternalUrl(context, portal) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SevaColors.Emerald,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Public,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(6.dp))
                val label = if (portals.size > 1) "$portalButtonLabel ${index + 1}" else portalButtonLabel
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
fun ErrorRetryCard(
    message: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SevaColors.CrimsonSoft),
        border = BorderStroke(1.dp, SevaColors.Crimson.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = SevaColors.Crimson,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SevaColors.Crimson,
                )
            }
            OutlinedButton(
                onClick = onRetry,
                border = BorderStroke(1.dp, SevaColors.Crimson),
            ) {
                Text(retryLabel, color = SevaColors.Crimson)
            }
        }
    }
}

@Composable
fun DisclaimerCard(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SevaColors.SurfaceMuted,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SevaColors.Line),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = SevaColors.MutedInk,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
        }
    }
}

@Composable
fun BrandMarkBox(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(34.dp)
            .background(SevaColors.Ink, RoundedCornerShape(9.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "S",
            color = SevaColors.Accent,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
        )
    }
}
