package com.smartspend.ai.data.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.smartspend.ai.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(private val auth: FirebaseAuth) {

    private val _currentUser = MutableStateFlow<User?>(null)
    val userFlow: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser
            _currentUser.value = firebaseUser?.toDomain()
        }
        // Set initial value
        _currentUser.value = auth.currentUser?.toDomain()
    }

    private fun com.google.firebase.auth.FirebaseUser.toDomain(): User {
        return User(
            uid = uid,
            name = displayName ?: "",
            email = email ?: "",
            photoUrl = photoUrl?.toString() ?: ""
        )
    }

    val currentUser: User? get() = _currentUser.value

    val isLoggedIn: Boolean get() = auth.currentUser != null

    suspend fun signIn(email: String, password: String): Result<User> = runCatching {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val fb = result.user!!
        fb.reload().await()
        val user = fb.toDomain()
        _currentUser.value = user
        user
    }

    suspend fun signUp(name: String, email: String, password: String): Result<User> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val fb = result.user!!
        fb.updateProfile(userProfileChangeRequest { displayName = name }).await()
        fb.reload().await()
        val user = fb.toDomain()
        _currentUser.value = user
        user
    }

    suspend fun updateProfile(name: String, email: String, photoUrl: String? = null): Result<User> = runCatching {
        val user = auth.currentUser ?: throw Exception("No user logged in")
        
        val profileUpdates = userProfileChangeRequest {
            if (name.isNotEmpty()) displayName = name
            if (photoUrl != null) photoUri = Uri.parse(photoUrl)
        }
        
        user.updateProfile(profileUpdates).await()
        user.reload().await()
        
        val refreshedUser = auth.currentUser!!
        if (email.isNotEmpty() && email != refreshedUser.email) {
            refreshedUser.verifyBeforeUpdateEmail(email).await()
        }
        
        val updatedUser = refreshedUser.toDomain()
        _currentUser.value = updatedUser
        updatedUser
    }

    suspend fun resetPassword(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email).await()
    }

    fun signOut() {
        auth.signOut()
        _currentUser.value = null
    }
}
