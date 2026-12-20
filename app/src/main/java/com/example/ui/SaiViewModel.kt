package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AppTab
import com.example.data.model.AudienceMode
import com.example.data.model.CscServiceEntity
import com.example.data.model.DetailDestination
import com.example.data.model.JobListingEntity
import com.example.data.model.NewsArticleEntity
import com.example.data.model.NewsletterSubscriptionEntity
import com.example.data.model.ProductNewsEntity
import com.example.data.model.ServiceRequestEntity
import com.example.data.model.TechSubTab
import com.example.data.repository.SaiRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SaiUiState(
    val isLoading: Boolean = true,
    val activeTab: AppTab = AppTab.HOME,
    val techSubTab: TechSubTab = TechSubTab.NEWS,
    val audienceMode: AudienceMode = AudienceMode.ALL,
    val darkThemeOverride: Boolean? = null,
    val searchQuery: String = "",
    val jobCategoryFilter: String = "All",
    val cscCategoryFilter: String = "All",
    val articleCategoryFilter: String = "All",
    val productCategoryFilter: String = "All",
    val jobs: List<JobListingEntity> = emptyList(),
    val cscServices: List<CscServiceEntity> = emptyList(),
    val articles: List<NewsArticleEntity> = emptyList(),
    val products: List<ProductNewsEntity> = emptyList(),
    val serviceRequests: List<ServiceRequestEntity> = emptyList(),
    val subscription: NewsletterSubscriptionEntity? = null,
    val detailStack: List<DetailDestination> = emptyList(),
    val requestTargetService: CscServiceEntity? = null
) {
    val currentDetail: DetailDestination? get() = detailStack.lastOrNull()

    val savedCount: Int
        get() = jobs.count { it.isBookmarked } +
            cscServices.count { it.isBookmarked } +
            articles.count { it.isBookmarked } +
            products.count { it.isBookmarked } +
            serviceRequests.size

    val urgentJobCount: Int get() = jobs.count { it.isUrgent }
}

private data class FilterState(
    val activeTab: AppTab = AppTab.HOME,
    val techSubTab: TechSubTab = TechSubTab.NEWS,
    val audienceMode: AudienceMode = AudienceMode.ALL,
    val darkThemeOverride: Boolean? = null,
    val searchQuery: String = "",
    val jobCategoryFilter: String = "All",
    val cscCategoryFilter: String = "All",
    val articleCategoryFilter: String = "All",
    val productCategoryFilter: String = "All",
    val detailStack: List<DetailDestination> = emptyList(),
    val requestTargetService: CscServiceEntity? = null,
    val isSeeded: Boolean = false
)

class SaiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SaiRepository(AppDatabase.getInstance(application).appDao())
    private val filterState = MutableStateFlow(FilterState())

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    val uiState: StateFlow<SaiUiState> = combine(
        repository.jobs,
        repository.cscServices,
        repository.articles,
        repository.products,
        repository.serviceRequests,
        repository.subscription,
        filterState
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val jobs = args[0] as List<JobListingEntity>
        @Suppress("UNCHECKED_CAST")
        val csc = args[1] as List<CscServiceEntity>
        @Suppress("UNCHECKED_CAST")
        val articles = args[2] as List<NewsArticleEntity>
        @Suppress("UNCHECKED_CAST")
        val products = args[3] as List<ProductNewsEntity>
        @Suppress("UNCHECKED_CAST")
        val requests = args[4] as List<ServiceRequestEntity>
        val sub = args[5] as NewsletterSubscriptionEntity?
        val f = args[6] as FilterState

        SaiUiState(
            isLoading = !f.isSeeded && jobs.isEmpty(),
            activeTab = f.activeTab,
            techSubTab = f.techSubTab,
            audienceMode = f.audienceMode,
            darkThemeOverride = f.darkThemeOverride,
            searchQuery = f.searchQuery,
            jobCategoryFilter = f.jobCategoryFilter,
            cscCategoryFilter = f.cscCategoryFilter,
            articleCategoryFilter = f.articleCategoryFilter,
            productCategoryFilter = f.productCategoryFilter,
            jobs = jobs,
            cscServices = csc,
            articles = articles,
            products = products,
            serviceRequests = requests,
            subscription = sub,
            detailStack = f.detailStack,
            requestTargetService = f.requestTargetService
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SaiUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            filterState.update { it.copy(isSeeded = true) }
        }
    }

    fun selectTab(tab: AppTab) {
        filterState.update {
            it.copy(
                activeTab = tab,
                searchQuery = "",
                detailStack = emptyList()
            )
        }
    }

    fun openTechProducts(category: String = "All") {
        filterState.update {
            it.copy(
                activeTab = AppTab.TECH,
                techSubTab = TechSubTab.PRODUCTS,
                productCategoryFilter = category,
                detailStack = emptyList()
            )
        }
    }

    fun openMobileAccessories() = openTechProducts("Mobile Accessories")

    fun openTechNews() {
        filterState.update {
            it.copy(
                activeTab = AppTab.TECH,
                techSubTab = TechSubTab.NEWS,
                detailStack = emptyList()
            )
        }
    }

    fun selectTechSubTab(subTab: TechSubTab) {
        filterState.update { it.copy(techSubTab = subTab) }
    }

    fun selectAudience(mode: AudienceMode) {
        filterState.update { it.copy(audienceMode = mode) }
    }

    fun toggleDarkTheme(currentlyDark: Boolean) {
        filterState.update { it.copy(darkThemeOverride = !currentlyDark) }
    }

    fun updateSearchQuery(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun setJobCategory(category: String) {
        filterState.update { it.copy(jobCategoryFilter = category) }
    }

    fun setCscCategory(category: String) {
        filterState.update { it.copy(cscCategoryFilter = category) }
    }

    fun setArticleCategory(category: String) {
        filterState.update { it.copy(articleCategoryFilter = category) }
    }

    fun setProductCategory(category: String) {
        filterState.update { it.copy(productCategoryFilter = category) }
    }

    fun openDetail(destination: DetailDestination) {
        filterState.update { it.copy(detailStack = it.detailStack + destination) }
    }

    fun navigateBack(): Boolean {
        val current = filterState.value.detailStack
        return if (current.isNotEmpty()) {
            filterState.update { it.copy(detailStack = it.detailStack.dropLast(1)) }
            true
        } else {
            false
        }
    }

    fun openServiceRequestSheet(service: CscServiceEntity) {
        filterState.update { it.copy(requestTargetService = service) }
    }

    fun dismissServiceRequestSheet() {
        filterState.update { it.copy(requestTargetService = null) }
    }

    fun toggleJobBookmark(job: JobListingEntity) {
        viewModelScope.launch {
            repository.toggleJobBookmark(job)
            _events.emit(if (!job.isBookmarked) "Job saved for offline access" else "Removed from saved")
        }
    }

    fun toggleJobApplied(job: JobListingEntity) {
        viewModelScope.launch {
            repository.toggleJobApplied(job)
            _events.emit(if (!job.isApplied) "Marked as Applied / Tracking" else "Application status cleared")
        }
    }

    fun toggleCscBookmark(service: CscServiceEntity) {
        viewModelScope.launch {
            repository.toggleCscBookmark(service)
            _events.emit(if (!service.isBookmarked) "Service checklist saved" else "Removed from saved")
        }
    }

    fun toggleCscDocChecked(service: CscServiceEntity, index: Int) {
        viewModelScope.launch {
            repository.toggleCscDocChecked(service, index)
        }
    }

    fun clearCscDocChecks(serviceId: String) {
        viewModelScope.launch {
            repository.clearCscDocChecks(serviceId)
        }
    }

    fun toggleArticleBookmark(article: NewsArticleEntity) {
        viewModelScope.launch {
            repository.toggleArticleBookmark(article)
            _events.emit(if (!article.isBookmarked) "Newsletter saved" else "Removed from saved")
        }
    }

    fun toggleProductBookmark(product: ProductNewsEntity) {
        viewModelScope.launch {
            repository.toggleProductBookmark(product)
            _events.emit(if (!product.isBookmarked) "Product added to shortlist" else "Removed from shortlist")
        }
    }

    fun submitServiceRequest(
        service: CscServiceEntity,
        name: String,
        phone: String,
        notes: String
    ) {
        viewModelScope.launch {
            val token = repository.logServiceRequest(
                serviceId = service.id,
                serviceTitle = service.title,
                customerName = name,
                customerPhone = phone,
                notes = notes
            )
            filterState.update { it.copy(requestTargetService = null) }
            _events.emit("Service request logged • Token $token")
        }
    }

    fun cycleRequestStatus(request: ServiceRequestEntity) {
        viewModelScope.launch {
            repository.cycleRequestStatus(request)
        }
    }

    fun deleteServiceRequest(id: Int) {
        viewModelScope.launch {
            repository.deleteServiceRequest(id)
            _events.emit("Request deleted")
        }
    }

    fun subscribeNewsletter(
        contact: String,
        wantJobs: Boolean,
        wantCscAlerts: Boolean,
        wantTechNews: Boolean,
        wantProducts: Boolean
    ) {
        viewModelScope.launch {
            repository.saveNewsletterSubscription(
                contact = contact,
                wantJobs = wantJobs,
                wantCscAlerts = wantCscAlerts,
                wantTechNews = wantTechNews,
                wantProducts = wantProducts
            )
            _events.emit("Subscribed to Sai Weekly Tech Brief")
        }
    }

    fun unsubscribeNewsletter() {
        viewModelScope.launch {
            repository.removeSubscription()
            _events.emit("Newsletter preferences cleared")
        }
    }

    fun showToast(message: String) {
        viewModelScope.launch {
            _events.emit(message)
        }
    }
}
