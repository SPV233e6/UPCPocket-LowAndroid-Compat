package com.upcpocket.app.weizhen

import android.net.Uri

internal object WeizhenEdition {
    private const val SCHOOL_CAS = "cas.upc.edu.cn"
    private const val INSTITUTION_SSO = "upcsso.zhihuishu.com"
    private const val INSTITUTION_AUTHORIZATION_PATH = "/authorize"

    fun isSchoolSignInResource(uri: Uri) = uri.encodedAuthority == SCHOOL_CAS
    fun isSchoolSignIn(uri: Uri) = isSchoolSignInResource(uri)
    fun canUpgradeSchoolSignIn(uri: Uri) = isSchoolCasLogin(uri) && hasInstitutionService(uri)

    private fun isSchoolCasLogin(uri: Uri): Boolean =
        uri.encodedAuthority == SCHOOL_CAS && uri.encodedPath == "/cas/login"

    private fun hasInstitutionService(uri: Uri): Boolean {
        val query = uri.encodedQuery ?: return false
        if (';' in query) return false
        val service = query.split('&').singleOrNull { Uri.decode(it.substringBefore('=')) == "service" } ?: return false
        val callback = Uri.parse(Uri.decode(service.substringAfter('=', "")))
        return (callback.scheme == "http" || callback.scheme == "https") &&
            callback.encodedAuthority == INSTITUTION_SSO && callback.encodedPath == INSTITUTION_AUTHORIZATION_PATH &&
            callback.encodedFragment == null
    }
}
