package com.shwezay.calculator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.shwezay.calculator.model.GoldSystem
import com.shwezay.calculator.model.HistoryEntry
import com.shwezay.calculator.ui.components.HistoryBottomSheet
import com.shwezay.calculator.ui.screens.CompareScreen
import com.shwezay.calculator.ui.screens.GuideScreen
import com.shwezay.calculator.ui.screens.WeightCalculatorScreen
import com.shwezay.calculator.ui.theme.ShweZayTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShweZayApp()
        }
    }
}

private enum class MainTab(val labelMm: String, val icon: ImageVector) {
    COMPARE("နှိုင်းယှဉ်", Icons.Outlined.CompareArrows),
    WEIGHT("တွက်စက်", Icons.Outlined.Calculate),
    GUIDE("လမ်းညွှန်", Icons.Outlined.MenuBook)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShweZayApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var isDarkTheme by rememberSaveable { mutableStateOf(false) }
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var priceText by rememberSaveable { mutableStateOf("9800000") }
    var knownSystem by rememberSaveable { mutableStateOf(GoldSystem.OLD) }
    var showHistorySheet by remember { mutableStateOf(false) }
    val historyEntries = remember { mutableStateListOf<HistoryEntry>() }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("ShweZay", text))
        showMessage("Copy ကူးပြီးပါပြီ")
    }

    fun shareText(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "မျှဝေမည်"))
    }

    fun saveHistory(title: String, detail: String) {
        val timeFmt = SimpleDateFormat("hh:mm a · dd MMM", Locale.getDefault())
        historyEntries.add(
            0,
            HistoryEntry(
                id = System.currentTimeMillis(),
                title = title,
                detail = detail,
                timestampLabel = timeFmt.format(Date())
            )
        )
        showMessage("မှတ်တမ်းထဲ သိမ်းဆည်းပြီးပါပြီ")
    }

    ShweZayTheme(darkTheme = isDarkTheme) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        titleContentColor = MaterialTheme.colorScheme.onSecondary,
                        actionIconContentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    title = {
                        Column {
                            Text(
                                text = "ရွှေဈေးတွက်မယ်",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "စနစ်ဟောင်း (16.606 g) ↔ စနစ်သစ် (16.329 g)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f)
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { showHistorySheet = true }) {
                            BadgedBox(
                                badge = {
                                    if (historyEntries.isNotEmpty()) {
                                        Badge {
                                            Text(historyEntries.size.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = "မှတ်တမ်း"
                                )
                            }
                        }
                        IconButton(onClick = { isDarkTheme = !isDarkTheme }) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = "အရောင်ပြောင်း"
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    MainTab.entries.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            icon = {
                                Icon(imageVector = tab.icon, contentDescription = tab.labelMm)
                            },
                            label = {
                                Text(
                                    text = tab.labelMm,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (MainTab.entries[selectedTabIndex]) {
                    MainTab.COMPARE -> CompareScreen(
                        priceText = priceText,
                        onPriceTextChange = { priceText = it },
                        knownSystem = knownSystem,
                        onKnownSystemChange = { knownSystem = it },
                        isDarkTheme = isDarkTheme,
                        onCopySummary = ::copyToClipboard,
                        onShareSummary = ::shareText,
                        onSaveHistory = ::saveHistory
                    )

                    MainTab.WEIGHT -> WeightCalculatorScreen(
                        priceText = priceText,
                        onPriceTextChange = { priceText = it },
                        quotedSystem = knownSystem,
                        onQuotedSystemChange = { knownSystem = it },
                        isDarkTheme = isDarkTheme,
                        onCopySummary = ::copyToClipboard,
                        onShareSummary = ::shareText,
                        onSaveHistory = ::saveHistory
                    )

                    MainTab.GUIDE -> GuideScreen()
                }
            }
        }

        if (showHistorySheet) {
            HistoryBottomSheet(
                history = historyEntries,
                onDismiss = { showHistorySheet = false },
                onClearAll = { historyEntries.clear() },
                onCopyEntry = { entry ->
                    copyToClipboard("${entry.title}\n${entry.detail}")
                }
            )
        }
    }
}
