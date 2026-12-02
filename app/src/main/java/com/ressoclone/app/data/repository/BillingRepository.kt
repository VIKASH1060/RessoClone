package com.ressoclone.app.data.repository

import android.app.Activity
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.SkuDetails
import kotlinx.coroutines.flow.Flow

interface BillingRepository {
    fun initBillingClient(): Flow<BillingResult>
    fun querySubscriptions(): Flow<List<SkuDetails>>
    fun purchaseSubscription(skuDetails: SkuDetails): Flow<BillingResult>
    fun consumePurchase(purchaseToken: String): Flow<BillingResult>
    fun getPurchases(): Flow<List<Purchase>>
    fun isPremium(): Flow<Boolean>
    fun end()

    /** The billing flow needs a live Activity host; the UI sets it before purchasing. */
    fun setHostActivity(activity: Activity?)
}
