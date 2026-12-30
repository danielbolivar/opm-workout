package com.opmworkout.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private object AndroidHttpClient : HttpPlatformClient {
    override suspend fun get(
        url: String,
        headers: Map<String, String>,
    ): HttpResponseData = withContext(Dispatchers.IO) {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
            instanceFollowRedirects = true
            headers.forEach { (key, value) -> setRequestProperty(key, value) }
        }
        try {
            val statusCode = connection.responseCode
            val stream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            HttpResponseData(statusCode = statusCode, body = body)
        } finally {
            connection.disconnect()
        }
    }
}

actual fun createPlatformHttpClient(): HttpPlatformClient = AndroidHttpClient
