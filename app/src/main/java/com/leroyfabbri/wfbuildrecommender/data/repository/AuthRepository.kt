package com.leroyfabbri.wfbuildrecommender.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

    suspend fun register(email: String, password: String): Result<FirebaseUser> = runCatching {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .await()
            .user ?: throw IllegalStateException("Registrazione fallita: utente non creato")
    }

    suspend fun login(email: String, password: String): Result<FirebaseUser> = runCatching {
        firebaseAuth.signInWithEmailAndPassword(email, password)
            .await()
            .user ?: throw IllegalStateException("Login fallito: utente non trovato")
    }

    fun signOut() = firebaseAuth.signOut()
}
