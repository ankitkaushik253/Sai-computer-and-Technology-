package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CscServiceEntity
import com.example.data.model.JobListingEntity
import com.example.data.model.NewsArticleEntity
import com.example.data.model.NewsletterSubscriptionEntity
import com.example.data.model.ProductNewsEntity
import com.example.data.model.ServiceRequestEntity

@Database(
    entities = [
        JobListingEntity::class,
        CscServiceEntity::class,
        NewsArticleEntity::class,
        ProductNewsEntity::class,
        ServiceRequestEntity::class,
        NewsletterSubscriptionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sai_computers_hub.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
