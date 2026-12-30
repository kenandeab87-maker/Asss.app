package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.repository.AiRepository
import com.example.data.repository.PointEditRequest
import com.example.data.repository.PointEditResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface StudioEditState {
    data object Idle : StudioEditState
    data object Loading : StudioEditState
    data class Success(val result: PointEditResult) : StudioEditState
    data class Error(val message: String) : StudioEditState
}

class StudioViewModel(private val aiRepository: AiRepository) : ViewModel() {

    val isLiveConnected: Boolean get() = aiRepository.isLiveConnected

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    // Default pin starts focused on the sample car's front wheel rim
    private val _pointX = MutableStateFlow(0.56f)
    val pointX: StateFlow<Float> = _pointX.asStateFlow()

    private val _pointY = MutableStateFlow(0.68f)
    val pointY: StateFlow<Float> = _pointY.asStateFlow()

    private val _radiusFraction = MutableStateFlow(0.11f)
    val radiusFraction: StateFlow<Float> = _radiusFraction.asStateFlow()

    private val _instruction = MutableStateFlow("")
    val instruction: StateFlow<String> = _instruction.asStateFlow()

    private val _usedVoice = MutableStateFlow(false)
    val usedVoice: StateFlow<Boolean> = _usedVoice.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _voiceStatusMessage = MutableStateFlow<String?>(null)
    val voiceStatusMessage: StateFlow<String?> = _voiceStatusMessage.asStateFlow()

    private val _editState = MutableStateFlow<StudioEditState>(StudioEditState.Idle)
    val editState: StateFlow<StudioEditState> = _editState.asStateFlow()

    fun setImageUri(uri: Uri?) {
        _selectedImageUri.value = uri
        _editState.value = StudioEditState.Idle
    }

    fun updatePoint(x: Float, y: Float) {
        _pointX.value = x.coerceIn(0.04f, 0.96f)
        _pointY.value = y.coerceIn(0.04f, 0.96f)
    }

    fun updateRadius(radius: Float) {
        _radiusFraction.value = radius.coerceIn(0.06f, 0.28f)
    }

    fun updateInstruction(text: String, fromVoice: Boolean = false) {
        _instruction.value = text
        _usedVoice.value = fromVoice
        if (text.isNotBlank()) _voiceStatusMessage.value = null
    }

    fun setListening(listening: Boolean) {
        _isListening.value = listening
    }

    fun setVoiceStatus(message: String?) {
        _voiceStatusMessage.value = message
    }

    fun submitEdit() {
        val prompt = _instruction.value.trim()
        if (prompt.isBlank()) {
            _editState.value = StudioEditState.Error("اكتب أو تحدّث بوصف التعديل المطلوب أولاً.")
            return
        }
        viewModelScope.launch {
            _editState.value = StudioEditState.Loading
            try {
                val result = aiRepository.requestPointEdit(
                    PointEditRequest(
                        normalizedX = _pointX.value,
                        normalizedY = _pointY.value,
                        radiusFraction = _radiusFraction.value,
                        instruction = prompt,
                        usedVoice = _usedVoice.value
                    )
                )
                _editState.value = StudioEditState.Success(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _editState.value = StudioEditState.Error(e.localizedMessage ?: "حدث خطأ غير متوقع.")
            }
        }
    }

    fun resetResult() {
        _editState.value = StudioEditState.Idle
    }

    companion object {
        fun provideFactory(aiRepository: AiRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { StudioViewModel(aiRepository) }
            }
    }
}
