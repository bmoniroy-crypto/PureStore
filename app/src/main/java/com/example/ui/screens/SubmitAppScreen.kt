package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AppCategory
import com.example.ui.components.EditorialIllustrationBanner
import com.example.ui.theme.PureStoreExtras
import com.example.ui.viewmodel.SubmitAppViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubmitAppScreen(
    viewModel: SubmitAppViewModel,
    onViewSubmittedApp: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val extras = PureStoreExtras.colors

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = extras.hairlineBorder
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.submit_portal_title),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.submit_portal_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, extras.hairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EditorialIllustrationBanner(
                        drawableRes = R.drawable.img_submit_portal_1798192540657,
                        contentDescription = stringResource(R.string.cd_submit_banner),
                        aspectRatio = 16f / 9f
                    )
                }
            }

            item {
                AnimatedVisibility(visible = state.submittedApp != null) {
                    val created = state.submittedApp
                    if (created != null) {
                        Surface(
                            color = extras.badgeBg,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, extras.badgeBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_success_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${created.name} added to PureStore!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Text(
                                    text = "Your signed No-AI Declaration is logged and ${created.name} now appears in the live directory with a Pending Audit badge.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onViewSubmittedApp(created.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("view_submitted_app_button")
                                    ) {
                                        Text("View Listing")
                                    }
                                    TextButton(onClick = viewModel::dismissSuccessBanner) {
                                        Text("Dismiss")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, extras.hairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "App Details",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        OutlinedTextField(
                            value = state.appName,
                            onValueChange = viewModel::updateAppName,
                            label = { Text("App Name") },
                            placeholder = { Text("e.g., Meadow Notes") },
                            singleLine = true,
                            isError = state.showValidationErrors && state.appName.trim().length < 2,
                            supportingText = if (state.showValidationErrors && state.appName.trim().length < 2) {
                                { Text("Enter at least 2 characters") }
                            } else null,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_app_name_input")
                        )

                        OutlinedTextField(
                            value = state.developerName,
                            onValueChange = viewModel::updateDeveloperName,
                            label = { Text("Developer or Studio Name") },
                            placeholder = { Text("e.g., Astrid Holm") },
                            singleLine = true,
                            isError = state.showValidationErrors && state.developerName.trim().length < 2,
                            supportingText = if (state.showValidationErrors && state.developerName.trim().length < 2) {
                                { Text("Enter the creator or studio name") }
                            } else null,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_developer_input")
                        )

                        OutlinedTextField(
                            value = state.repoOrApkUrl,
                            onValueChange = viewModel::updateRepoOrApkUrl,
                            label = { Text("Repository or APK Link") },
                            placeholder = { Text("https://codeberg.org/you/project") },
                            singleLine = true,
                            isError = state.showValidationErrors && !state.isUrlValid,
                            supportingText = if (state.showValidationErrors && !state.isUrlValid) {
                                { Text("Must start with https:// or http://") }
                            } else null,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_url_input")
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Category",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppCategory.selectable.forEach { category ->
                                    val selected = category == state.selectedCategory
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.updateCategory(category) },
                                        label = { Text(category.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("submit_category_${category.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = state.description,
                            onValueChange = viewModel::updateDescription,
                            label = { Text("Description & Craft Notes") },
                            placeholder = { Text("Tell users what your app does and how you built it…") },
                            minLines = 3,
                            maxLines = 6,
                            isError = state.showValidationErrors && state.description.trim().length < 20,
                            supportingText = {
                                val count = state.description.trim().length
                                Text(
                                    if (count < 20) "Minimum 20 characters ($count/20)"
                                    else "Looks thoughtful ($count chars)"
                                )
                            },
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_description_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Open Source License",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Source repository is publicly auditable",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.isOpenSource,
                                onCheckedChange = viewModel::updateOpenSource,
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("submit_open_source_switch")
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    color = extras.badgeBg,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, extras.badgeBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.submit_declaration_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = "All four pledges must be signed before submitting.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        DeclarationCheckboxRow(
                            checked = state.pledgeHumanCode,
                            onCheckedChange = viewModel::togglePledgeHumanCode,
                            title = "100% Human-Written Code",
                            subtitle = "I affirm no generative AI code generators wrote core application logic.",
                            testTag = "declaration_human_code"
                        )
                        DeclarationCheckboxRow(
                            checked = state.pledgeNoAiArt,
                            onCheckedChange = viewModel::togglePledgeNoAiArt,
                            title = "No Generative AI Art or Assets",
                            subtitle = "All icons, illustrations, sprites, and UI copy were created by humans.",
                            testTag = "declaration_no_ai_art"
                        )
                        DeclarationCheckboxRow(
                            checked = state.pledgeHumanAudio,
                            onCheckedChange = viewModel::togglePledgeHumanAudio,
                            title = "Human-Sourced or Silent Audio",
                            subtitle = "Any music, sound effects, or voice lines were recorded or crafted without AI.",
                            testTag = "declaration_human_audio"
                        )
                        DeclarationCheckboxRow(
                            checked = state.pledgeCommunityAudit,
                            onCheckedChange = viewModel::togglePledgeCommunityAudit,
                            title = "Open to Volunteer Audit",
                            subtitle = "I agree to respond to editorial review inquiries if flagged by readers.",
                            testTag = "declaration_community_audit"
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = viewModel::submit,
                    enabled = state.canSubmit,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("submit_app_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.submit_app_cta),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(Modifier.height(6.dp))
                if (!state.canSubmit) {
                    Text(
                        text = if (!state.areFieldsValid) {
                            "Complete all app details (valid https:// link & 20+ char description) and sign all 4 declarations to enable submission."
                        } else {
                            "Check all 4 mandatory No-AI Declaration boxes to enable submission."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun DeclarationCheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    subtitle: String,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary
            )
        )
        Spacer(Modifier.width(4.dp))
        Column(modifier = Modifier.padding(top = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
