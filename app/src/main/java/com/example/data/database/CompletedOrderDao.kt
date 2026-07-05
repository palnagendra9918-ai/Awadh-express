package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletedOrderDao {
    @Query("SELECT * FROM completed_orders ORDER BY timestamp DESC")
    fun getAllCompletedOrders(): Flow<List<CompletedOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: CompletedOrder): Long

    @Query("DELETE FROM completed_orders")
    suspend fun deleteAllOrders()

    @Query("SELECT SUM(riderEarnings) FROM completed_orders WHERE status = 'COMPLETED'")
    fun getTotalRiderEarnings(): Flow<Double?>

    @Query("SELECT SUM(competitorFare - customerFare) FROM completed_orders WHERE status = 'COMPLETED'")
    fun getTotalCustomerSavings(): Flow<Double?>
}
