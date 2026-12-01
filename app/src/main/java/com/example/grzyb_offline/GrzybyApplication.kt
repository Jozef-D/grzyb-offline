package com.example.grzyb_offline

import android.app.Application
import com.example.grzyb_offline.data.api.ServerApi
import com.example.grzyb_offline.data.api.buildHttpClient
import com.example.grzyb_offline.di.AppContainer
import io.ktor.client.engine.okhttp.OkHttp

class GrzybyApplication : Application() {
    lateinit var container: AppContainer
        private set
        private val httpClient = buildHttpClient(OkHttp.create())

        val serverApi = ServerApi(httpClient, baseUrl = "http://grzyb-online.duckdns.org")



    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}