package com.leroyfabbri.wfbuildrecommender.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.leroyfabbri.wfbuildrecommender.data.remote.SharedBuildEntry
import kotlinx.coroutines.tasks.await

class SharedBuildRepository(
    firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val collection = firestore.collection("shared_builds")

    suspend fun shareBuild(entry: SharedBuildEntry) {
        collection.add(entry).await()
    }

    suspend fun getSharedBuilds(country: String): List<SharedBuildEntry> {
        return try {
            collection
                .whereEqualTo("country", country)
                .orderBy("sharedAt", Query.Direction.DESCENDING)
                .get()
                .await()
                .documents
                .mapNotNull { doc -> doc.toObject(SharedBuildEntry::class.java)?.copy(id = doc.id) }
        } catch (e: Exception) {
            Log.e("SharedBuildRepository", "getSharedBuilds fallita per country=$country", e)
            emptyList()
        }
    }

    suspend fun getAvailableCountries(): List<String> {
        return try {
            collection
                .get()
                .await()
                .documents
                .mapNotNull { it.getString("country") }
                .distinct()
                .sorted()
        } catch (e: Exception) {
            Log.e("SharedBuildRepository", "getAvailableCountries fallita", e)
            emptyList()
        }
    }
}
