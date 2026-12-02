package com.ressoclone.app.ui.im

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.first

@HiltViewModel
class IMViewModel @Inject constructor(
    private val imRepository: IMRepository
) : ViewModel() {

    private val _conversations = MutableStateFlow(emptyList<Conversation>())
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

    private val _messages = MutableStateFlow(emptyList<Message>())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    init {
        loadConversations()
    }

    fun loadConversations() {
        viewModelScope.launch {
            imRepository.getConversations().first().let { conversations ->
                _conversations.value = conversations
            }
        }
    }

    fun loadMessages(conversationId: String) {
        viewModelScope.launch {
            imRepository.getMessages(conversationId).first().let { messages ->
                _messages.value = messages
            }
        }
    }

    fun sendMessage(conversationId: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            imRepository.sendMessage(conversationId, text).first().let { message ->
                _messages.value = _messages.value + listOf(message)
            }
        }
    }
}
