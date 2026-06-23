package com.example.data.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "event_sessions")
data class EventSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val speaker: String,
    val category: String, // "Keynote", "Technical", "Hackathon", "Networking"
    val startTime: String, // format "hh:mm AM/PM"
    val endTime: String,
    val venue: String,
    val isBookmarked: Boolean = false
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val message: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single active local user for the profile tab
    val name: String,
    val role: String, // "Attendee", "Speaker", "Sponsor", "Organizer"
    val skills: String, // comma-separated
    val interests: String, // comma-separated
    val company: String,
    val title: String,
    val bio: String
)

@Dao
interface EventDao {
    @Query("SELECT * FROM event_sessions ORDER BY id ASC")
    fun getAllSessions(): Flow<List<EventSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: EventSession)

    @Query("UPDATE event_sessions SET isBookmarked = :isBookmarked WHERE id = :id")
    suspend fun updateBookmark(id: Int, isBookmarked: Boolean)

    @Query("DELETE FROM event_sessions WHERE id = :id")
    suspend fun deleteSession(id: Int)

    // Chat queries
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChat()

    // Profile queries
    @Query("SELECT * FROM user_profiles WHERE id = 1")
    fun getProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateProfile(profile: UserProfile)
}

@Database(entities = [EventSession::class, ChatMessage::class, UserProfile::class], version = 1, exportSchema = false)
abstract class EventDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
}
