package com.xof.network.urlsession

import com.xof.network.HttpClient

/**
 * Actual implementation lives in iosMain.
 * This class exists for consistent API usage.
 */
expect class UrlSessionHttpClient() : HttpClient {
    override suspend fun execute(request: com.xof.network.HttpRequest, config: com.xof.network.NetworkConfig): com.xof.network.HttpResponse
}
