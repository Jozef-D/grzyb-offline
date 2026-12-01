package com.example.grzyb_offline.di

import android.content.Context
import androidx.room.Room
import com.example.grzyb_offline.data.api.ServerApi
import com.example.grzyb_offline.data.api.buildHttpClient
import com.example.grzyb_offline.data.atlas.AtlasDatabase
import com.example.grzyb_offline.data.atlas.AtlasRepository
import com.example.grzyb_offline.data.history.HistoryDatabase
import com.example.grzyb_offline.data.history.HistoryRepository
import com.example.grzyb_offline.data.image.PhotoStore
import com.example.grzyb_offline.data.local.LocalEngine
import com.example.grzyb_offline.domain.Classificator
import io.ktor.client.engine.okhttp.OkHttp

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val historyDb = Room.databaseBuilder(appContext, HistoryDatabase::class.java, "history.db")
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
    val historyRepository = HistoryRepository(historyDb.historyDao())

    private val atlasDb = Room.databaseBuilder(appContext, AtlasDatabase::class.java, "atlas.db")
        .createFromAsset("atlas/atlas.sqlite")
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
    val atlasRepository = AtlasRepository(atlasDb.atlasDao())

    private val httpClient = buildHttpClient(OkHttp.create())
    val serverApi = ServerApi(httpClient, baseUrl = "http://grzyb-online.duckdns.org")

    val localEngine = LocalEngine(appContext)

    val photoStore = PhotoStore(appContext)
    val classificator = Classificator(
        local = localEngine,
        remote = serverApi,
        atlas = atlasRepository,
        history = historyRepository,
    )
}