package com.example.data

import kotlinx.coroutines.flow.Flow

class ResumeRepository(private val resumeDao: ResumeDao) {
    val allProfiles: Flow<List<ResumeProfile>> = resumeDao.getAllProfiles()

    fun getProfileById(id: Int): Flow<ResumeProfile?> {
        return resumeDao.getProfileById(id)
    }

    suspend fun getProfileByIdSuspend(id: Int): ResumeProfile? {
        return resumeDao.getProfileByIdSuspend(id)
    }

    suspend fun insertProfile(profile: ResumeProfile): Long {
        return resumeDao.insertProfile(profile)
    }

    suspend fun deleteProfile(profile: ResumeProfile) {
        resumeDao.deleteProfile(profile)
    }

    suspend fun deleteProfileById(id: Int) {
        resumeDao.deleteProfileById(id)
    }
}
