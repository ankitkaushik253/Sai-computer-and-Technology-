package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DetailDestination
import com.example.data.model.TechSubTab
import com.example.ui.SaiUiState
import com.example.ui.SaiViewModel
import com.example.ui.components.ArticleCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FilterChipRow
import com.example.ui.components.NewsletterSubscribeCard
import com.example.ui.components.ProductCard
import com.example.ui.components.SearchBarField
import com.example.ui.util.ShareUtils

private val ARTICLE_CATEGORIES = listOf("All", "Newsletter", "CSC Circular", "Cyber Safety", "Hardware Guide", "AI & Tools")
private val PRODUCT_CATEGORIES = listOf("All", "Mobile Accessories", "Biometrics", "Laptops", "Printers", "Networking", "Power & UPS")

@Composable
fun TechGearScreen(
    state: SaiUiState,
    viewModel: SaiViewModel,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val query = state.searchQuery.trim().lowercase()
    val subTab = state.techSubTab

    val filteredArticles = remember(state.articles, query, state.articleCategoryFilter) {
        state.articles.filter { article ->
            val matchesCat = state.articleCategoryFilter == "All" ||
                article.category.equals(state.articleCategoryFilter, ignoreCase = true)
            val matchesQuery = query.isEmpty() ||
                article.title.lowercase().contains(query) ||
                article.subtitle.lowercase().contains(query) ||
                article.bodyParagraphs.lowercase().contains(query)
            matchesCat && matchesQuery
        }
    }

    val filteredProducts = remember(state.products, query, state.productCategoryFilter) {
        state.products.filter { product ->
            val matchesCat = state.productCategoryFilter == "All" ||
                product.category.equals(state.productCategoryFilter, ignoreCase = true)
            val matchesQuery = query.isEmpty() ||
                product.name.lowercase().contains(query) ||
                product.brand.lowercase().contains(query) ||
                product.summary.lowercase().contains(query) ||
                product.bestFor.lowercase().contains(query)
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
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (subTab == TechSubTab.NEWS) "Tech News & Newsletter" else "Products, Mobile & Offers",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (subTab == TechSubTab.NEWS) {
                            "Weekly briefs, CSC tech circulars & practical digital safety notes"
                        } else {
                            "Mobile accessories deals, chargers, earbuds, laptops & CSC gear"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Segmented switcher between Newsletter and Products
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TechSubTab.entries.forEach { tab ->
                            val selected = tab == subTab
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.selectTechSubTab(tab) }
                                    .testTag("tech_subtab_${tab.name.lowercase()}"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                                ) {
                                    Icon(
                                        imageVector = if (tab == TechSubTab.NEWS) Icons.Filled.Newspaper else Icons.Filled.Devices,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (tab == TechSubTab.NEWS) {
                                            "Newsletter (${state.articles.size})"
                                        } else {
                                            "Products (${state.products.size})"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SearchBarField(
                    query = state.searchQuery,
                    onQueryChange = viewModel::updateSearchQuery,
                    hint = stringResource(id = R.string.search_hint_tech)
                )
            }

            if (subTab == TechSubTab.NEWS) {
                item {
                    FilterChipRow(
                        categories = ARTICLE_CATEGORIES,
                        selectedCategory = state.articleCategoryFilter,
                        onSelect = viewModel::setArticleCategory
                    )
                }

                if (filteredArticles.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = stringResource(id = R.string.empty_search_title),
                            subtitle = stringResource(id = R.string.empty_search_subtitle),
                            icon = Icons.Outlined.Newspaper,
                            actionLabel = "Reset Filters",
                            onAction = {
                                viewModel.updateSearchQuery("")
                                viewModel.setArticleCategory("All")
                            }
                        )
                    }
                } else {
                    items(filteredArticles, key = { it.id }) { article ->
                        ArticleCard(
                            article = article,
                            onClick = { viewModel.openDetail(DetailDestination.ArticleDetail(article.id)) },
                            onBookmark = { viewModel.toggleArticleBookmark(article) },
                            onShare = {
                                ShareUtils.shareText(
                                    context,
                                    article.title,
                                    "${article.editionLabel}: ${article.title}\n${article.subtitle}\nShared via Sai Computers & Technology"
                                )
                            }
                        )
                    }
                }

                item {
                    NewsletterSubscribeCard(
                        subscription = state.subscription,
                        onSubscribe = viewModel::subscribeNewsletter,
                        onUnsubscribe = viewModel::unsubscribeNewsletter
                    )
                }
            } else {
                item {
                    FilterChipRow(
                        categories = PRODUCT_CATEGORIES,
                        selectedCategory = state.productCategoryFilter,
                        onSelect = viewModel::setProductCategory
                    )
                }

                if (filteredProducts.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = stringResource(id = R.string.empty_search_title),
                            subtitle = stringResource(id = R.string.empty_search_subtitle),
                            icon = Icons.Outlined.Devices,
                            actionLabel = "Reset Filters",
                            onAction = {
                                viewModel.updateSearchQuery("")
                                viewModel.setProductCategory("All")
                            }
                        )
                    }
                } else {
                    items(filteredProducts, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            onClick = { viewModel.openDetail(DetailDestination.ProductDetail(product.id)) },
                            onBookmark = { viewModel.toggleProductBookmark(product) },
                            onShare = {
                                ShareUtils.shareText(
                                    context,
                                    product.name,
                                    "${product.name} (${product.priceDisplay})\n${product.highlightTag} • Best for ${product.bestFor}\n${product.summary}\nShared via Sai Computers & Technology"
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
