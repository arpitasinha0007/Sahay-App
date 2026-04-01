package com.example.myapp.ui.views


import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore("user_prefs")

class UserPreferences(context: Context) {

    private val dataStore = context.dataStore


    companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val NAME = stringPreferencesKey("name")
        val EMAIL = stringPreferencesKey("email")
        val GENDER = stringPreferencesKey("gender")

        val REGISTRATION_ID=stringPreferencesKey("id")

        val AGE=intPreferencesKey("age")

        val TOKEN = stringPreferencesKey("token")
    }

    val userData: Flow<UserData> = dataStore.data.map { prefs ->
        UserData(
            isLoggedIn = prefs[IS_LOGGED_IN] ?: false,
            name = prefs[NAME] ?: "",
            email = prefs[EMAIL] ?: "",
            gender = prefs[GENDER] ?: "",
            id=prefs[REGISTRATION_ID] ?: prefs[stringPreferencesKey("registration_id")] ?: prefs[stringPreferencesKey("student_id")] ?: "",
            age=prefs[AGE]?:1,
            TOKEN = prefs[TOKEN]?:"",
        )
    }

    suspend fun getRegistrationId(): String? {
        val prefs = dataStore.data.first()
        return prefs[REGISTRATION_ID] ?: prefs[stringPreferencesKey("registration_id")] ?: prefs[stringPreferencesKey("student_id")]
    }
    suspend fun login(name: String, email: String, gender: String, id:String,age: Int,  token: String,) {
        dataStore.edit {
            it[IS_LOGGED_IN] = true
            it[TOKEN] = token
            it[NAME] = name
            it[EMAIL] = email
            it[REGISTRATION_ID]=id
            it[GENDER] = gender
            it[AGE] = age
            // Migrate old keys
            it.remove(stringPreferencesKey("registration_id"))
            it.remove(stringPreferencesKey("student_id"))
        }
    }
    val registrationId: Flow<String?> = dataStore.data
        .map { prefs ->
            val id = prefs[REGISTRATION_ID] ?: prefs[stringPreferencesKey("registration_id")] ?: prefs[stringPreferencesKey("student_id")]
            Log.d("AUTH_DEBUG", "registrationId flow emitting = '$id'")
            id
        }
    suspend fun logout() {
        dataStore.edit {

            it.clear()
        }
    }
}


data class UserData(
    val isLoggedIn: Boolean,
    val name: String,
    val email: String,
    val gender: String,
    val age: Int,
    val id: String,
    val TOKEN:String
)

@Serializable
data class QuizReportDto(
    val email: String,
    val name: String,
    val score: Int,
    val summary: String
)
