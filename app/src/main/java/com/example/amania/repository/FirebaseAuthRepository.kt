package com.example.amania.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.database.FirebaseDatabase
import com.example.amania.model.User
import com.example.amania.model.UserRole
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    
    // Admin credentials
    private val ADMIN_EMAIL = "admin@amania.com"
    private val ADMIN_PASSWORD = "admin123"
    
    suspend fun registerUser(email: String, password: String, name: String): Result<Boolean> {
        return try {
            Log.d("FirebaseAuth", "🔄 Starting user registration for: $email")
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                Log.d("FirebaseAuth", "✅ User created successfully with UID: ${user.uid}")
                val userData = User(id = user.uid, email = email, name = name, role = UserRole.USER)
                database.reference.child("users").child(user.uid).setValue(userData).await()
                Log.d("FirebaseAuth", "✅ User data saved to Realtime Database")
            }
            Result.success(true)
        } catch (e: FirebaseAuthUserCollisionException) {
            Log.e("FirebaseAuth", "❌ Registration failed: Email already exists")
            Result.failure(Exception("Email already exists. Please try a different email or login instead."))
        } catch (e: FirebaseAuthWeakPasswordException) {
            Log.e("FirebaseAuth", "❌ Registration failed: Weak password")
            Result.failure(Exception("Password is too weak. Please use at least 6 characters."))
        } catch (e: Exception) {
            Log.e("FirebaseAuth", "❌ Registration failed: ${e.message}")
            Result.failure(Exception("Registration failed: ${e.message}"))
        }
    }
    
    suspend fun loginUser(email: String, password: String): Result<User?> {
        return try {
            Log.d("FirebaseAuth", "🔄 Starting user login for: $email")
            
            // Check if this is admin login
            if (email == ADMIN_EMAIL && password == ADMIN_PASSWORD) {
                Log.d("FirebaseAuth", "🔐 Admin login detected")
                val adminUser = User(
                    id = "admin",
                    email = ADMIN_EMAIL,
                    name = "Admin",
                    role = UserRole.ADMIN
                )
                Log.d("FirebaseAuth", "✅ Admin login successful")
                return Result.success(adminUser)
            }
            
            // Regular user login
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                Log.d("FirebaseAuth", "✅ User logged in successfully with UID: ${user.uid}")
                val snapshot = database.reference.child("users").child(user.uid).get().await()
                val userData = snapshot.getValue(User::class.java)
                Log.d("FirebaseAuth", "✅ User data retrieved from Realtime Database: ${userData?.name}")
                Result.success(userData)
            } ?: Result.failure(Exception("Login failed: No user data"))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Log.e("FirebaseAuth", "❌ Login failed: Invalid credentials")
            Result.failure(Exception("Invalid email or password. Please check your credentials."))
        } catch (e: FirebaseAuthInvalidUserException) {
            Log.e("FirebaseAuth", "❌ Login failed: User not found")
            Result.failure(Exception("User not found. Please register first."))
        } catch (e: Exception) {
            Log.e("FirebaseAuth", "❌ Login failed: ${e.message}")
            Result.failure(Exception("Login failed: ${e.message}"))
        }
    }
    
    suspend fun resetPassword(email: String): Result<Boolean> {
        return try {
            Log.d("FirebaseAuth", "🔄 Sending password reset email to: $email")
            auth.sendPasswordResetEmail(email).await()
            Log.d("FirebaseAuth", "✅ Password reset email sent successfully")
            Result.success(true)
        } catch (e: FirebaseAuthInvalidUserException) {
            Log.e("FirebaseAuth", "❌ Password reset failed: Email not found")
            Result.failure(Exception("Email not found. Please check your email address."))
        } catch (e: Exception) {
            Log.e("FirebaseAuth", "❌ Password reset failed: ${e.message}")
            Result.failure(Exception("Password reset failed: ${e.message}"))
        }
    }
    
    fun getCurrentUser(): User? {
        val firebaseUser = auth.currentUser
        return firebaseUser?.let {
            User(
                id = it.uid,
                email = it.email ?: "",
                name = it.displayName ?: "",
                role = UserRole.USER
            )
        }
    }
    
    fun logout() {
        Log.d("FirebaseAuth", "👋 User logged out")
        auth.signOut()
    }
    
    suspend fun checkEmailExists(email: String): Boolean {
        return try {
            Log.d("FirebaseAuth", "🔄 Checking if email exists: $email")
            auth.signInWithEmailAndPassword(email, "dummy_password").await()
            auth.signOut()
            Log.d("FirebaseAuth", "✅ Email exists: $email")
            true
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Log.d("FirebaseAuth", "✅ Email exists: $email")
            true
        } catch (e: FirebaseAuthInvalidUserException) {
            Log.e("FirebaseAuth", "❌ Email doesn't exist: $email")
            false
        } catch (e: Exception) {
            Log.e("FirebaseAuth", "❌ Error checking email: ${e.message}")
            false
        }
    }
    
    suspend fun updateUserProfile(name: String): Result<User?> {
        return try {
            Log.d("FirebaseAuth", "🔄 Updating user profile for: ${auth.currentUser?.uid}")
            val currentUser = auth.currentUser
            if (currentUser == null) {
                Log.e("FirebaseAuth", "❌ No user logged in")
                return Result.failure(Exception("No user logged in"))
            }
            
            // Update user data in Realtime Database
            val userRef = database.reference.child("users").child(currentUser.uid)
            val updates = mapOf("name" to name)
            userRef.updateChildren(updates).await()
            
            Log.d("FirebaseAuth", "✅ User profile updated successfully")
            
            // Get updated user data
            val snapshot = userRef.get().await()
            val updatedUser = snapshot.getValue(User::class.java)
            
            Result.success(updatedUser)
        } catch (e: Exception) {
            Log.e("FirebaseAuth", "❌ Profile update failed: ${e.message}")
            Result.failure(Exception("Profile update failed: ${e.message}"))
        }
    }
} 