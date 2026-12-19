package com.example.ui.bible

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Share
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.components.NeumorphicBottomSheet
import com.example.core.components.NeumorphicButton
import com.example.core.components.NeumorphicButtonStyle
import com.example.core.designsystem.OriaTheme
import com.example.core.designsystem.OriaTypographyTokens
import com.example.domain.share.ScriptureShareHelper
import com.example.domain.share.ShareCardStyle

@Composable
fun ShareCardSheet(
    quote: String,
    reference: String,
    translationCode: String,
    onDismiss: () -> Unit,
    onCopyReference: () -> Unit
) {
    val context = LocalContext.current
    val tokens = OriaTheme.tokens
    val colors = tokens.colors
    var style by remember { mutableStateOf(ShareCardStyle.IVORY) }

    NeumorphicBottomSheet(
        onDismissRequest = onDismiss,
        title = "Share Scripture Card",
        subtitle = "1080×1350 PNG rendered offline"
    ) {
        // Live Card Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(tokens.radius.xl))
                .background(
                    Brush.linearGradient(
                        listOf(Color(style.bgTop), Color(style.bgBottom))
                    )
                )
                .border(1.5.dp, Color(style.accentColor).copy(alpha = 0.45f), RoundedCornerShape(tokens.radius.xl))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "ORIA",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 4.sp, fontWeight = FontWeight.Bold),
                    color = Color(style.accentColor)
                )
                Box(modifier = Modifier.width(34.dp).height(1.dp).background(Color(style.accentColor).copy(alpha = 0.6f)))
                Text(
                    text = "“$quote”",
                    style = OriaTypographyTokens.scriptureBody.copy(
                        fontSize = 15.5.sp,
                        lineHeight = 24.sp
                    ),
                    color = Color(style.textColor),
                    textAlign = TextAlign.Center
                )
                Box(modifier = Modifier.width(28.dp).height(1.dp).background(Color(style.accentColor).copy(alpha = 0.6f)))
                Text(
                    text = reference,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(style.accentColor)
                )
                Text(
                    text = translationCode,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(style.subtleColor)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShareCardStyle.entries.forEach { st ->
                val selected = style == st
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(tokens.radius.md))
                        .background(Color(st.bgTop))
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) colors.primaryAccent else colors.divider,
                            shape = RoundedCornerShape(tokens.radius.md)
                        )
                        .clickable(role = Role.RadioButton) { style = st },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = st.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(st.textColor)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        NeumorphicButton(
            text = "Share Image Card",
            onClick = {
                ScriptureShareHelper.renderAndShareImageCard(
                    context = context,
                    quote = quote,
                    reference = reference,
                    translationCode = translationCode,
                    style = style
                )
                onDismiss()
            },
            leadingIcon = Icons.Outlined.Image,
            style = NeumorphicButtonStyle.PRIMARY,
            modifier = Modifier.fillMaxWidth(),
            testTag = "share_image_card_btn"
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeumorphicButton(
                text = "Share Text",
                onClick = {
                    ScriptureShareHelper.sharePlainText(context, "\"$quote\" — $reference ($translationCode)")
                    onDismiss()
                },
                leadingIcon = Icons.Outlined.Share,
                style = NeumorphicButtonStyle.SECONDARY,
                modifier = Modifier.weight(1f)
            )
            NeumorphicButton(
                text = "Copy Ref",
                onClick = {
                    onCopyReference()
                    onDismiss()
                },
                leadingIcon = Icons.Outlined.ContentCopy,
                style = NeumorphicButtonStyle.SECONDARY,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
