package com.example.lostandfoundcommunity

import android.util.Log
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

/**
 * Deletes images from Cloudinary using a signed request.
 * The API key and secret are read from local.properties (see app/build.gradle.kts),
 * so they are never committed to GitHub.
 *
 * Call deleteImage() from a background thread only.
 */
object CloudinaryHelper {

    private const val TAG = "CloudinaryDelete"
    private const val CLOUD_NAME = "rm2tl5y2"

    sealed class DeleteResult {
        object Deleted : DeleteResult()
        object NotFound : DeleteResult()
        data class Failed(val reason: String) : DeleteResult()
    }

    /**
     * Old posts may have no publicId saved, so we can rebuild it from the image URL:
     * https://res.cloudinary.com/<cloud>/image/upload/v123/abc123.jpg  ->  abc123
     */
    fun publicIdFromUrl(url: String): String {
        if (!url.contains("/upload/")) return ""
        val afterUpload = url.substringAfter("/upload/")
        val withoutVersion = afterUpload.replaceFirst(Regex("^v\\d+/"), "")
        val lastDot = withoutVersion.lastIndexOf('.')
        return if (lastDot > 0) withoutVersion.substring(0, lastDot) else withoutVersion
    }

    fun deleteImage(publicId: String): DeleteResult {

        if (publicId.isBlank()) {
            return DeleteResult.Failed("No public id for this image")
        }

        val apiKey = BuildConfig.CLOUDINARY_API_KEY
        val apiSecret = BuildConfig.CLOUDINARY_API_SECRET

        if (apiKey.isBlank() || apiSecret.isBlank()) {
            return DeleteResult.Failed(
                "Cloudinary API key/secret missing in local.properties"
            )
        }

        return try {

            val timestamp = (System.currentTimeMillis() / 1000).toString()

            // Signature: sha1 of the sorted parameters + API secret (public_id NOT url-encoded here)
            val toSign =
                "invalidate=true&public_id=$publicId&timestamp=$timestamp$apiSecret"
            val signature = sha1(toSign)

            val body = "public_id=${enc(publicId)}" +
                    "&timestamp=$timestamp" +
                    "&invalidate=true" +
                    "&api_key=${enc(apiKey)}" +
                    "&signature=$signature"

            val connection = URL(
                "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/destroy"
            ).openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 30000
            connection.setRequestProperty(
                "Content-Type",
                "application/x-www-form-urlencoded"
            )

            connection.outputStream.use { it.write(body.toByteArray()) }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() } ?: ""
            connection.disconnect()

            Log.d(TAG, "destroy($publicId) -> HTTP $code : $response")

            if (code !in 200..299) {
                val message = try {
                    JSONObject(response).getJSONObject("error").getString("message")
                } catch (e: Exception) {
                    response.ifBlank { "HTTP $code" }
                }
                return DeleteResult.Failed(message)
            }

            when (JSONObject(response).optString("result")) {
                "ok" -> DeleteResult.Deleted
                "not found" -> DeleteResult.NotFound
                else -> DeleteResult.Failed(response)
            }

        } catch (e: Exception) {
            Log.e(TAG, "destroy($publicId) failed", e)
            DeleteResult.Failed(e.message ?: "Unknown error")
        }
    }

    private fun enc(value: String) = URLEncoder.encode(value, "UTF-8")

    private fun sha1(input: String): String =
        MessageDigest.getInstance("SHA-1")
            .digest(input.toByteArray())
            .joinToString("") { "%02x".format(it) }
}
