package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DetailDestination
import com.example.ui.SaiUiState
import com.example.ui.SaiViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterChipRow
import com.example.ui.components.JobCard
import com.example.ui.components.SearchBarField
import com.example.ui.util.ShareUtils

private val JOB_CATEGORIES = listOf("All", "Govt", "CSC VLE", "IT & Tech", "Banking", "Urgent")

@Composable
fun JobsScreen(
    state: SaiUiState,
    viewModel: SaiViewModel,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val query = state.searchQuery.trim().lowercase()
    val category = state.jobCategoryFilter

    val filteredJobs = remember(state.jobs, query, category) {
        state.jobs.filter { job ->
            val matchesCat = when (category) {
                "All" -> true
                "Urgent" -> job.isUrgent
                else -> job.category.equals(category, ignoreCase = true)
            }
            val matchesQuery = query.isEmpty() ||
                job.title.lowercase().contains(query) ||
                job.organization.lowercase().contains(query) ||
                job.location.lowercase().contains(query) ||
                job.qualification.lowercase().contains(query)
            matchesCat && matchesQuery
        }
    }

    val appliedCount = state.jobs.count { it.isApplied }
    val urgentCount = state.jobs.count { it.isUrgent }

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
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Jobs & Recruitment Board",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Central govt, banking, IT & CSC VLE openings updated for your center",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Summary strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JobStatPill(
                        label = "ACTIVE",
                        value = "${state.jobs.size}",
                        color = MaterialTheme.colorScheme.primaryContainer,
                        textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    JobStatPill(
                        label = "CLOSING SOON",
                        value = "$urgentCount",
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        textColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    JobStatPill(
                        label = "TRACKING",
                        value = "$appliedCount",
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        textColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                SearchBarField(
                    query = state.searchQuery,
                    onQueryChange = viewModel::updateSearchQuery,
                    hint = stringResource(id = R.string.search_hint_jobs)
                )
            }

            item {
                FilterChipRow(
                    categories = JOB_CATEGORIES,
                    selectedCategory = category,
                    onSelect = viewModel::setJobCategory
                )
            }

            if (filteredJobs.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = stringResource(id = R.string.empty_search_title),
                        subtitle = stringResource(id = R.string.empty_search_subtitle),
                        icon = Icons.Outlined.WorkOutline,
                        actionLabel = "Reset Filters",
                        onAction = {
                            viewModel.updateSearchQuery("")
                            viewModel.setJobCategory("All")
                        }
                    )
                }
            } else {
                items(filteredJobs, key = { it.id }) { job ->
                    JobCard(
                        job = job,
                        onClick = { viewModel.openDetail(DetailDestination.JobDetail(job.id)) },
                        onBookmark = { viewModel.toggleJobBookmark(job) },
                        onShare = {
                            ShareUtils.shareText(
                                context,
                                job.title,
                                "${job.title}\nOrganization: ${job.organization}\nPay: ${job.salary}\nQualification: ${job.qualification}\nVacancies: ${job.vacancies}\nDeadline: ${job.deadline}\nShared via Sai Computers & Technology"
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun JobStatPill(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = color
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = textColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}
