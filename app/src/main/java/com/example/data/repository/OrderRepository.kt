package com.example.data.repository

import com.example.data.database.CompletedOrder
import com.example.data.database.CompletedOrderDao
import kotlinx.coroutines.flow.Flow

class OrderRepository(private val completedOrderDao: CompletedOrderDao) {
    val allOrders: Flow<List<CompletedOrder>> = completedOrderDao.getAllCompletedOrders()
    val totalRiderEarnings: Flow<Double?> = completedOrderDao.getTotalRiderEarnings()
    val totalCustomerSavings: Flow<Double?> = completedOrderDao.getTotalCustomerSavings()

    suspend fun insertOrder(order: CompletedOrder): Long {
        return completedOrderDao.insertOrder(order)
    }

    suspend fun clearAllOrders() {
        completedOrderDao.deleteAllOrders()
    }
}
