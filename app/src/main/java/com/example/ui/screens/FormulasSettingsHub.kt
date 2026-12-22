package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.FormulaCatalog
import com.example.domain.FormulaCategory
import com.example.domain.FormulaEntry
import com.example.domain.GuideLanguage
import com.example.domain.HubTab
import com.example.domain.ThemeMode
import com.example.domain.VideoCategory
import com.example.domain.VideoGuideCatalog
import com.example.domain.VideoTutorial
import com.example.ui.ZalUiState
import com.example.ui.ZalViewModel
import com.example.ui.components.MiniVideoPlayer
import com.example.ui.components.quantityColor
import com.example.ui.components.quantityContainerColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.ZalTheme

@Composable
fun FormulasSettingsHub(
    state: ZalUiState,
    viewModel: ZalViewModel,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { viewModel.closeHub() }

    val zalColors = ZalTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
        ) {
            // Hub Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { viewModel.closeHub() },
                    modifier = Modifier.testTag("hub_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to calculator",
                    )
                }
                Icon(
                    imageVector = Icons.Filled.Extension,
                    contentDescription = null,
                    tint = zalColors.power,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (state.hubTab) {
                            HubTab.FORMULAS -> "Formulas Plugin"
                            HubTab.VIDEOS -> "Videos Folder (8s)"
                            HubTab.SETTINGS -> "Settings"
                        },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = when (state.hubTab) {
                            HubTab.FORMULAS -> "${FormulaCatalog.all.size} Electrical Formulas & Examples"
                            HubTab.VIDEOS -> "${VideoGuideCatalog.all.size} Step-by-Step 8s Mobile Guides"
                            HubTab.SETTINGS -> "ZEL Calculator Preferences & Language"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Segmented Switch: Formulas | Videos | Settings
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
            ) {
                SegmentedButton(
                    selected = state.hubTab == HubTab.FORMULAS,
                    onClick = { viewModel.selectHubTab(HubTab.FORMULAS) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    icon = { Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("hub_tab_formulas"),
                ) {
                    Text("Formulas", maxLines = 1)
                }
                SegmentedButton(
                    selected = state.hubTab == HubTab.VIDEOS,
                    onClick = { viewModel.selectHubTab(HubTab.VIDEOS) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    icon = { Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("hub_tab_videos"),
                ) {
                    Text("Videos", maxLines = 1)
                }
                SegmentedButton(
                    selected = state.hubTab == HubTab.SETTINGS,
                    onClick = { viewModel.selectHubTab(HubTab.SETTINGS) },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("hub_tab_settings"),
                ) {
                    Text("Settings", maxLines = 1)
                }
            }

            when (state.hubTab) {
                HubTab.FORMULAS -> FormulasTabContent(
                    state = state,
                    viewModel = viewModel,
                )
                HubTab.VIDEOS -> VideosTabContent(
                    state = state,
                    viewModel = viewModel,
                )
                HubTab.SETTINGS -> SettingsTabContent(
                    state = state,
                    viewModel = viewModel,
                    onNotify = onNotify,
                )
            }
        }
    }
}

@Composable
private fun FormulasTabContent(
    state: ZalUiState,
    viewModel: ZalViewModel,
) {
    val filtered = remember(state.formulaQuery, state.formulaCategory) {
        val q = state.formulaQuery.trim().lowercase()
        FormulaCatalog.all.filter { item ->
            val matchesCat = state.formulaCategory == FormulaCategory.ALL || item.category == state.formulaCategory
            val matchesQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.mainFormula.lowercase().contains(q) ||
                item.variables.lowercase().contains(q) ||
                item.category.label.lowercase().contains(q) ||
                item.instructionEn.lowercase().contains(q) ||
                item.instructionUr.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search Input
        OutlinedTextField(
            value = state.formulaQuery,
            onValueChange = { viewModel.setFormulaQuery(it) },
            placeholder = { Text("Search P, V, I, R, AC, kWh, drop...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search formulas") },
            trailingIcon = {
                if (state.formulaQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setFormulaQuery("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ZalTheme.colors.power,
                unfocusedBorderColor = ZalTheme.colors.cardBorder,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("formula_search_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FormulaCategory.entries.forEach { cat ->
                FilterChip(
                    selected = state.formulaCategory == cat,
                    onClick = { viewModel.setFormulaCategory(cat) },
                    label = { Text(cat.label) },
                    modifier = Modifier.testTag("formula_cat_${cat.name.lowercase()}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Formulas List
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No formulas match \"${state.formulaQuery}\".",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(filtered, key = { it.id }) { formula ->
                    FormulaCard(
                        formula = formula,
                        language = state.guideLanguage,
                        onLaunch = { viewModel.launchFormulaInCalculator(formula) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FormulaCard(
    formula: FormulaEntry,
    language: GuideLanguage,
    onLaunch: () -> Unit,
) {
    val accent = quantityColor(formula.accentQuantity)
    val container = quantityContainerColor(formula.accentQuantity)
    val zalColors = ZalTheme.colors

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("formula_card_${formula.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = container, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = formula.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formula.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f),
                )
            }

            // Primary Equation Box
            Surface(
                color = zalColors.subtleSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = formula.mainFormula,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    ),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }

            // Variant Equations
            if (formula.variants.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    formula.variants.forEach { variant ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, zalColors.cardBorder),
                        ) {
                            Text(
                                text = variant,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            Text(
                text = if (language == GuideLanguage.ROMAN_URDU) formula.instructionUr else formula.instructionEn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = formula.variables,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Ex: ${formula.example}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }

            if (formula.linkedTool != null) {
                OutlinedButton(
                    onClick = onLaunch,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("use_formula_${formula.id}"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Launch, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Use in ${formula.linkedTool.shortLabel} Calculator")
                }
            }
        }
    }
}

@Composable
private fun SettingsTabContent(
    state: ZalUiState,
    viewModel: ZalViewModel,
    onNotify: (String) -> Unit,
) {
    val zalColors = ZalTheme.colors
    val voltages = listOf("110", "120", "220", "230", "240", "400")
    val precisions = listOf(1, 2, 3, 4, 6)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Theme Setting
        SettingSectionCard(title = "Appearance Theme") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.themeMode == mode,
                        onClick = { viewModel.setThemeMode(mode) },
                        label = { Text(mode.label, maxLines = 1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_${mode.name.lowercase()}"),
                    )
                }
            }
        }

        // Instruction Guide Language
        SettingSectionCard(title = "Instructions Language") {
            Text(
                text = "Changes step-by-step guides & formula instructions across the app.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GuideLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = state.guideLanguage == lang,
                        onClick = { viewModel.setGuideLanguage(lang) },
                        label = { Text(lang.label) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lang_${lang.name.lowercase()}"),
                    )
                }
            }
        }

        // Default Supply Voltage Preset
        SettingSectionCard(title = "Default Grid Voltage") {
            Text(
                text = "Pre-fills Voltage for quick Ohm's Law, AC, and Voltage Drop calculations.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                voltages.forEach { v ->
                    FilterChip(
                        selected = state.defaultVoltage == v,
                        onClick = {
                            viewModel.setDefaultVoltage(v)
                            onNotify("Default voltage set to ${v}V")
                        },
                        label = {
                            Text(
                                "${v}V",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            )
                        },
                        modifier = Modifier.testTag("default_v_$v"),
                    )
                }
            }
        }

        // Decimal Precision
        SettingSectionCard(title = "Decimal Precision") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                precisions.forEach { dp ->
                    FilterChip(
                        selected = state.decimalPlaces == dp,
                        onClick = { viewModel.setDecimalPlaces(dp) },
                        label = {
                            Text(
                                "$dp",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Haptics & History
        SettingSectionCard(title = "Controls & Data") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Keypad Haptic Feedback", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Subtle vibration on button taps",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = state.hapticsEnabled,
                    onCheckedChange = { viewModel.setHapticsEnabled(it) },
                    modifier = Modifier.testTag("haptics_switch"),
                )
            }
            HorizontalDivider(color = zalColors.cardBorder.copy(alpha = 0.6f))
            OutlinedButton(
                onClick = {
                    viewModel.clearHistory()
                    onNotify("Calculation history cleared")
                },
                enabled = state.history.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_clear_history"),
            ) {
                Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Clear Saved History (${state.history.size})")
            }
        }

        // About Card
        Surface(
            color = zalColors.powerContainer.copy(alpha = if (zalColors.isDark) 0.45f else 0.7f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, zalColors.power.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = zalColors.power,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "ZEL Calculator v1.0",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "Electrical & Normal Calculator • ${FormulaCatalog.all.size} formulas • ${VideoGuideCatalog.all.size} × 8s guides",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun VideosTabContent(
    state: ZalUiState,
    viewModel: ZalViewModel,
) {
    val filteredVideos = remember(state.videoCategory) {
        VideoGuideCatalog.all.filter {
            state.videoCategory == VideoCategory.ALL || it.category == state.videoCategory
        }
    }
    val activeVideo = remember(state.activeVideoId, filteredVideos) {
        VideoGuideCatalog.all.firstOrNull { it.id == state.activeVideoId }
            ?: filteredVideos.firstOrNull()
            ?: VideoGuideCatalog.all.first()
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("videos_folder_list"),
    ) {
        // Active 8-second mobile-layer video player at top
        item(key = "active_player") {
            MiniVideoPlayer(
                tutorial = activeVideo,
                language = state.guideLanguage,
                onTryLive = if (activeVideo.linkedTool != null || activeVideo.openNormalCalc) {
                    { viewModel.launchVideoInCalculator(activeVideo) }
                } else null,
            )
        }

        // Category filter chips
        item(key = "video_categories") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VideoCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = state.videoCategory == cat,
                        onClick = { viewModel.setVideoCategory(cat) },
                        label = { Text(cat.label) },
                        modifier = Modifier.testTag("video_cat_${cat.name.lowercase()}"),
                    )
                }
            }
        }

        item(key = "playlist_heading") {
            Text(
                text = "All 8-Second Function Videos (${filteredVideos.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        items(filteredVideos, key = { it.id }) { video ->
            VideoPlaylistCard(
                video = video,
                isSelected = video.id == activeVideo.id,
                language = state.guideLanguage,
                onClick = { viewModel.selectVideo(video.id) },
            )
        }
    }
}

@Composable
private fun VideoPlaylistCard(
    video: VideoTutorial,
    isSelected: Boolean,
    language: GuideLanguage,
    onClick: () -> Unit,
) {
    val accent = quantityColor(video.accentQuantity)
    val container = quantityContainerColor(video.accentQuantity)
    val zalColors = ZalTheme.colors

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) container.copy(alpha = if (zalColors.isDark) 0.72f else 0.85f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) accent else zalColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("video_card_${video.id}"),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Mini Play Thumbnail Badge
            Surface(
                color = if (isSelected) accent else container,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(56.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.PlayCircle,
                        contentDescription = "Play ${video.title}",
                        tint = if (isSelected) {
                            if (zalColors.isDark) androidx.compose.ui.graphics.Color(0xFF0A0F1A) else androidx.compose.ui.graphics.Color.White
                        } else accent,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(
                        color = accent.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "0:08",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = if (language == GuideLanguage.ROMAN_URDU) video.summaryUr else video.summaryEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
                Text(
                    text = "${video.shortCode}  •  ${video.steps.size} mini-steps",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = accent,
                )
            }
        }
    }
}

@Composable
private fun SettingSectionCard(
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, ZalTheme.colors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            )
            content()
        }
    }
}
