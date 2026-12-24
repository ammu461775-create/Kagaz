package ai.kagaz.app.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import ai.kagaz.app.Lang

class Billing(private val ctx: Context) : PurchasesUpdatedListener {

    companion object { const val PRO = "kagaz_pro" }

    private val client: BillingClient = BillingClient.newBuilder(ctx)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    fun start() {
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(r: BillingResult) {
                if (r.responseCode == BillingClient.BillingResponseCode.OK) refresh()
            }
            override fun onBillingServiceDisconnected() {}
        })
    }

    fun refresh() {
        val q = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP).build()
        client.queryPurchasesAsync(q) { _, list ->
            setPro(list.any { it.products.contains(PRO) && it.purchaseState == Purchase.PurchaseState.PURCHASED })
        }
    }

    fun buy(activity: Activity) {
        client.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder()
                .setProductList(listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRO)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )).build()
        ) { billingResult, productDetailsResult ->
            if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) return@queryProductDetailsAsync
            val details = productDetailsResult.productDetailsList.firstOrNull() ?: return@queryProductDetailsAsync
            val flow = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(details).build()
                )).build()
            client.launchBillingFlow(activity, flow)
        }
    }

    override fun onPurchasesUpdated(r: BillingResult, purchases: MutableList<Purchase>?) {
        if (r.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            purchases.forEach {
                if (it.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    if (!it.isAcknowledged) {
                        val params = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(it.purchaseToken)
                            .build()
                        client.acknowledgePurchase(params) { _ -> }
                    }
                    setPro(true)
                }
            }
        }
    }

    private fun setPro(v: Boolean) {
        ctx.getSharedPreferences(Lang.PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(Lang.KEY_PRO, v).apply()
    }
}
