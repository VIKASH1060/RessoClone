package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.android.billingclient.api.SkuDetails
import com.ressoclone.app.data.repository.BillingRepository
import kotlinx.coroutines.flow.Flow

class QuerySubscriptions @Inject constructor(private val repository: BillingRepository) {
    fun invoke(): Flow<List<SkuDetails>> = repository.querySubscriptions()
}
