package com.ressoclone.app.ui.im

import kotlinx.coroutines.flow.Flow

interface IMRepository {
    fun getConversations(): Flow<List<Conversation>>
    fun getMessages(conversationId: String): Flow<List<Message>>
    fun sendMessage(conversationId: String, text: String): Flow<Message>
}
