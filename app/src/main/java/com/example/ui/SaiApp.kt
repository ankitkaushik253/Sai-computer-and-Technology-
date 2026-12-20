package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppTab
import com.example.data.model.DetailDestination
import com.example.ui.components.SaiBrandMark
import com.example.ui.components.ServiceRequestSheet
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.CscHubScreen
import com.example.ui.screens.CscServiceDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JobDetailScreen
import com.example.ui.screens.JobsScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SavedHubScreen
import com.example.ui.screens.TechGearScreen
import kotlinx.coroutines.flow.collectLatest

private data class NavItemSpec(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_ITEMS = listOf(
    NavItemSpec(AppTab.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavItemSpec(AppTab.JOBS, "Jobs", Icons.Filled.Work, Icons.Outlined.WorkOutline),
    NavItemSpec(AppTab.CSC, "CSC Hub", Icons.Filled.Badge, Icons.Outlined.Badge),
    NavItemSpec(AppTab.TECH, "Tech & Gear", Icons.Filled.Newspaper, Icons.Outlined.Newspaper)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaiApp(
    state: SaiUiState,
    viewModel: SaiViewModel,
    isDarkTheme: Boolean
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val activeDetail = state.currentDetail

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed custom app background image behind every screen
        Image(
            painter = painterResource(id = R.drawable.img_app_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isDarkTheme) {
                        Color(0xFF050C1B).copy(alpha = 0.08f)
                    } else {
                        Color(0xFFF4F7FC).copy(alpha = 0.45f)
                    }
                )
        )

        if (activeDetail != null) {
            when (activeDetail) {
                is DetailDestination.JobDetail -> {
                    val job = state.jobs.firstOrNull { it.id == activeDetail.jobId }
                    if (job != null) {
                        JobDetailScreen(
                            job = job,
                            onBack = { viewModel.navigateBack() },
                            onToggleBookmark = { viewModel.toggleJobBookmark(job) },
                            onToggleApplied = { viewModel.toggleJobApplied(job) },
                            onCopied = viewModel::showToast
                        )
                    } else {
                        viewModel.navigateBack()
                    }
                }
                is DetailDestination.CscDetail -> {
                    val service = state.cscServices.firstOrNull { it.id == activeDetail.serviceId }
                    if (service != null) {
                        CscServiceDetailScreen(
                            service = service,
                            onBack = { viewModel.navigateBack() },
                            onToggleBookmark = { viewModel.toggleCscBookmark(service) },
                            onToggleDoc = { idx -> viewModel.toggleCscDocChecked(service, idx) },
                            onClearDocs = { viewModel.clearCscDocChecks(service.id) },
                            onOpenRequestSheet = { viewModel.openServiceRequestSheet(service) },
                            onCopied = viewModel::showToast
                        )
                    } else {
                        viewModel.navigateBack()
                    }
                }
                is DetailDestination.ArticleDetail -> {
                    val article = state.articles.firstOrNull { it.id == activeDetail.articleId }
                    if (article != null) {
                        ArticleDetailScreen(
                            article = article,
                            onBack = { viewModel.navigateBack() },
                            onToggleBookmark = { viewModel.toggleArticleBookmark(article) }
                        )
                    } else {
                        viewModel.navigateBack()
                    }
                }
                is DetailDestination.ProductDetail -> {
                    val product = state.products.firstOrNull { it.id == activeDetail.productId }
                    if (product != null) {
                        ProductDetailScreen(
                            product = product,
                            onBack = { viewModel.navigateBack() },
                            onToggleBookmark = { viewModel.toggleProductBookmark(product) },
                            onCopied = viewModel::showToast
                        )
                    } else {
                        viewModel.navigateBack()
                    }
                }
                DetailDestination.SavedHub -> {
                    SavedHubScreen(
                        state = state,
                        viewModel = viewModel,
                        onBack = { viewModel.navigateBack() }
                    )
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding(),
                            containerColor = if (isDarkTheme) Color(0x78071226) else Color(0xCCFFFFFF),
                            header = {
                                Spacer(Modifier.size(8.dp))
                                SaiBrandMark()
                                Spacer(Modifier.size(8.dp))
                            }
                        ) {
                            NAV_ITEMS.forEach { item ->
                                val selected = state.activeTab == item.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            TopAppBar(
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (!useRail) {
                                            SaiBrandMark()
                                        }
                                        Column {
                                            Text(
                                                text = stringResource(id = R.string.app_name),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = stringResource(id = R.string.brand_tagline),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                },
                                actions = {
                                    IconButton(
                                        onClick = { viewModel.toggleDarkTheme(isDarkTheme) },
                                        modifier = Modifier.testTag("toggle_theme_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                            contentDescription = stringResource(id = R.string.cd_toggle_theme),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.openDetail(DetailDestination.SavedHub) },
                                        modifier = Modifier.testTag("open_saved_hub_button")
                                    ) {
                                        BadgedBox(
                                            badge = {
                                                if (state.savedCount > 0) {
                                                    Badge(
                                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                                        contentColor = MaterialTheme.colorScheme.onTertiary
                                                    ) {
                                                        Text("${state.savedCount}")
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (state.savedCount > 0) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                contentDescription = stringResource(id = R.string.action_saved),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color.Transparent
                                )
                            )
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = if (isDarkTheme) Color(0x78071226) else Color(0xCCFFFFFF),
                                    tonalElevation = 0.dp,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    NAV_ITEMS.forEach { item ->
                                        val selected = state.activeTab == item.tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(item.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = item.label,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = innerPadding.calculateTopPadding())
                        ) {
                            if (state.isLoading) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            } else {
                                Crossfade(
                                    targetState = state.activeTab,
                                    animationSpec = tween(220),
                                    label = "tab_crossfade"
                                ) { tab ->
                                    when (tab) {
                                        AppTab.HOME -> HomeScreen(state, viewModel, innerPadding)
                                        AppTab.JOBS -> JobsScreen(state, viewModel, innerPadding)
                                        AppTab.CSC -> CscHubScreen(state, viewModel, innerPadding)
                                        AppTab.TECH -> TechGearScreen(state, viewModel, innerPadding)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Global Snackbar feedback when viewing detail screens too
        if (activeDetail != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 86.dp)
            ) {
                SnackbarHost(snackbarHostState)
            }
        }

        // Service Request Bottom Sheet
        state.requestTargetService?.let { targetService ->
            ServiceRequestSheet(
                service = targetService,
                onDismiss = { viewModel.dismissServiceRequestSheet() },
                onSubmit = { name, phone, notes ->
                    viewModel.submitServiceRequest(targetService, name, phone, notes)
                }
            )
        }
    }
}
