package com.example.data.repository

import com.example.data.database.EventDao
import com.example.data.database.EventSession
import com.example.data.database.ChatMessage
import com.example.data.database.UserProfile
import kotlinx.coroutines.flow.Flow

class EventRepository(private val eventDao: EventDao) {

    // Sessions API
    val allSessions: Flow<List<EventSession>> = eventDao.getAllSessions()

    suspend fun insertSession(session: EventSession) {
        eventDao.insertSession(session)
    }

    suspend fun updateBookmark(id: Int, isBookmarked: Boolean) {
        eventDao.updateBookmark(id, isBookmarked)
    }

    suspend fun deleteSession(id: Int) {
        eventDao.deleteSession(id)
    }

    // Chat API
    val allMessages: Flow<List<ChatMessage>> = eventDao.getAllMessages()

    suspend fun insertMessage(message: ChatMessage) {
        eventDao.insertMessage(message)
    }

    suspend fun clearChat() {
        eventDao.clearChat()
    }

    // Profile API
    val profile: Flow<UserProfile?> = eventDao.getProfile()

    suspend fun updateProfile(profile: UserProfile) {
        eventDao.updateProfile(profile)
    }
}
