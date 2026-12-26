package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AppCategory
import com.example.data.model.PureApp
import com.example.ui.components.AppIconTile
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialIllustrationBanner
import com.example.ui.components.NoAiPledgeDialog
import com.example.ui.components.PureAppCard
import com.example.ui.theme.PureStoreExtras
import com.example.ui.viewmodel.DiscoveryUiState
import com.example.ui.viewmodel.DiscoveryViewModel

@Composable
fun DiscoveryScreen(
    viewModel: DiscoveryViewModel,
    onAppClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onSubmitClick: () -> Unit,
    onManifestoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showPledgeDialog by rememberSaveable { mutableStateOf(false) }

    if (showPledgeDialog) {
        NoAiPledgeDialog(
            onDismiss = { showPledgeDialog = false },
            onReadManifesto = {
                showPledgeDialog = false
                onManifestoClick()
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        when (val uiState = state) {
            DiscoveryUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            is DiscoveryUiState.Error -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                ) {
                    EditorialEmptyState(
                        icon = Icons.Filled.Eco,
                        title = "Unable to load directory",
                        message = uiState.message
                    )
                }
            }
            is DiscoveryUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        DiscoveryTopHeader(
                            verifiedCount = uiState.totalVerifiedCount,
                            onPledgeClick = { showPledgeDialog = true },
                            onSearchClick = onSearchClick
                        )
                    }

                    item {
                        CategoryChipRow(
                            selectedCategory = uiState.selectedCategory,
                            onSelectCategory = viewModel::selectCategory
                        )
                    }

                    if (uiState.totalVerifiedCount == 0) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                EditorialEmptyState(
                                    icon = Icons.Filled.Eco,
                                    title = "The directory is ready for its first app",
                                    message = "All sample listings have been removed. Submit your human-made Android app and it will appear live here and in New Apps.",
                                    ctaLabel = "Submit First App",
                                    onCtaClick = onSubmitClick,
                                    ctaTestTag = "discovery_submit_first_cta"
                                )
                            }
                        }
                    } else {
                        if (uiState.featuredApp != null && uiState.selectedCategory == AppCategory.ALL) {
                            item {
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    FeaturedHumanMadeCard(
                                        app = uiState.featuredApp,
                                        onClick = { onAppClick(uiState.featuredApp.id) }
                                    )
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = if (uiState.selectedCategory == AppCategory.ALL) {
                                            stringResource(R.string.curated_directory_title)
                                        } else {
                                            uiState.selectedCategory.label
                                        },
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "${uiState.apps.size} ${if (uiState.apps.size == 1) "listing" else "listings"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (uiState.apps.isEmpty()) {
                            item {
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    EditorialEmptyState(
                                        icon = Icons.Filled.Eco,
                                        title = "Nothing in ${uiState.selectedCategory.label} yet",
                                        message = "Be the first maker to publish an app in this category.",
                                        ctaLabel = "Submit an App",
                                        onCtaClick = onSubmitClick
                                    )
                                }
                            }
                        } else {
                            items(
                                items = uiState.apps,
                                key = { it.id }
                            ) { app ->
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    PureAppCard(
                                        app = app,
                                        onClick = { onAppClick(app.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoveryTopHeader(
    verifiedCount: Int,
    onPledgeClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    val extras = PureStoreExtras.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "$verifiedCount live listings · Zero Gen-AI",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    onClick = onPledgeClick,
                    color = extras.badgeBg,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, extras.badgeBorder),
                    modifier = Modifier.testTag("no_ai_pledge_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = stringResource(R.string.cd_no_ai_pledge_badge),
                            tint = extras.badgeText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.no_ai_pledge),
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.badgeText
                        )
                    }
                }

                IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier.testTag("header_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.cd_search_button),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChipRow(
    selectedCategory: AppCategory,
    onSelectCategory: (AppCategory) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(AppCategory.entries) { category ->
            val selected = category == selectedCategory
            FilterChip(
                selected = selected,
                onClick = { onSelectCategory(category) },
                label = {
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = PureStoreExtras.colors.hairlineBorder,
                    selectedBorderColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun FeaturedHumanMadeCard(
    app: PureApp,
    onClick: () -> Unit
) {
    val extras = PureStoreExtras.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("featured_hero_card")
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, extras.hairlineBorder),
        tonalElevation = 2.dp
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth()) {
                EditorialIllustrationBanner(
                    drawableRes = R.drawable.img_featured_hero_1798192513725,
                    contentDescription = stringResource(R.string.cd_featured_hero),
                    aspectRatio = 16f / 9f
                )
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.featured_eyebrow),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIconTile(
                        glyph = app.iconGlyph,
                        tileColor = app.iconTileColor,
                        contentDescription = "${app.name} icon",
                        size = 48.dp,
                        cornerRadius = 12.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "By ${app.developerName} · ${app.developerLocation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = app.tagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Submitted ${app.submittedDateLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.badgeText
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "View details",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
