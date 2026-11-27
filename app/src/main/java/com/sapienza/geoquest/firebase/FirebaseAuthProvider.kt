package com.sapienza.geoquest.firebase

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthProvider @Inject constructor() {

    private val auth: FirebaseAuth =
        FirebaseAuth.getInstance()

    fun currentUser() = auth.currentUser

    suspend fun login(
        email: String,
        password: String
    ) {
        auth.signInWithEmailAndPassword(
            email,
            password
        ).await()
    }

    suspend fun register(
        email: String,
        password: String
    ) {
        auth.createUserWithEmailAndPassword(
            email,
            password
        ).await()
    }

    fun isLoggedIn(): Boolean =
        auth.currentUser != null

    fun getUid(): String? =
        auth.currentUser?.uid

    fun getEmail(): String? =
        auth.currentUser?.email

    fun logout() {
        auth.signOut()
    }

    suspend fun deleteCurrentUser() {
        auth.currentUser?.delete()?.await()
    }
}