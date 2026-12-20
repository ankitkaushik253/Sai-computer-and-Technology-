package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AudienceMode
import com.example.data.model.DetailDestination
import com.example.data.model.ServiceRequestEntity
import com.example.ui.SaiUiState
import com.example.ui.SaiViewModel
import com.example.ui.components.ArticleCard
import com.example.ui.components.CscServiceCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.JobCard
import com.example.ui.components.ProductCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.util.ShareUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedHubScreen(
    state: SaiUiState,
    viewModel: SaiViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    BackHandler { onBack() }

    val savedJobs = state.jobs.filter { it.isBookmarked || it.isApplied }
    val savedCsc = state.cscServices.filter { it.isBookmarked }
    val savedArticles = state.articles.filter { it.isBookmarked }
    val savedProducts = state.products.filter { it.isBookmarked }
    val hasAnything = savedJobs.isNotEmpty() ||
        savedCsc.isNotEmpty() ||
        savedArticles.isNotEmpty() ||
        savedProducts.isNotEmpty() ||
        state.serviceRequests.isNotEmpty()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Saved & Service Queue") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.action_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 800.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = padding.calculateBottomPadding() + 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Active newsletter status if subscribed
                state.subscription?.let { sub ->
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "WEEKLY NEWSLETTER ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = sub.contact,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                val topics = buildList {
                                    if (sub.wantJobs) add("Jobs")
                                    if (sub.wantCscAlerts) add("CSC Alerts")
                                    if (sub.wantTechNews) add("Tech News")
                                    if (sub.wantProducts) add("Products")
                                }.joinToString(" • ").ifEmpty { "General Updates" }
                                Text(
                                    text = topics,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                // Service Request Queue
                if (state.serviceRequests.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Service Request Queue",
                            subtitle = "Tap status badge to advance Queued → In Progress → Ready"
                        )
                    }
                    items(state.serviceRequests, key = { "req_${it.id}" }) { req ->
                        ServiceRequestRowCard(
                            request = req,
                            onCycleStatus = { viewModel.cycleRequestStatus(req) },
                            onDelete = { viewModel.deleteServiceRequest(req.id) }
                        )
                    }
                } else {
                    item {
                        EmptyStateCard(
                            title = stringResource(id = R.string.empty_requests_title),
                            subtitle = stringResource(id = R.string.empty_requests_subtitle),
                            icon = Icons.Outlined.Inbox
                        )
                    }
                }

                if (!hasAnything) {
                    item {
                        EmptyStateCard(
                            title = stringResource(id = R.string.empty_saved_title),
                            subtitle = stringResource(id = R.string.empty_saved_subtitle),
                            icon = Icons.Outlined.BookmarkBorder
                        )
                    }
                }

                if (savedJobs.isNotEmpty()) {
                    item { SectionHeader(title = "Saved & Applied Jobs (${savedJobs.size})") }
                    items(savedJobs, key = { "sjob_${it.id}" }) { job ->
                        JobCard(
                            job = job,
                            onClick = { viewModel.openDetail(DetailDestination.JobDetail(job.id)) },
                            onBookmark = { viewModel.toggleJobBookmark(job) },
                            onShare = { ShareUtils.shareText(context, job.title, "${job.title} — Last: ${job.deadline}") }
                        )
                    }
                }

                if (savedCsc.isNotEmpty()) {
                    item { SectionHeader(title = "Saved CSC Checklists (${savedCsc.size})") }
                    items(savedCsc, key = { "scsc_${it.id}" }) { service ->
                        CscServiceCard(
                            service = service,
                            showVleCommission = state.audienceMode == AudienceMode.CSC_VLE,
                            onClick = { viewModel.openDetail(DetailDestination.CscDetail(service.id)) },
                            onBookmark = { viewModel.toggleCscBookmark(service) },
                            onShare = {
                                val docs = service.documentList().joinToString("\n") { "• $it" }
                                ShareUtils.shareText(context, service.title, "${service.title}\n$docs")
                            }
                        )
                    }
                }

                if (savedArticles.isNotEmpty()) {
                    item { SectionHeader(title = "Saved Newsletters (${savedArticles.size})") }
                    items(savedArticles, key = { "sart_${it.id}" }) { article ->
                        ArticleCard(
                            article = article,
                            onClick = { viewModel.openDetail(DetailDestination.ArticleDetail(article.id)) },
                            onBookmark = { viewModel.toggleArticleBookmark(article) },
                            onShare = { ShareUtils.shareText(context, article.title, article.subtitle) }
                        )
                    }
                }

                if (savedProducts.isNotEmpty()) {
                    item { SectionHeader(title = "Hardware Shortlist (${savedProducts.size})") }
                    items(savedProducts, key = { "sprod_${it.id}" }) { product ->
                        ProductCard(
                            product = product,
                            onClick = { viewModel.openDetail(DetailDestination.ProductDetail(product.id)) },
                            onBookmark = { viewModel.toggleProductBookmark(product) },
                            onShare = { ShareUtils.shareText(context, product.name, "${product.name} — ${product.priceDisplay}") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceRequestRowCard(
    request: ServiceRequestEntity,
    onCycleStatus: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColors = when (request.status) {
        "Ready" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        "In Progress" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${request.tokenCode} • ${request.customerName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = request.serviceTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (request.notes.isNotBlank()) "${request.customerPhone} • ${request.notes}" else request.customerPhone,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onCycleStatus)
            ) {
                StatusPill(
                    text = request.status,
                    containerColor = statusColors.first,
                    contentColor = statusColors.second
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_request_${request.id}")) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete request",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
