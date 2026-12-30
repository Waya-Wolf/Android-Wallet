package com.brainwallet.data.source

import com.brainwallet.data.model.CurrencyEntity
import com.brainwallet.data.model.Fee
import com.brainwallet.data.model.LtcStats
import retrofit2.http.GET

interface RemoteApiSource {

    @GET("v6/latest/USD")
    suspend fun getRates(): List<CurrencyEntity>

    @GET("ext/getsummary")
    suspend fun getLtcStats(): LtcStats

    @GET("ext/getfee")
    suspend fun getFeePerKb(): Fee
}
