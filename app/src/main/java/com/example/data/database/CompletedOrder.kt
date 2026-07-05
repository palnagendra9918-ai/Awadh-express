package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completed_orders")
data class CompletedOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderType: String, // "LOGISTICS" or "FOOD"
    val pickupLocation: String,
    val dropLocation: String,
    val detailText: String, // Vehicle type or food items summary
    val customerFare: Double,
    val competitorFare: Double,
    val riderEarnings: Double,
    val competitorRiderEarnings: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "COMPLETED"
)
