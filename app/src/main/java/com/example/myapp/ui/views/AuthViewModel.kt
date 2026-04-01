package com.example.myapp.ui.views

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.MutableLiveData
import com.example.myapp.ui.remote.ApiClient
import com.example.myapp.ui.repository.RegisterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// ── Shared sealed states ──────────────────────────────────────────────────────
sealed class AssessmentListState {
    object Idle : AssessmentListState()
    object Loading : AssessmentListState()
    data class Success(val assessments: List<Assessment_Data>) : AssessmentListState()
    data class Error(val message: String) : AssessmentListState()
}

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    data class Success(val message: String) : RegisterState()
    data class Error(val message: String) : RegisterState()
}

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    sealed class LoginState {
        object Idle : LoginState()
        object Loading : LoginState()
        object Success : LoginState()
        data class Error(val message: String) : LoginState()
    }

    private val prefs = UserPreferences(app)
    private val repository = RegisterRepository(ApiClient.authApi)

    // FIXED: Changed to StateFlow
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    // Register State
    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState.asStateFlow()

    val registerResult = MutableLiveData<String>()

    // ── All StateFlows ───────────────────────────────────────────
    private val _assessmentListState = MutableStateFlow<AssessmentListState>(AssessmentListState.Idle)
    val assessmentListState: StateFlow<AssessmentListState> = _assessmentListState.asStateFlow()

    private val _assessments = MutableStateFlow<List<Assessment_Data>>(emptyList())
    val assessments: StateFlow<List<Assessment_Data>> = _assessments.asStateFlow()

    private val _deleteState = MutableStateFlow<DeleteState>(DeleteState.Idle)
    val deleteState: StateFlow<DeleteState> = _deleteState.asStateFlow()

    private val _deleteAllState = MutableStateFlow<DeleteState>(DeleteState.Idle)
    val deleteAllState: StateFlow<DeleteState> = _deleteAllState.asStateFlow()

    init {
        viewModelScope.launch {
            val userData = prefs.userData.first()
            val isLoggedIn = userData.isLoggedIn

            Log.d("AUTH_DEBUG", "Init - User logged in: $isLoggedIn")

            if (isLoggedIn) {
                prefs.registrationId.collect { id ->
                    Log.d("AUTH_DEBUG", "Init - registrationId collected = '$id'")
                    if (!id.isNullOrBlank()) {
                        Log.d("AUTH_DEBUG", "Init - Calling loadAssessments with id = $id")
                        loadAssessments(id)
                    } else {
                        Log.d("AUTH_DEBUG", "Init - registrationId is null or blank even though user is logged in")
                    }
                }
            } else {
                Log.d("AUTH_DEBUG", "Init - User not logged in yet - skipping assessment load")
            }
        }
    }

    fun loadAssessmentsIfLoggedIn() {
        viewModelScope.launch {
            val userData = prefs.userData.first()
            val isLoggedIn = userData.isLoggedIn
            val id = prefs.registrationId.first()

            Log.d("AUTH_DEBUG", "loadAssessmentsIfLoggedIn - isLoggedIn: $isLoggedIn, id: $id")

            if (isLoggedIn && !id.isNullOrBlank()) {
                Log.d("AUTH_DEBUG", "User is logged in, loading assessments for id: $id")
                loadAssessments(id)
            } else {
                Log.d("AUTH_DEBUG", "User not logged in or no ID - skipping assessment load")
            }
        }
    }

    fun reloadAssessments() {
        viewModelScope.launch {
            val userData = prefs.userData.first()
            val isLoggedIn = userData.isLoggedIn
            val id = prefs.registrationId.first()

            if (isLoggedIn && !id.isNullOrBlank()) {
                loadAssessments(id)
            } else {
                Log.d("AUTH_DEBUG", "reloadAssessments - User not logged in")
                _assessmentListState.value = AssessmentListState.Idle
            }
        }
    }

    fun loadAssessments(studentId: String) {
        Log.d("AUTH_DEBUG", "loadAssessments called with studentId = '$studentId'")

        viewModelScope.launch {
            _assessmentListState.value = AssessmentListState.Loading

            repository.getStudentAssessments(studentId)
                .onSuccess { response ->
                    Log.d("AUTH_DEBUG", "✅ API SUCCESS - total_assessments = ${response.totalAssessments}")
                    _assessments.value = response.assessments
                    _assessmentListState.value = AssessmentListState.Success(response.assessments)
                }
                .onFailure { error ->
                    Log.e("AUTH_DEBUG", "❌ API FAILED: ${error.message}")
                    _assessmentListState.value = AssessmentListState.Error(
                        error.message ?: "Failed to load"
                    )
                }
        }
    }

    fun deleteAssessment(assessmentId: Int) {
        viewModelScope.launch {
            _deleteState.value = DeleteState.Loading
            val result: Result<Unit> = repository.deleteSpecificAssessment(assessmentId)
            result
                .onSuccess {
                    _assessments.value = _assessments.value.filter { it.id != assessmentId }
                    _deleteState.value = DeleteState.Success("Assessment deleted")
                }
                .onFailure { error ->
                    _deleteState.value = DeleteState.Error(error.message ?: "Delete failed")
                }
        }
    }

    fun deleteAllUserData() {
        viewModelScope.launch {
            val registrationId = prefs.registrationId.first()
            Log.d("AUTH_DEBUG", "deleteAllUserData - registrationId: $registrationId")

            if (registrationId.isNullOrBlank()) {
                _deleteAllState.value = DeleteState.Error("No registration ID found")
                return@launch
            }
            _deleteAllState.value = DeleteState.Loading
            repository.deleteAllUserData(registrationId)
                .onSuccess { response ->
                    Log.d("AUTH_DEBUG", "✅ Delete all success: ${response.message}")
                    _deleteAllState.value = DeleteState.Success(response.message)
                    logout()
                }
                .onFailure { error ->
                    Log.e("AUTH_DEBUG", "❌ Delete all failed: ${error.message}")
                    _deleteAllState.value = DeleteState.Error(error.message ?: "Delete failed")
                }
        }
    }

    fun resetDeleteAllState() { _deleteAllState.value = DeleteState.Idle }
    fun resetDeleteState() { _deleteState.value = DeleteState.Idle }
    fun clearRegisterState() { _registerState.value = RegisterState.Idle }

    // ── REGISTER ──────────────────────────────────────────────────
    fun register(
        registrationId: String,
        password: String,
        name: String,
        gender: String,
        email: String,
        age: Int,
        roll_no: String
    ) {
        viewModelScope.launch {
            try {
                Log.d("AUTH_DEBUG", "Registering user: $registrationId")
                _registerState.value = RegisterState.Loading

                val response = ApiClient.authApi.register(
                    RegisterRequest(registrationId, password, name, gender, email, age, roll_no)
                )

                if (response.isSuccessful) {
                    Log.d("AUTH_DEBUG", "✅ Registration successful")
                    val message = response.body()?.message ?: "Registration successful"

                    // Your FastAPI register endpoint returns just { "message": "User registered" }
                    // No token is returned, so use dummy_token (same as login)
                    prefs.login(
                        name = name,
                        email = email,
                        gender = gender,
                        id = registrationId,
                        age = age,
                        token = "dummy_token"  // FIXED: Use dummy_token instead of empty string
                    )

                    val savedId = prefs.registrationId.first()
                    Log.d("AUTH_DEBUG", "✅ Saved registrationId after registration: $savedId")

                    loadAssessmentsIfLoggedIn()

                    _registerState.value = RegisterState.Success(message)
                    registerResult.value = message
                } else {
                    Log.e("AUTH_DEBUG", "❌ Registration failed: ${response.code()}")
                    val errorMsg = when (response.code()) {
                        400 -> "User already exists"
                        422 -> "Invalid data format"
                        else -> "Registration failed with code: ${response.code()}"
                    }
                    _registerState.value = RegisterState.Error(errorMsg)
                    registerResult.value = errorMsg
                }
            } catch (e: Exception) {
                Log.e("AUTH_DEBUG", "❌ Registration error: ${e.message}")
                _registerState.value = RegisterState.Error(e.message ?: "Network error")
                registerResult.value = e.message
            }
        }
    }

    // ── LOGIN ─────────────────────────────────────────────────────
    fun login(id: String, password: String) {
        Log.d("AUTH_DEBUG", "login() called with id: $id")
        _loginState.value = LoginState.Loading  // FIXED: Use _loginState

        ApiClient.authApi.login(LoginRequest(id, password))
            .enqueue(object : Callback<ApiResponse> {
                override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                    if (response.isSuccessful) {
                        val body = response.body()
                        Log.d("AUTH_DEBUG", "✅ Login successful - body: $body")

                        if (body != null) {
                            viewModelScope.launch {
                                Log.d("AUTH_DEBUG", "Saving to prefs - id: $id, name: ${body.name}")

                                prefs.login(
                                    name = body.name,
                                    email = body.email ?: "",
                                    gender = body.gender ?: "",
                                    id = id,
                                    age = body.age ?: 0,
                                    token = body.token ?: "dummy_token"  // Your API returns "dummy_token"
                                )

                                val savedId = prefs.registrationId.first()
                                Log.d("AUTH_DEBUG", "✅ Verification - saved registrationId: $savedId")

                                loadAssessmentsIfLoggedIn()

                                _loginState.value = LoginState.Success  // FIXED: Use _loginState
                            }
                        } else {
                            Log.e("AUTH_DEBUG", "❌ Login failed - empty body")
                            _loginState.value = LoginState.Error("Invalid response from server")
                        }
                    } else {
                        Log.e("AUTH_DEBUG", "❌ Login failed: ${response.code()} - ${response.message()}")
                        val errorMsg = when (response.code()) {
                            401 -> "Invalid credentials"
                            404 -> "User not found"
                            500 -> "Server error"
                            else -> "Login failed: ${response.message()}"
                        }
                        _loginState.value = LoginState.Error(errorMsg)
                    }
                }

                override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                    Log.e("AUTH_DEBUG", "❌ Network error: ${t.message}")
                    _loginState.value = LoginState.Error("Network error: ${t.message}")
                }
            })
    }

    fun logout() {
        viewModelScope.launch {
            Log.d("AUTH_DEBUG", "Logging out user")
            prefs.logout()
            _assessments.value = emptyList()
            _assessmentListState.value = AssessmentListState.Idle
            _loginState.value = LoginState.Idle
        }
    }

    fun getPrefs() = prefs
}