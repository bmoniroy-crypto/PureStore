package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.PureAppCard
import com.example.ui.theme.PureStoreExtras
import com.example.ui.viewmodel.NewAppsUiState
import com.example.ui.viewmodel.NewAppsViewModel

@Composable
fun NewAppsScreen(
    viewModel: NewAppsViewModel,
    onAppClick: (String) -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val extras = PureStoreExtras.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        when (val uiState = state) {
            NewAppsUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            is NewAppsUiState.Error -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                ) {
                    EditorialEmptyState(
                        icon = Icons.Filled.NewReleases,
                        title = "Unable to load new apps",
                        message = uiState.message
                    )
                }
            }
            is NewAppsUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .testTag("new_apps_list"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                color = extras.ochreBg,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, extras.ochreBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.NewReleases,
                                        contentDescription = null,
                                        tint = extras.ochreText,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "LATEST SUBMISSIONS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extras.ochreText
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "New Apps",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (uiState.apps.isEmpty()) {
                                    "Fresh submissions from indie makers appear here immediately."
                                } else {
                                    "${uiState.apps.size} live ${if (uiState.apps.size == 1) "submission" else "submissions"}, newest first."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (uiState.apps.isEmpty()) {
                        item {
                            EditorialEmptyState(
                                icon = Icons.Filled.NewReleases,
                                title = "No new apps submitted yet",
                                message = "PureStore starts clean with zero demo listings. Publish the first human-made app from the Developer Portal.",
                                ctaLabel = "Submit an App",
                                onCtaClick = onSubmitClick,
                                ctaTestTag = "new_apps_submit_cta"
                            )
                        }
                    } else {
                        items(
                            items = uiState.apps,
                            key = { it.id }
                        ) { app ->
                            PureAppCard(
                                app = app,
                                showSubmittedTime = true,
                                onClick = { onAppClick(app.id) }
                            )
                        }
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}
