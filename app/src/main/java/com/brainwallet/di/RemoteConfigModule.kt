package com.brainwallet.di

import com.brainwallet.data.repository.FirebaseRemoteConfigRepository
import com.brainwallet.data.source.RemoteConfigSource
import org.koin.dsl.module

val remoteConfigModule = module {
    single<RemoteConfigSource> { FirebaseRemoteConfigRepository(get()) }
}
