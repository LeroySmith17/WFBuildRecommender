package com.leroyfabbri.wfbuildrecommender.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GeocodingApi {

    suspend fun reverseGeocodeCountry(latitude: Double, longitude: Double): String? =
        withContext(Dispatchers.IO) {
            try {
                val url = URL(
                    "https://nominatim.openstreetmap.org/reverse" +
                        "?format=json&lat=$latitude&lon=$longitude&zoom=3&addressdetails=1"
                )
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    setRequestProperty("User-Agent", "WarframeBuildManager/1.0")
                    connectTimeout = 8000
                    readTimeout = 8000
                }

                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(response)
                json.optJSONObject("address")
                    ?.optString("country")
                    ?.takeIf { it.isNotBlank() }
            } catch (_: Exception) {
                null
            }
        }
}
