package com.ressoclone.app.ui.im

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.awaitClose

class IMRepositoryImpl : IMRepository {

    override fun getConversations(): Flow<List<Conversation>> = callbackFlow {
        trySend(listOf(
            Conversation("1", "user_2", "MusicLover", lastMessage = "Hey, have you heard this track?", lastMessageTime = System.currentTimeMillis() - 3600000, unreadCount = 1),
            Conversation("2", "user_3", "BeatMaster", lastMessage = "Let's collab on a playlist!", lastMessageTime = System.currentTimeMillis() - 7200000, unreadCount = 0)
        ))
        awaitClose {}
    }

    override fun getMessages(conversationId: String): Flow<List<Message>> = callbackFlow {
        trySend(listOf(
            Message("1", conversationId, "user_2", "Hey, have you heard this track?", System.currentTimeMillis() - 1800000),
            Message("2", conversationId, "user_1", "Not yet, what is it?", System.currentTimeMillis() - 1200000, isRead = true)
        ))
        awaitClose {}
    }

    override fun sendMessage(conversationId: String, text: String): Flow<Message> = callbackFlow {
        trySend(Message(
            id = java.util.UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = "user_1",
            text = text
        ))
        awaitClose {}
    }
}
