package com.opmworkout.platform

data class HttpResponseData(
    val statusCode: Int,
    val body: String,
)

interface HttpPlatformClient {
    suspend fun get(
        url: String,
        headers: Map<String, String> = emptyMap(),
    ): HttpResponseData
}

expect fun createPlatformHttpClient(): HttpPlatformClient
