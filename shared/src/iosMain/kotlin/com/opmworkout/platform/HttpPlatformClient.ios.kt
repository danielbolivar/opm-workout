package com.opmworkout.platform

import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSMutableURLRequest
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSURLSession
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataTaskWithRequest
import platform.Foundation.setHTTPMethod
import platform.Foundation.setTimeoutInterval
import platform.Foundation.setValue
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private object IosHttpClient : HttpPlatformClient {
    override suspend fun get(
        url: String,
        headers: Map<String, String>,
    ): HttpResponseData = suspendCancellableCoroutine { continuation ->
        val nsUrl = NSURL.URLWithString(url)
        if (nsUrl == null) {
            continuation.resumeWithException(IllegalArgumentException("Invalid URL: $url"))
            return@suspendCancellableCoroutine
        }
        val request = NSMutableURLRequest.requestWithURL(nsUrl).apply {
            setHTTPMethod("GET")
            setTimeoutInterval(10.0)
            headers.forEach { (key, value) ->
                setValue(value, forHTTPHeaderField = key)
            }
        }
        val task = NSURLSession.sharedSession.dataTaskWithRequest(request) { data, response, error ->
            if (error != null) {
                if (continuation.isActive) {
                    continuation.resumeWithException(RuntimeException(error.localizedDescription))
                }
                return@dataTaskWithRequest
            }
            val statusCode = (response as? NSHTTPURLResponse)?.statusCode?.toInt() ?: 0
            val body = data?.let {
                NSString.create(data = it, encoding = NSUTF8StringEncoding) as? String
            }.orEmpty()
            if (continuation.isActive) {
                continuation.resume(HttpResponseData(statusCode = statusCode, body = body))
            }
        }
        continuation.invokeOnCancellation { task.cancel() }
        task.resume()
    }
}

actual fun createPlatformHttpClient(): HttpPlatformClient = IosHttpClient
