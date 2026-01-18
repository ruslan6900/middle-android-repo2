package ru.yandex.praktikumchatapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import ru.yandex.praktikumchatapp.data.ChatRepository

class ChatViewModel(
    val isWithReplies: Boolean = true
) : ViewModel() {

    private val repository = ChatRepository()

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    init {
        viewModelScope.launch {
            while (isWithReplies) {
                repository.getReplyMessage().collect { response ->
                    val currentMessages = _state.value.messages

                    _state.updateAndGet {
                        it.copy(
                            messages = currentMessages + Message.OtherMessage(response),
                            shouldShowKeyboard = _state.value.shouldShowKeyboard || currentMessages.isEmpty()
                        )
                    }
                }
            }
        }
    }

    fun sendMyMessage() {
        _state.updateAndGet {
            it.copy(
                messages = _state.value.messages + Message.MyMessage(_state.value.messageText),
                messageText = ""
            )
        }
    }

    fun setMessageText(value: String) {
        _state.updateAndGet { it.copy(messageText = value) }
    }

    data class UiState(
        val messages: List<Message> = emptyList(),
        val shouldShowKeyboard: Boolean = false,
        val messageText: String = ""
    )
}