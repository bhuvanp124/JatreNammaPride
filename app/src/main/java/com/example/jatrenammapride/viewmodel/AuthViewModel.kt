package com.example.jatrenammapride.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class LocalUser(
    val name: String = "",
    val phone: String = "",
    val isAdmin: Boolean = false
)

class AuthViewModel : ViewModel() {

    private val ADMIN_PASSWORD = "admin@123"

    private val _currentUser = MutableStateFlow<LocalUser?>(null)
    val currentUser: StateFlow<LocalUser?> = _currentUser

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin

    fun signIn(context: Context, name: String, phone: String) {
        val prefs = context.getSharedPreferences("jatre_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("user_name", name)
            .putString("user_phone", phone)
            .putBoolean("is_admin", false)
            .apply()
        _currentUser.value = LocalUser(name = name, phone = phone, isAdmin = false)
        _isAdmin.value = false
    }

    fun signInAsAdmin(context: Context, password: String): Boolean {
        return if (password == ADMIN_PASSWORD) {
            val prefs = context.getSharedPreferences("jatre_prefs", Context.MODE_PRIVATE)
            prefs.edit()
                .putString("user_name", "Admin")
                .putString("user_phone", "0000000000")
                .putBoolean("is_admin", true)
                .apply()
            _currentUser.value = LocalUser(
                name = "Admin",
                phone = "0000000000",
                isAdmin = true
            )
            _isAdmin.value = true
            true
        } else {
            false
        }
    }

    fun loadUser(context: Context) {
        val prefs = context.getSharedPreferences("jatre_prefs", Context.MODE_PRIVATE)
        val name = prefs.getString("user_name", null)
        val phone = prefs.getString("user_phone", null)
        val isAdmin = prefs.getBoolean("is_admin", false)
        if (name != null && phone != null) {
            _currentUser.value = LocalUser(
                name = name,
                phone = phone,
                isAdmin = isAdmin
            )
            _isAdmin.value = isAdmin
        }
    }

    fun signOut(context: Context) {
        val prefs = context.getSharedPreferences("jatre_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        _currentUser.value = null
        _isAdmin.value = false
    }
}