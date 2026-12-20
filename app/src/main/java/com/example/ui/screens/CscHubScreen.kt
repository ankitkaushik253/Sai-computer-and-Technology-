package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AudienceMode
import com.example.data.model.DetailDestination
import com.example.ui.SaiUiState
import com.example.ui.SaiViewModel
import com.example.ui.components.CscServiceCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterChipRow
import com.example.ui.components.SearchBarField
import com.example.ui.util.ShareUtils

private val CSC_CATEGORIES = listOf(
    "All",
    "Identity & KYC",
    "Govt Schemes",
    "Banking & AePS",
    "Certificates",
    "Utility & Travel"
)

@Composable
fun CscHubScreen(
    state: SaiUiState,
    viewModel: SaiViewModel,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val query = state.searchQuery.trim().lowercase()
    val category = state.cscCategoryFilter
    val showVleCommission = state.audienceMode == AudienceMode.CSC_VLE

    val filteredServices = remember(state.cscServices, query, category) {
        state.cscServices.filter { service ->
            val matchesCat = category == "All" || service.category.equals(category, ignoreCase = true)
            val matchesQuery = query.isEmpty() ||
                service.title.lowercase().contains(query) ||
                service.code.lowercase().contains(query) ||
                service.summary.lowercase().contains(query) ||
                service.requiredDocs.lowercase().contains(query)
            matchesCat && matchesQuery
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Illustrated CSC Header Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "CSC Digital Seva Hub",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Verified document checklists, official fees, and operator circulars ready offline.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.img_csc_services),
                            contentDescription = stringResource(id = R.string.cd_csc_banner),
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            // Operator Commission Toggle + Active Request Queue shortcut
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "VLE Mode",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Show commissions",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = showVleCommission,
                                onCheckedChange = { enabled ->
                                    viewModel.selectAudience(
                                        if (enabled) AudienceMode.CSC_VLE else AudienceMode.CUSTOMER
                                    )
                                },
                                modifier = Modifier.testTag("vle_commission_switch")
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { viewModel.openDetail(DetailDestination.SavedHub) }
                            .testTag("csc_open_requests_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Assignment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "${state.serviceRequests.size} Queue",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Requests",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                SearchBarField(
                    query = state.searchQuery,
                    onQueryChange = viewModel::updateSearchQuery,
                    hint = stringResource(id = R.string.search_hint_csc)
                )
            }

            item {
                FilterChipRow(
                    categories = CSC_CATEGORIES,
                    selectedCategory = category,
                    onSelect = viewModel::setCscCategory
                )
            }

            if (filteredServices.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = stringResource(id = R.string.empty_search_title),
                        subtitle = stringResource(id = R.string.empty_search_subtitle),
                        icon = Icons.Outlined.Badge,
                        actionLabel = "Reset Filters",
                        onAction = {
                            viewModel.updateSearchQuery("")
                            viewModel.setCscCategory("All")
                        }
                    )
                }
            } else {
                items(filteredServices, key = { it.id }) { service ->
                    CscServiceCard(
                        service = service,
                        showVleCommission = showVleCommission,
                        onClick = { viewModel.openDetail(DetailDestination.CscDetail(service.id)) },
                        onBookmark = { viewModel.toggleCscBookmark(service) },
                        onShare = {
                            val docs = service.documentList().joinToString("\n") { "• $it" }
                            ShareUtils.shareText(
                                context,
                                service.title,
                                "${service.title} (${service.code})\nFee: ${service.officialFee}\nTime: ${service.processingTime}\n\nRequired Documents:\n$docs\n\nShared via Sai Computers & Technology"
                            )
                        }
                    )
                }
            }
        }
    }
}
