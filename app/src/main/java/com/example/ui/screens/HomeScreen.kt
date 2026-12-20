package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppTab
import com.example.data.model.AudienceMode
import com.example.data.model.DetailDestination
import com.example.ui.SaiUiState
import com.example.ui.SaiViewModel
import com.example.ui.components.ArticleCard
import com.example.ui.components.AudienceSegmentedToggle
import com.example.ui.components.CscServiceCard
import com.example.ui.components.JobCard
import com.example.ui.components.NewsletterSubscribeCard
import com.example.ui.components.ProductCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.util.ShareUtils

@Composable
fun HomeScreen(
    state: SaiUiState,
    viewModel: SaiViewModel,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val audience = state.audienceMode

    val featuredArticle = state.articles.firstOrNull { it.isFeatured } ?: state.articles.firstOrNull()
    val filteredJobs = state.jobs.filter {
        audience == AudienceMode.ALL || it.audience == "ALL" || it.audience == audience.name
    }
    val filteredArticles = state.articles.filter {
        it.id != featuredArticle?.id &&
            (audience == AudienceMode.ALL || it.audience == "ALL" || it.audience == audience.name)
    }
    val highlightedCsc = state.cscServices.take(2)
    val mobileAccessories = state.products.filter { it.category == "Mobile Accessories" }.take(2)
    val highlightedProduct = state.products.firstOrNull { it.category != "Mobile Accessories" } ?: state.products.firstOrNull()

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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Open showcase window so the glowing monitor, laptop, globe & shield artwork shines right on launch
            item {
                Spacer(modifier = Modifier.height(88.dp))
            }

            // Audience Role Switcher
            item {
                AudienceSegmentedToggle(
                    selected = audience,
                    onSelect = viewModel::selectAudience
                )
            }

            // Glass Featured Weekly Brief Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable {
                            featuredArticle?.let {
                                viewModel.openDetail(DetailDestination.ArticleDetail(it.id))
                            }
                        }
                        .testTag("home_hero_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0x6B091730),
                    border = BorderStroke(1.dp, Color(0x667DD3FC))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0x400E3A7E),
                                        Color(0x330D9488)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    text = featuredArticle?.editionLabel ?: "Weekly Brief",
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = Color.White
                                )
                                StatusPill(
                                    text = if (audience == AudienceMode.CSC_VLE) "VLE Edition" else "Offline Ready",
                                    containerColor = Color.White.copy(alpha = 0.16f),
                                    contentColor = Color.White
                                )
                            }
                            Text(
                                text = featuredArticle?.title
                                    ?: "Sai Computers & Technology Digest",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Read Weekly Newsletter",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF99F6E4),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Color(0xFF99F6E4),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Urgent Deadline Alert Strip
            item {
                val urgentJob = filteredJobs.firstOrNull { it.isUrgent }
                if (urgentJob != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                viewModel.openDetail(DetailDestination.JobDetail(urgentJob.id))
                            }
                            .testTag("urgent_alert_banner"),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.tertiary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Campaign,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ALERT • ${state.urgentJobCount} URGENT DEADLINES",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${urgentJob.title} (Last: ${urgentJob.deadline})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Quick Hub Access Grid (2x2)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickHubTile(
                            title = "Jobs Board",
                            metric = "${state.jobs.size} open alerts",
                            icon = Icons.Filled.Work,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_tile_jobs"),
                            onClick = { viewModel.selectTab(AppTab.JOBS) }
                        )
                        QuickHubTile(
                            title = "CSC Services",
                            metric = "${state.cscServices.size} checklists",
                            icon = Icons.Filled.Badge,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            accentColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_tile_csc"),
                            onClick = { viewModel.selectTab(AppTab.CSC) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickHubTile(
                            title = "Newsletter",
                            metric = "${state.articles.size} tech briefs",
                            icon = Icons.Filled.Newspaper,
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            accentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_tile_news"),
                            onClick = { viewModel.openTechNews() }
                        )
                        QuickHubTile(
                            title = "Mobile & Gear",
                            metric = "${state.products.size} prices & offers",
                            icon = Icons.Filled.Devices,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            accentColor = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_tile_products"),
                            onClick = { viewModel.openMobileAccessories() }
                        )
                    }
                }
            }

            // Latest Job Alerts
            item {
                SectionHeader(
                    title = if (audience == AudienceMode.CSC_VLE) "VLE & Center Jobs" else "Latest Job Alerts",
                    subtitle = "Verified openings & walk-in schedules",
                    actionLabel = stringResource(id = R.string.action_view_all),
                    onActionClick = { viewModel.selectTab(AppTab.JOBS) }
                )
            }
            filteredJobs.take(2).forEach { job ->
                item(key = "home_job_${job.id}") {
                    JobCard(
                        job = job,
                        onClick = { viewModel.openDetail(DetailDestination.JobDetail(job.id)) },
                        onBookmark = { viewModel.toggleJobBookmark(job) },
                        onShare = {
                            ShareUtils.shareText(
                                context,
                                job.title,
                                "${job.title}\nOrg: ${job.organization}\nPay: ${job.salary}\nQualification: ${job.qualification}\nLast Date: ${job.deadline}\nShared via Sai Computers & Technology"
                            )
                        }
                    )
                }
            }

            // Popular CSC Services
            item {
                SectionHeader(
                    title = "CSC Service Spotlights",
                    subtitle = if (audience == AudienceMode.CSC_VLE) {
                        "Updated fees, checklists & VLE commissions"
                    } else {
                        "Check required documents before visiting"
                    },
                    actionLabel = stringResource(id = R.string.action_view_all),
                    onActionClick = { viewModel.selectTab(AppTab.CSC) }
                )
            }
            highlightedCsc.forEach { service ->
                item(key = "home_csc_${service.id}") {
                    CscServiceCard(
                        service = service,
                        showVleCommission = audience == AudienceMode.CSC_VLE,
                        onClick = { viewModel.openDetail(DetailDestination.CscDetail(service.id)) },
                        onBookmark = { viewModel.toggleCscBookmark(service) },
                        onShare = {
                            val docs = service.documentList().joinToString("\n") { "• $it" }
                            ShareUtils.shareText(
                                context,
                                service.title,
                                "${service.title} (${service.code})\nFee: ${service.officialFee}\nTime: ${service.processingTime}\n\nDocuments Required:\n$docs\n\nShared via Sai Computers & Technology"
                            )
                        }
                    )
                }
            }

            // Mobile Accessories & Offers
            if (mobileAccessories.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Mobile Accessories & Offers",
                        subtitle = "Chargers, power banks, earbuds & combo deals",
                        actionLabel = stringResource(id = R.string.action_view_all),
                        onActionClick = { viewModel.openMobileAccessories() }
                    )
                }
                mobileAccessories.forEach { accessory ->
                    item(key = "home_acc_${accessory.id}") {
                        ProductCard(
                            product = accessory,
                            onClick = { viewModel.openDetail(DetailDestination.ProductDetail(accessory.id)) },
                            onBookmark = { viewModel.toggleProductBookmark(accessory) },
                            onShare = {
                                val offerLine = if (accessory.offerBadge.isNotBlank()) " (${accessory.offerBadge})" else ""
                                ShareUtils.shareText(
                                    context,
                                    accessory.name,
                                    "${accessory.name} — ${accessory.priceDisplay}$offerLine (MRP ${accessory.previousPrice})\n${accessory.offerDetails}\nShared via Sai Computers & Technology"
                                )
                            }
                        )
                    }
                }
            }

            // Featured Product News
            if (highlightedProduct != null) {
                item {
                    SectionHeader(
                        title = "Hardware Spotlight",
                        subtitle = "Top picks for CSC counters & study desks",
                        actionLabel = stringResource(id = R.string.action_view_all),
                        onActionClick = { viewModel.openTechProducts() }
                    )
                }
                item {
                    ProductCard(
                        product = highlightedProduct,
                        onClick = { viewModel.openDetail(DetailDestination.ProductDetail(highlightedProduct.id)) },
                        onBookmark = { viewModel.toggleProductBookmark(highlightedProduct) },
                        onShare = {
                            ShareUtils.shareText(
                                context,
                                highlightedProduct.name,
                                "${highlightedProduct.name} — ${highlightedProduct.priceDisplay}\nBest for: ${highlightedProduct.bestFor}\n${highlightedProduct.summary}\nShared via Sai Computers & Technology"
                            )
                        }
                    )
                }
            }

            // Latest Tech Briefs
            if (filteredArticles.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "From the Tech Desk",
                        subtitle = "Guides, circulars & cyber safety",
                        actionLabel = stringResource(id = R.string.action_view_all),
                        onActionClick = { viewModel.openTechNews() }
                    )
                }
                item {
                    val article = filteredArticles.first()
                    ArticleCard(
                        article = article,
                        onClick = { viewModel.openDetail(DetailDestination.ArticleDetail(article.id)) },
                        onBookmark = { viewModel.toggleArticleBookmark(article) },
                        onShare = {
                            ShareUtils.shareText(
                                context,
                                article.title,
                                "${article.title}\n${article.subtitle}\nShared via Sai Computers Weekly Tech Brief"
                            )
                        }
                    )
                }
            }

            // Weekly Newsletter Signup Card
            item {
                NewsletterSubscribeCard(
                    subscription = state.subscription,
                    onSubscribe = viewModel::subscribeNewsletter,
                    onUnsubscribe = viewModel::unsubscribeNewsletter
                )
            }

            // Local data disclaimer
            item {
                Text(
                    text = stringResource(id = R.string.notice_local_data),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickHubTile(
    title: String,
    metric: String,
    icon: ImageVector,
    containerColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = containerColor.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = metric,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
