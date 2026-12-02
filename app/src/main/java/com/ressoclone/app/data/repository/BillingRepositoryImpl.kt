package com.ressoclone.app.data.repository

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.SkuDetails
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import kotlinx.coroutines.flow.awaitClose

class BillingRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val scope: CoroutineScope
) : BillingRepository, PurchasesUpdatedListener {

    private var hostActivity: java.lang.ref.WeakReference<Activity>? = null

    override fun setHostActivity(activity: Activity?) {
        hostActivity = if (activity != null) java.lang.ref.WeakReference(activity) else null
    }

    private val billingClient by lazy {
        BillingClient.newBuilder(context)
            .setListener(this)
            .enablePendingPurchases()
            .build()
    }

    override fun initBillingClient(): Flow<BillingResult> = callbackFlow {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                trySend(billingResult)
            }

            override fun onBillingServiceDisconnected() {
                trySend(BillingResult.newBuilder()
                    .setResponseCode(BillingClient.BillingResponseCode.SERVICE_DISCONNECTED)
                    .setDebugMessage("Service disconnected")
                    .build())
            }
        })
        awaitClose {}
    }

    override fun querySubscriptions(): Flow<List<SkuDetails>> = callbackFlow {
        val skuList = listOf("resso_vip_monthly", "resso_vip_yearly")
        val params = com.android.billingclient.api.SkuDetailsParams.newBuilder()
            .setSkusList(skuList)
            .setType(BillingClient.SkuType.SUBS)
            .build()

        billingClient.querySkuDetailsAsync(params) { billingResult, skuDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                trySend(skuDetailsList ?: emptyList())
            } else {
                trySend(emptyList())
            }
        }
        awaitClose {}
    }

    override fun purchaseSubscription(skuDetails: SkuDetails): Flow<BillingResult> = callbackFlow {
        val activity = hostActivity?.get()
        if (activity == null) {
            trySend(
                BillingResult.newBuilder()
                    .setResponseCode(BillingClient.BillingResponseCode.ERROR)
                    .setDebugMessage("No host activity available for the billing flow")
                    .build()
            )
            awaitClose {}
            return@callbackFlow
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setSkuDetails(skuDetails)
            .build()

        billingClient.launchSubscriptionPurchaseFlow(activity, flowParams) { billingResult, _ ->
            trySend(billingResult)
        }
        awaitClose {}
    }

    override fun consumePurchase(purchaseToken: String): Flow<BillingResult> = callbackFlow {
        val consumeParams = ConsumeParams.newBuilder()
            .setPurchaseToken(purchaseToken)
            .build()

        billingClient.consumeAsync(consumeParams) { billingResult, _ ->
            trySend(billingResult)
        }
        awaitClose {}
    }

    override fun getPurchases(): Flow<List<Purchase>> = callbackFlow {
        val result = billingClient.queryPurchases(BillingClient.SkuType.SUBS)
        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
            trySend(result.purchasesList ?: emptyList())
        } else {
            trySend(emptyList())
        }
        awaitClose {}
    }

    override fun isPremium(): Flow<Boolean> = callbackFlow {
        val purchases = billingClient.queryPurchases(BillingClient.SkuType.SUBS)
        val isPremium = purchases.responseCode == BillingClient.BillingResponseCode.OK &&
            purchases.purchasesList?.isNotEmpty() == true
        trySend(isPremium)
        awaitClose {}
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        // Handle purchase updates
    }

    override fun end() {
        billingClient.endConnection()
    }
}
