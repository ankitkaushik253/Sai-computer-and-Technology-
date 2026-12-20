package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.CscServiceEntity
import com.example.data.model.JobListingEntity
import com.example.data.model.NewsArticleEntity
import com.example.data.model.NewsletterSubscriptionEntity
import com.example.data.model.ProductNewsEntity
import com.example.data.model.ServiceRequestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // Jobs
    @Query("SELECT * FROM jobs ORDER BY sortOrder ASC")
    fun observeJobs(): Flow<List<JobListingEntity>>

    @Query("SELECT COUNT(*) FROM jobs")
    suspend fun countJobs(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertJobs(items: List<JobListingEntity>)

    @Query("UPDATE jobs SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setJobBookmarked(id: String, bookmarked: Boolean)

    @Query("UPDATE jobs SET isApplied = :applied WHERE id = :id")
    suspend fun setJobApplied(id: String, applied: Boolean)

    // CSC Services
    @Query("SELECT * FROM csc_services ORDER BY sortOrder ASC")
    fun observeCscServices(): Flow<List<CscServiceEntity>>

    @Query("SELECT COUNT(*) FROM csc_services")
    suspend fun countCscServices(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCscServices(items: List<CscServiceEntity>)

    @Query("UPDATE csc_services SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setCscBookmarked(id: String, bookmarked: Boolean)

    @Query("UPDATE csc_services SET checkedDocsCsv = :csv WHERE id = :id")
    suspend fun updateCscCheckedDocs(id: String, csv: String)

    // Articles / Newsletters
    @Query("SELECT * FROM articles ORDER BY sortOrder ASC")
    fun observeArticles(): Flow<List<NewsArticleEntity>>

    @Query("SELECT COUNT(*) FROM articles")
    suspend fun countArticles(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertArticles(items: List<NewsArticleEntity>)

    @Query("UPDATE articles SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setArticleBookmarked(id: String, bookmarked: Boolean)

    // Products
    @Query("SELECT * FROM products ORDER BY sortOrder ASC")
    fun observeProducts(): Flow<List<ProductNewsEntity>>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun countProducts(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProducts(items: List<ProductNewsEntity>)

    @Query("UPDATE products SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setProductBookmarked(id: String, bookmarked: Boolean)

    // Service Requests
    @Query("SELECT * FROM service_requests ORDER BY createdAt DESC")
    fun observeServiceRequests(): Flow<List<ServiceRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceRequest(request: ServiceRequestEntity)

    @Query("UPDATE service_requests SET status = :status WHERE id = :id")
    suspend fun updateRequestStatus(id: Int, status: String)

    @Query("DELETE FROM service_requests WHERE id = :id")
    suspend fun deleteServiceRequest(id: Int)

    // Newsletter Subscription
    @Query("SELECT * FROM newsletter_subscription WHERE id = 1")
    fun observeSubscription(): Flow<NewsletterSubscriptionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSubscription(subscription: NewsletterSubscriptionEntity)

    @Query("DELETE FROM newsletter_subscription WHERE id = 1")
    suspend fun deleteSubscription()
}
