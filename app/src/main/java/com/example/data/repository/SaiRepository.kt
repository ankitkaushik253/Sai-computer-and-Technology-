package com.example.data.repository

import com.example.data.local.AppDao
import com.example.data.local.SeedData
import com.example.data.model.CscServiceEntity
import com.example.data.model.JobListingEntity
import com.example.data.model.NewsArticleEntity
import com.example.data.model.NewsletterSubscriptionEntity
import com.example.data.model.ProductNewsEntity
import com.example.data.model.ServiceRequestEntity
import kotlinx.coroutines.flow.Flow

class SaiRepository(private val dao: AppDao) {

    val jobs: Flow<List<JobListingEntity>> = dao.observeJobs()
    val cscServices: Flow<List<CscServiceEntity>> = dao.observeCscServices()
    val articles: Flow<List<NewsArticleEntity>> = dao.observeArticles()
    val products: Flow<List<ProductNewsEntity>> = dao.observeProducts()
    val serviceRequests: Flow<List<ServiceRequestEntity>> = dao.observeServiceRequests()
    val subscription: Flow<NewsletterSubscriptionEntity?> = dao.observeSubscription()

    suspend fun ensureSeeded() {
        if (dao.countJobs() == 0) dao.insertJobs(SeedData.jobs)
        if (dao.countCscServices() == 0) dao.insertCscServices(SeedData.cscServices)
        if (dao.countArticles() == 0) dao.insertArticles(SeedData.articles)
        if (dao.countProducts() == 0) dao.insertProducts(SeedData.products)
    }

    suspend fun toggleJobBookmark(job: JobListingEntity) {
        dao.setJobBookmarked(job.id, !job.isBookmarked)
    }

    suspend fun toggleJobApplied(job: JobListingEntity) {
        dao.setJobApplied(job.id, !job.isApplied)
    }

    suspend fun toggleCscBookmark(service: CscServiceEntity) {
        dao.setCscBookmarked(service.id, !service.isBookmarked)
    }

    suspend fun toggleCscDocChecked(service: CscServiceEntity, docIndex: Int) {
        val current = service.checkedDocIndices().toMutableSet()
        if (!current.add(docIndex)) {
            current.remove(docIndex)
        }
        val csv = current.sorted().joinToString(",")
        dao.updateCscCheckedDocs(service.id, csv)
    }

    suspend fun clearCscDocChecks(serviceId: String) {
        dao.updateCscCheckedDocs(serviceId, "")
    }

    suspend fun toggleArticleBookmark(article: NewsArticleEntity) {
        dao.setArticleBookmarked(article.id, !article.isBookmarked)
    }

    suspend fun toggleProductBookmark(product: ProductNewsEntity) {
        dao.setProductBookmarked(product.id, !product.isBookmarked)
    }

    suspend fun logServiceRequest(
        serviceId: String,
        serviceTitle: String,
        customerName: String,
        customerPhone: String,
        notes: String
    ): String {
        val codeSuffix = (1000..9999).random()
        val token = "SAI-$codeSuffix"
        dao.insertServiceRequest(
            ServiceRequestEntity(
                tokenCode = token,
                serviceId = serviceId,
                serviceTitle = serviceTitle,
                customerName = customerName.trim(),
                customerPhone = customerPhone.trim(),
                notes = notes.trim(),
                status = "Queued"
            )
        )
        return token
    }

    suspend fun cycleRequestStatus(request: ServiceRequestEntity) {
        val next = when (request.status) {
            "Queued" -> "In Progress"
            "In Progress" -> "Ready"
            else -> "Queued"
        }
        dao.updateRequestStatus(request.id, next)
    }

    suspend fun deleteServiceRequest(id: Int) {
        dao.deleteServiceRequest(id)
    }

    suspend fun saveNewsletterSubscription(
        contact: String,
        wantJobs: Boolean,
        wantCscAlerts: Boolean,
        wantTechNews: Boolean,
        wantProducts: Boolean
    ) {
        dao.saveSubscription(
            NewsletterSubscriptionEntity(
                id = 1,
                contact = contact.trim(),
                wantJobs = wantJobs,
                wantCscAlerts = wantCscAlerts,
                wantTechNews = wantTechNews,
                wantProducts = wantProducts
            )
        )
    }

    suspend fun removeSubscription() {
        dao.deleteSubscription()
    }
}
