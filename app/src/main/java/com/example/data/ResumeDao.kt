package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ResumeDao {
    @Query("SELECT * FROM resume_profiles ORDER BY lastModified DESC")
    fun getAllProfiles(): Flow<List<ResumeProfile>>

    @Query("SELECT * FROM resume_profiles WHERE id = :id")
    fun getProfileById(id: Int): Flow<ResumeProfile?>

    @Query("SELECT * FROM resume_profiles WHERE id = :id")
    suspend fun getProfileByIdSuspend(id: Int): ResumeProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ResumeProfile): Long

    @Delete
    suspend fun deleteProfile(profile: ResumeProfile)

    @Query("DELETE FROM resume_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Int)
}
