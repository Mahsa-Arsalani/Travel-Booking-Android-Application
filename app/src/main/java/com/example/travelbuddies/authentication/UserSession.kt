package com.example.travelbuddies.authentication

import com.example.travelbuddies.model.dtos.UserDTO
import com.example.travelbuddies.model.entities.User
import com.example.travelbuddies.model.repo.Collections
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserSession private constructor(
    private val authRepository: AuthRepository
) {
    private val _currentUser = MutableStateFlow<FirebaseUser?>(null)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _currentDbUser = MutableStateFlow(User())
    val currentDbUser = _currentDbUser.asStateFlow()

    // As soon as FirebaseAuth state changes, AuthRepository.currentUserFlow emits,
    init {
        // Launch a coroutine to keep collecting changes from AuthRepository:
        CoroutineScope(Dispatchers.IO).launch {
            authRepository.currentUserFlow.collect { firebaseUser ->
                _currentUser.value = firebaseUser
                if(firebaseUser != null) {
                    startListeningToDbUser(firebaseUser.uid)
                }
            }
        }
    }

    private fun startListeningToDbUser(uid: String) {
        Collections.users.document(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                return@addSnapshotListener
            }
            CoroutineScope(Dispatchers.IO).launch {
                if (snapshot != null && snapshot.exists()) {
                    val dto = snapshot.toObject(UserDTO::class.java)
                    setCurrentDbUser(dto!!.toDomain())
                }
            }
        }
    }

    fun setCurrentDbUser(user: User) {
        _currentDbUser.value = user
    }

    // Sign out the user
    suspend fun signOut() = authRepository.signOut()

    companion object {
        @Volatile private var INSTANCE: UserSession? = null

        // Initialize UserSession
        fun initialize(authRepository: AuthRepository) {
            synchronized(this) {
                if (INSTANCE == null) {
                    INSTANCE = UserSession(authRepository)
                }
            }
        }

        // Return the instance of UserSession
        fun getInstance(): UserSession {
            return INSTANCE ?: throw IllegalStateException("UserSession must be initialized in Application.onCreate()")
        }
    }
}