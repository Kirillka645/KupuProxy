package com.kupuproxy.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kupuproxy.app.ProxyWithPing
import com.kupuproxy.app.R
import com.kupuproxy.app.ui.theme.LocalStatusColors
import com.kupuproxy.shared.design.KupuIconSize
import com.kupuproxy.shared.design.KupuMotion
import com.kupuproxy.shared.domain.check.LinkQuality
import com.kupuproxy.shared.domain.model.ProxyProtocol

/** Цвет индикатора задержки. */
@Composable
fun qualityColor(quality: LinkQuality): Color {
    val status = LocalStatusColors.current
    return when (quality) {
        LinkQuality.EXCELLENT -> status.excellent
        LinkQuality.GOOD -> status.good
        LinkQuality.FAIR -> status.fair
        LinkQuality.POOR -> status.poor
        LinkQuality.UNKNOWN -> status.offline
    }
}

/** Названия протоколов одинаковы во всех локалях. */
fun protocolLabel(protocol: ProxyProtocol): String =
    when (protocol) {
        ProxyProtocol.MTPROTO -> "MTProto"
        ProxyProtocol.SOCKS5 -> "SOCKS5"
        ProxyProtocol.HTTP -> "HTTP"
        ProxyProtocol.WEB -> "WEB"
    }

/**
 * Индикатор состояния: точка с плавной сменой цвета и масштаба.
 * Раньше статус передавался только порядком в списке и зелёной «галочкой».
 */
@Composable
fun StatusDot(quality: LinkQuality, modifier: Modifier = Modifier, size: Int = 10) {
    val target = qualityColor(quality)
    val color by
        animateColorAsState(
            targetValue = target,
            animationSpec = tween(KupuMotion.stateFastMs),
            label = "statusDotColor",
        )
    val scale by
        animateFloatAsState(
            targetValue = if (quality == LinkQuality.UNKNOWN) 0.7f else 1f,
            animationSpec =
                spring(
                    dampingRatio = KupuMotion.springDampingRatio,
                    stiffness = KupuMotion.springStiffness,
                ),
            label = "statusDotScale",
        )
    Box(
        modifier
            .size(size.dp)
            .scale(scale)
            .background(color, CircleShape),
    )
}

/** Компактная плашка протокола — рядом с задержкой видно, чем именно является прокси. */
@Composable
fun ProtocolBadge(protocol: ProxyProtocol, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Text(
        text = protocolLabel(protocol),
        style = MaterialTheme.typography.labelSmall,
        color = scheme.onPrimaryContainer,
        modifier =
            modifier
                .background(scheme.primaryContainer, MaterialTheme.shapes.small)
                .padding(horizontal = 9.dp, vertical = 4.dp),
    )
}

@Composable
fun ProxyResultCard(
    proxy: ProxyWithPing,
    favorite: Boolean,
    onConnect: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCopy: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val quality = LinkQuality.of(proxy.pingMs)
    val fallback = stringResource(R.string.proxy_fallback_name)
    val endpoint = remember(proxy.url, fallback) { proxyEndpoint(proxy.url, fallback) }
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onConnect,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                endpoint,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            ProtocolBadge(proxy.protocol)
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusDot(quality)
            Spacer(Modifier.size(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    buildString {
                        if (proxy.pingMs > 0) {
                            append(stringResource(R.string.ping_format, proxy.pingMs))
                            if (proxy.jitterMs > 0) {
                                append(stringResource(R.string.jitter_format, proxy.jitterMs))
                            }
                        } else {
                            append(stringResource(R.string.proxy_saved))
                        }
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                )
                if (proxy.profileLabel.isNotBlank()) {
                    Text(proxy.profileLabel, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
            }

            if (onCopy != null) {
                IconButton(onClick = onCopy) {
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = stringResource(R.string.copy),
                    )
                }
            }

            // Звезда переключается пружиной — смена избранного заметна без задержки.
            val starScale by
                animateFloatAsState(
                    targetValue = if (favorite) 1.15f else 1f,
                    animationSpec =
                        spring(
                            dampingRatio = KupuMotion.springDampingRatio,
                            stiffness = KupuMotion.springStiffness,
                        ),
                    label = "favoriteStar",
                )
            IconToggleButton(checked = favorite, onCheckedChange = { onToggleFavorite() }) {
                Icon(
                    if (favorite) Icons.Default.Star else Icons.Outlined.StarOutline,
                    contentDescription = stringResource(R.string.favorite),
                    tint =
                        if (favorite) colors.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.scale(starScale),
                )
            }

            FilledTonalIconButton(onClick = onConnect) {
                Icon(
                    Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = stringResource(R.string.connect),
                    modifier = Modifier.size(KupuIconSize.large),
                )
            }
        }
    }
}

internal fun proxyEndpoint(url: String, fallback: String): String = runCatching {
    val uri = android.net.Uri.parse(url)
    val server = uri.getQueryParameter("server")?.takeIf { it.isNotBlank() }
    val host = server ?: uri.host?.takeUnless { it == "t.me" || it == "proxy" } ?: return fallback
    val port = if (server != null) uri.getQueryParameter("port")?.toIntOrNull() else uri.port
    val address = if (':' in host && !host.startsWith('[')) "[$host]" else host
    if (port != null && port in 1..65535) "$address:$port" else address
}.getOrDefault(fallback)
