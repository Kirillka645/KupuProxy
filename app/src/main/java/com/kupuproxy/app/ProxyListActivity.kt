package com.kupuproxy.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import com.kupuproxy.app.ui.components.StatusDot
import com.kupuproxy.app.ui.components.protocolLabel
import com.kupuproxy.shared.design.KupuMotion
import com.kupuproxy.shared.domain.check.LinkQuality
import com.kupuproxy.shared.domain.model.ProxyProtocol
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.kupuproxy.app.core.util.TelegramIntents
import com.kupuproxy.app.data.local.prefs.PromoPreferences
import com.kupuproxy.app.ui.components.ProxyResultCard
import com.kupuproxy.app.ui.components.channel.ChannelInviteDialog
import com.kupuproxy.app.ui.components.channel.EmptyStateWithChannel
import com.kupuproxy.app.ui.theme.KupuProxyTheme
import com.kupuproxy.app.ui.theme.kupuSafeScreen
import kotlinx.coroutines.launch

class ProxyListActivity : AppCompatActivity() {

    private lateinit var promoPreferences: PromoPreferences
    private var sourceName by mutableStateOf("")
    private var proxies by mutableStateOf<List<ProxyWithPing>>(emptyList())
private var maxPing by mutableIntStateOf(Int.MAX_VALUE)
private var filterMenu by mutableStateOf(false)
private var searchQuery by mutableStateOf("")
private var protocolFilter by mutableStateOf(ProxyProtocol.entries.toSet())
    private var showInvite by mutableStateOf(false)
    private var favoriteVersion by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        promoPreferences = PromoPreferences(this)
        sourceName =
            intent.getStringExtra(MainActivity.EXTRA_SOURCE_NAME)
                ?: getString(R.string.scan_default_source)
        proxies = readProxies()
        setContent { KupuProxyTheme { ProxyListScreen() } }
    }

    @Suppress("UNCHECKED_CAST")
    private fun readProxies(): List<ProxyWithPing> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(MainActivity.EXTRA_PROXIES, ArrayList::class.java)
                as? List<ProxyWithPing> ?: emptyList()
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(MainActivity.EXTRA_PROXIES) as? ArrayList<ProxyWithPing>
                ?: emptyList()
        }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun ProxyListScreen() {
        favoriteVersion
        // Поиск по хосту/ссылке и фильтр по протоколу поверх существующего фильтра по задержке.
        val search = searchQuery.trim()
        val filtered = androidx.compose.runtime.remember(proxies, search, maxPing, protocolFilter) {
            proxies
                .asSequence()
                .filter { maxPing == Int.MAX_VALUE || it.pingMs in 1..maxPing }
                .filter { it.protocol in protocolFilter }
                .filter { proxy ->
                    if (search.isEmpty()) {
                        true
                    } else {
                        proxy.url.contains(search, ignoreCase = true) ||
                            proxy.protocol.name.contains(search, ignoreCase = true) ||
                            proxyEndpointLabel(proxy.url).contains(search, ignoreCase = true)
                    }
                }
                .toList()
        }
        Scaffold(
            modifier = Modifier.kupuSafeScreen(),
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(sourceName, fontWeight = FontWeight.Bold)
                            Text(
                                listSubtitle(filtered),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = ::finish) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { shareList(filtered) }) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = stringResource(R.string.share),
                            )
                        }
                        IconButton(onClick = { copyAll(filtered) }) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = stringResource(R.string.copy),
                            )
                        }
                        IconButton(onClick = { filterMenu = true }) {
                            Icon(
                                Icons.Default.FilterAlt,
                                contentDescription = stringResource(R.string.filter),
                            )
                        }
                        DropdownMenu(
                            expanded = filterMenu,
                            onDismissRequest = { filterMenu = false },
                        ) {
                            filterOptions().forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.first) },
                                    onClick = {
                                        maxPing = option.second
                                        filterMenu = false
                                    },
                                )
                            }
                        }
                    },
                )
            },
            floatingActionButton = {
                if (filtered.isNotEmpty()) {
                    ExtendedFloatingActionButton(
                        onClick = { copyTop(filtered) },
                        icon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                        text = { Text(stringResource(R.string.copy_top10)) },
                    )
                }
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                AnimatedVisibility(
                    visible = true,
                    enter =
                        fadeIn(tween(KupuMotion.standardMs)) +
                            expandVertically(tween(KupuMotion.standardMs)),
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            placeholder = { Text(stringResource(R.string.list_search_hint)) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription =
                                                stringResource(R.string.clear_search),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (searchQuery.isNotEmpty() || maxPing != Int.MAX_VALUE || protocolFilter.size != ProxyProtocol.entries.size) {
                                androidx.compose.material3.TextButton(onClick = {
                                    searchQuery = ""
                                    maxPing = Int.MAX_VALUE
                                    protocolFilter = ProxyProtocol.entries.toSet()
                                }) { Text(stringResource(R.string.appearance_reset)) }
                            }
                            ProxyProtocol.entries.forEach { protocol ->
                                FilterChip(
                                    selected = protocol in protocolFilter,
                                    onClick = {
                                        val next =
                                            if (protocol in protocolFilter) {
                                                protocolFilter - protocol
                                            } else {
                                                protocolFilter + protocol
                                            }
                                        // Хотя бы один протокол должен остаться включённым.
                                        protocolFilter =
                                            next.ifEmpty { ProxyProtocol.entries.toSet() }
                                    },
                                    label = { Text(protocolLabel(protocol)) },
                                    leadingIcon = {
                                        StatusDot(
                                            quality =
                                                LinkQuality.of(
                                                    filtered
                                                        .firstOrNull { it.protocol == protocol }
                                                        ?.pingMs ?: -1,
                                                ),
                                            size = 8,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    Column(
                        Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        EmptyStateWithChannel(
                            onOpenChannel = {
                                TelegramIntents.openTelegramChannel(this@ProxyListActivity)
                            },
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(filtered, key = ProxyWithPing::url) { proxy ->
                            // Появление результата скана анимируется: раньше строки вставлялись
                            // в список мгновенно во время быстрой вставки.
                            AnimatedVisibility(
                                visible = true,
                                enter =
                                    fadeIn(tween(KupuMotion.standardMs)) +
                                        expandVertically(tween(KupuMotion.standardMs)),
                            ) {
                                ProxyResultCard(
                                    proxy = proxy,
                                    favorite =
                                        ProxyCache.isFavorite(this@ProxyListActivity, proxy.url),
                                    onConnect = { connect(proxy.url) },
                                    onToggleFavorite = {
                                        ProxyCache.toggleFavorite(
                                            this@ProxyListActivity,
                                            proxy.url,
                                        )
                                        favoriteVersion++
                                    },
                                    onCopy = {
                                        copyToClipboard(proxy.url)
                                        Toast.makeText(
                                                this@ProxyListActivity,
                                                R.string.proxy_copied,
                                                Toast.LENGTH_SHORT,
                                            )
                                            .show()
                                    },
                                )
                            }
                        }
                        item { Spacer(Modifier.height(80.dp)) }
                    }
                }
            }
        }

        if (showInvite) {
            ChannelInviteDialog(
                onSubscribe = {
                    showInvite = false
                    TelegramIntents.openTelegramChannel(this)
                },
                onDismiss = { showInvite = false },
            )
        }
    }

    /** Короткая метка host:port — по ней работает поиск по списку. */
    private fun proxyEndpointLabel(url: String): String {
        if (!url.contains("://")) return url
        val authority = url.substringAfter("://").substringBefore('/').substringBefore('?')
        val afterAt = authority.substringAfterLast('@')
        return afterAt.ifBlank { authority }
    }

    private fun listSubtitle(list: List<ProxyWithPing>): String {
        val measured = list.filter { it.pingMs > 0 }
        val avg = if (measured.isNotEmpty()) measured.map { it.pingMs }.average().toInt() else 0
        return buildString {
            append(getString(R.string.list_proxy_count, list.size))
            if (avg > 0) append(" · ${getString(R.string.list_average_ping, avg)}")
            if (maxPing < Int.MAX_VALUE) append(" · ${getString(R.string.list_max_ping, maxPing)}")
        }
    }

    private fun connect(url: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            .onSuccess {
                lifecycleScope.launch {
                    promoPreferences.recordSuccessfulConnect()
                    if (promoPreferences.shouldShowInviteDialog()) {
                        promoPreferences.markInviteShown()
                        showInvite = true
                    }
                }
            }
            .onFailure {
                Toast.makeText(this, R.string.telegram_open_failed, Toast.LENGTH_SHORT).show()
            }
    }

    private fun copyTop(list: List<ProxyWithPing>) {
        val top = list.take(10)
        copyToClipboard(formatWithFooter(top))
        Toast.makeText(
                this,
                getString(R.string.list_copied_count, top.size),
                Toast.LENGTH_SHORT,
            )
            .show()
    }

    private fun copyAll(list: List<ProxyWithPing>) {
        if (list.isEmpty()) return
        copyToClipboard(formatWithFooter(list))
        Toast.makeText(
                this,
                getString(R.string.list_copied_count, list.size),
                Toast.LENGTH_SHORT,
            )
            .show()
    }

    private fun shareList(list: List<ProxyWithPing>) {
        if (list.isEmpty()) return
        startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, formatWithFooter(list.take(50)))
                },
                getString(R.string.list_share_title),
            )
        )
    }

    private fun formatWithFooter(list: List<ProxyWithPing>): String {
        val body =
            list
                .mapIndexed { index, proxy ->
                    if (proxy.pingMs > 0) "${index + 1}. ${proxy.url} (${proxy.pingMs} ms)"
                    else "${index + 1}. ${proxy.url}"
                }
                .joinToString("\n")
        return "$body\n\nKupuProxy — https://github.com/${BuildConfig.GITHUB_REPO}"
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("KupuProxy", text))
    }

    @Composable
    private fun filterOptions() =
        listOf(
            stringResource(R.string.filter_all) to Int.MAX_VALUE,
            stringResource(R.string.filter_up_to_ms, 100) to 100,
            stringResource(R.string.filter_up_to_ms, 200) to 200,
            stringResource(R.string.filter_up_to_ms, 300) to 300,
            stringResource(R.string.filter_up_to_ms, 500) to 500,
        )
}
