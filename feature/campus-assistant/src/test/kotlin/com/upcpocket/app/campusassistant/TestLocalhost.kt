package com.upcpocket.app.campusassistant

import okhttp3.mockwebserver.MockWebServer

// Avoid reverse DNS aliases for 127.0.0.1 that do not match our test certificate.
internal fun MockWebServer.localUrl(path: String) =
    url(path).newBuilder().host("127.0.0.1").build()
