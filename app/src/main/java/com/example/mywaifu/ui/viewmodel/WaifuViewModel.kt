package com.example.mywaifu.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mywaifu.data.model.PlayerDataJson
import com.example.mywaifu.data.model.Waifu
import com.example.mywaifu.data.remote.AuthResult
import com.example.mywaifu.data.repository.WaifuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WaifuViewModel(private val repository: WaifuRepository) : ViewModel() {

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    private val _isLoggedIn = MutableStateFlow(repository.isAuthenticated())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _waifus = MutableStateFlow<List<Waifu>>(emptyList())
    val waifus: StateFlow<List<Waifu>> = _waifus.asStateFlow()

    private val _playerName = MutableStateFlow("")
    val playerName: StateFlow<String> = _playerName.asStateFlow()

    private val _tier = MutableStateFlow("bebas halu")
    val tier: StateFlow<String> = _tier.asStateFlow()

    private val _opponentData = mutableStateOf<PlayerDataJson?>(null)
    val opponentData: State<PlayerDataJson?> = _opponentData

    private val _isProcessing = mutableStateOf(false)
    val isProcessing: State<Boolean> = _isProcessing

    private val _authError = mutableStateOf<String?>(null)
    val authError: State<String?> = _authError

    init {
        loadData()
    }

    fun loadData() {
        _isLoggedIn.value = repository.isAuthenticated()
        val list = repository.getWaifus()
        val name = repository.getPlayerName()
        _waifus.value = list
        _playerName.value = name
        _tier.value = repository.getTier(list.size)

        if (_isLoggedIn.value) {
            viewModelScope.launch {
                repository.syncLocalWaifusToSupabase()
                val updatedList = repository.getWaifus()
                _waifus.value = updatedList
                _tier.value = repository.getTier(updatedList.size)
            }
        }
    }

    fun login(email: String, password: String) {
        _isProcessing.value = true
        _authError.value = null
        viewModelScope.launch {
            val result = repository.signIn(email, password)
            _isProcessing.value = false
            when (result) {
                is AuthResult.Success -> {
                    _isLoggedIn.value = true
                    loadData()
                }
                is AuthResult.Error -> {
                    _authError.value = result.message
                }
            }
        }
    }

    fun register(email: String, password: String) {
        _isProcessing.value = true
        _authError.value = null
        viewModelScope.launch {
            val result = repository.signUp(email, password)
            _isProcessing.value = false
            when (result) {
                is AuthResult.Success -> {
                    _isLoggedIn.value = true
                    loadData()
                }
                is AuthResult.Error -> {
                    _authError.value = result.message
                }
            }
        }
    }

    fun logout() {
        repository.signOut()
        _isLoggedIn.value = false
        _opponentData.value = null
    }

    fun updatePlayerName(newName: String) {
        repository.setPlayerName(newName)
        _playerName.value = newName
    }

    fun addWaifu(name: String, reason: String, imageUri: Uri, onResult: (Boolean) -> Unit) {
        if (_waifus.value.size >= 30) {
            onResult(false)
            return
        }
        _isProcessing.value = true
        viewModelScope.launch {
            val success = repository.addWaifu(name, reason, imageUri)
            if (success) {
                loadData()
            }
            _isProcessing.value = false
            onResult(success)
        }
    }

    fun deleteWaifu(id: String) {
        viewModelScope.launch {
            repository.deleteWaifu(id)
            loadData()
        }
    }

    fun getUserPlayerDataJson(): PlayerDataJson {
        return repository.generatePlayerDataJson()
    }

    fun exportPlayerDataJson(context: Context, uri: Uri): Boolean {
        return try {
            val data = getUserPlayerDataJson()
            val rawJson = json.encodeToString(data)
            context.contentResolver.openOutputStream(uri)?.use { os ->
                os.write(rawJson.toByteArray(Charsets.UTF_8))
                os.flush()
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun importOpponentJson(context: Context, uri: Uri): Boolean {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return false
            val rawJson = inputStream.bufferedReader().use { it.readText() }
            val parsedData = json.decodeFromString<PlayerDataJson>(rawJson)
            _opponentData.value = parsedData
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WaifuViewModel(WaifuRepository(context)) as T
        }
    }
}
