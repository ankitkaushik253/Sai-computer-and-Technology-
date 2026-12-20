package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AudienceMode(val label: String) {
    ALL("All"),
    CUSTOMER("Customer"),
    CSC_VLE("CSC VLE")
}

enum class AppTab(val label: String) {
    HOME("Home"),
    JOBS("Jobs"),
    CSC("CSC Hub"),
    TECH("Tech & Gear")
}

enum class TechSubTab(val label: String) {
    NEWS("Newsletter"),
    PRODUCTS("Products")
}

@Entity(tableName = "jobs")
data class JobListingEntity(
    @PrimaryKey val id: String,
    val title: String,
    val organization: String,
    val category: String, // Govt, CSC VLE, IT & Tech, Banking
    val audience: String, // ALL, CUSTOMER, CSC_VLE
    val location: String,
    val salary: String,
    val qualification: String,
    val deadline: String,
    val isUrgent: Boolean,
    val vacancies: String,
    val fee: String,
    val postedDate: String,
    val summary: String,
    val eligibilityPoints: String, // newline-separated
    val requiredDocs: String, // newline-separated
    val howToApply: String, // newline-separated
    val portalUrl: String,
    val isBookmarked: Boolean = false,
    val isApplied: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "csc_services")
data class CscServiceEntity(
    @PrimaryKey val id: String,
    val code: String,
    val title: String,
    val category: String, // Identity & KYC, Govt Schemes, Banking & AePS, Certificates, Utility & Travel, Education
    val statusBadge: String, // Active, New Circular, Updated Portal
    val processingTime: String,
    val officialFee: String,
    val vleCommission: String,
    val summary: String,
    val requiredDocs: String, // newline-separated
    val processSteps: String, // newline-separated
    val vleTip: String,
    val checkedDocsCsv: String = "", // comma-separated indices checked by user
    val isBookmarked: Boolean = false,
    val sortOrder: Int = 0
) {
    fun documentList(): List<String> = requiredDocs.split("\n").filter { it.isNotBlank() }
    fun checkedDocIndices(): Set<Int> =
        checkedDocsCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
}

@Entity(tableName = "articles")
data class NewsArticleEntity(
    @PrimaryKey val id: String,
    val editionLabel: String, // e.g., "Issue #42" or "Tech Guide"
    val title: String,
    val subtitle: String,
    val category: String, // Newsletter, CSC Circular, Cyber Safety, AI & Tools, Hardware Guide
    val audience: String, // ALL, CUSTOMER, CSC_VLE
    val author: String,
    val publishedDate: String,
    val readTimeMinutes: Int,
    val imageKey: String, // hero, tech_news, csc_services, products_gear
    val isFeatured: Boolean,
    val bodyParagraphs: String, // separated by "\n\n"
    val keyTakeaways: String, // newline-separated
    val isBookmarked: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "products")
data class ProductNewsEntity(
    @PrimaryKey val id: String,
    val name: String,
    val brand: String,
    val category: String, // Laptops, Biometrics, Printers, Networking, Power & UPS
    val priceDisplay: String,
    val previousPrice: String,
    val availability: String, // In Stock, New Launch, Hot Deal, Restocking
    val bestFor: String, // e.g., "CSC Counter", "Students & Office"
    val rating: String,
    val highlightTag: String,
    val summary: String,
    val specs: String, // "Label: Value" per line
    val imageKey: String,
    val offerBadge: String = "",
    val offerDetails: String = "",
    val isBookmarked: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "service_requests")
data class ServiceRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tokenCode: String,
    val serviceId: String,
    val serviceTitle: String,
    val customerName: String,
    val customerPhone: String,
    val notes: String,
    val status: String, // Queued, In Progress, Ready
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "newsletter_subscription")
data class NewsletterSubscriptionEntity(
    @PrimaryKey val id: Int = 1,
    val contact: String,
    val wantJobs: Boolean,
    val wantCscAlerts: Boolean,
    val wantTechNews: Boolean,
    val wantProducts: Boolean,
    val subscribedAt: Long = System.currentTimeMillis()
)

sealed interface DetailDestination {
    data class JobDetail(val jobId: String) : DetailDestination
    data class CscDetail(val serviceId: String) : DetailDestination
    data class ArticleDetail(val articleId: String) : DetailDestination
    data class ProductDetail(val productId: String) : DetailDestination
    data object SavedHub : DetailDestination
}
