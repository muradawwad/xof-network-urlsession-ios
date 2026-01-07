package com.xof.network.urlsession

import com.xof.network.*
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.cinterop.*
import platform.Foundation.*
import platform.darwin.NSObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * iOS-only adapter implementing `com.xof.network.HttpClient` using NSURLSession.
 */
class UrlSessionHttpClientAdapter(
    private val session: NSURLSession = NSURLSession.sharedSession,
) : com.xof.network.HttpClient {

    override suspend fun execute(request: HttpRequest, config: NetworkConfig): HttpResponse {
        try {
            requireAllowedHost(request.url, config)

            val nsUrl = NSURL(string = request.url) ?: throw NetworkException.Transport("Invalid URL: ${request.url}")
            val req = NSMutableURLRequest.requestWithURL(nsUrl)
            req.HTTPMethod = when (request.method) {
                HttpMethod.GET -> "GET"
                HttpMethod.POST -> "POST"
                HttpMethod.PUT -> "PUT"
                HttpMethod.DELETE -> "DELETE"
            }

            // headers
            val merged = config.defaultHeaders + request.headers
            merged.forEach { (k, v) -> req.setValue(v, forHTTPHeaderField = k) }

            request.body?.let { req.HTTPBody = it.toNSData() }

            val (data, response) = perform(req)
            val http = response as? NSHTTPURLResponse
            val status = http?.statusCode?.toInt() ?: 0

            val bytes = data?.toByteArray() ?: ByteArray(0)

            if (status !in 200..299) {
                val preview = bytes.decodeToString().take(512).ifBlank { null }
                throw NetworkException.HttpFailure(statusCode = status, url = request.url, bodyPreview = preview)
            }

            val headers = (http?.allHeaderFields as? Map<*, *>)
                ?.mapNotNull { (k, v) ->
                    val key = k?.toString() ?: return@mapNotNull null
                    val value = v?.toString() ?: return@mapNotNull null
                    key to value
                }
                ?.toMap()
                ?: emptyMap()

            return HttpResponse(statusCode = status, headers = headers, body = bytes)
        } catch (e: NetworkException) {
            throw e
        } catch (t: Throwable) {
            throw NetworkException.Transport("Network error: ${t.message}", t)
        }
    }

    private suspend fun perform(req: NSURLRequest): Pair<NSData?, NSURLResponse?> {
        return suspendCancellableCoroutine { cont ->
            val task = session.dataTaskWithRequest(req) { data, response, error ->
                if (error != null) {
                    val nsError = error as? NSError
                    val errorMessage = nsError?.localizedDescription ?: "Unknown network error"
                    cont.resumeWithException(NetworkException.Transport(errorMessage, Throwable(errorMessage)))
                } else {
                    cont.resume(data to response)
                }
            }
            cont.invokeOnCancellation { task.cancel() }
            task.resume()
        }
    }
}

object UrlSessionClientFactory {
    fun create(config: NetworkConfig): com.xof.network.HttpClient {
        return UrlSessionHttpClientAdapter()
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ByteArray.toNSData(): NSData {
    return usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = this.size.toULong())
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val length = this.length.toInt()
    if (length <= 0) return ByteArray(0)
    
    val byteArray = ByteArray(length)
    byteArray.usePinned { pinned ->
        this@toByteArray.getBytes(pinned.addressOf(0), length = this@toByteArray.length)
    }
    return byteArray
}
