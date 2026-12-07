package com.upcpocket.app.upcauth

import java.net.ProtocolException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import okhttp3.OkHttpClient

/**
 * A client for exactly one call. Try another DNS address when connecting fails,
 * but never replay HTTP after entering the network interceptor (including POST/tickets).
 * Must be created per request; the original connection pool and TLS checks are retained.
 */
fun OkHttpClient.forSingleUnreplayedRequest(): OkHttpClient {
    val enteredNetwork = AtomicBoolean(false)
    return newBuilder()
        .retryOnConnectionFailure(true)
        .callTimeout(if (callTimeoutMillis == 0) 30_000L else callTimeoutMillis.toLong(), TimeUnit.MILLISECONDS)
        .addNetworkInterceptor { chain ->
            if (!enteredNetwork.compareAndSet(false, true)) {
                throw ProtocolException("Request replay blocked")
            }
            chain.proceed(chain.request())
        }
        .build()
}
