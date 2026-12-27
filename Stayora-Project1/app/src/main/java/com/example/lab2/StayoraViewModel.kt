package com.example.lab2

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class StayoraViewModel : ViewModel() {

    var userProfile by mutableStateOf(UserProfile())
        private set

    var isLoggedIn by mutableStateOf(false)
        private set

    private var accounts by mutableStateOf<Map<String, DemoAccount>>(emptyMap())

    // Stores accommodation selected from the Explore screen.
    var savedAccommodations by mutableStateOf<List<StayInfo>>(emptyList())
        private set

    fun register(name: String, email: String, password: String): Boolean {
        val cleanEmail = email.trim().lowercase()

        if (
            name.isBlank() ||
            cleanEmail.isBlank() ||
            password.length < 6 ||
            accounts.containsKey(cleanEmail)
        ) return false

        accounts = accounts + (cleanEmail to DemoAccount(name.trim(), password))
        userProfile = UserProfile(name.trim(), cleanEmail)
        isLoggedIn = true
        savedAccommodations = emptyList()
        return true
    }

    fun login(email: String, password: String): Boolean {
        val cleanEmail = email.trim().lowercase()
        val account = accounts[cleanEmail]

        if (account == null || account.password != password) return false

        userProfile = UserProfile(account.name, cleanEmail)
        isLoggedIn = true
        savedAccommodations = emptyList()
        return true
    }

    fun logout() {
        isLoggedIn = false
        userProfile = UserProfile()
        savedAccommodations = emptyList()
    }

    fun updateProfile(name: String, email: String) {
        userProfile = UserProfile(name, email)
    }

    fun toggleSavedAccommodation(stay: StayInfo) {
        savedAccommodations = if (savedAccommodations.any { it.title == stay.title }) {
            savedAccommodations.filterNot { it.title == stay.title }
        } else {
            savedAccommodations + stay
        }
    }
}

data class DemoAccount(val name: String, val password: String)
