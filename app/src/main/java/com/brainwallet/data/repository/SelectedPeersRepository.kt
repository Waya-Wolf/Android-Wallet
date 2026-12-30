package com.brainwallet.data.repository

interface SelectedPeersRepository {

    suspend fun fetchSelectedPeers(): Set<String>

    companion object {
        const val WWC3_NODES_URL = "http://5.189.147.158:3030/"
    }
}
