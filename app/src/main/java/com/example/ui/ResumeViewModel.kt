package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Education
import com.example.data.GeminiClient
import com.example.data.Project
import com.example.data.ResumeProfile
import com.example.data.ResumeRepository
import com.example.data.Skill
import com.example.data.WorkExperience
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ResumeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ResumeRepository
    
    init {
        val database = AppDatabase.getDatabase(application)
        repository = ResumeRepository(database.resumeDao())
    }

    // List screen states
    val searchQuery = MutableStateFlow("")
    val allProfiles: StateFlow<List<ResumeProfile>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredProfiles: StateFlow<List<ResumeProfile>> = combine(allProfiles, searchQuery) { profiles, query ->
        if (query.isBlank()) {
            profiles
        } else {
            profiles.filter {
                it.profileName.contains(query, ignoreCase = true) ||
                it.fullName.contains(query, ignoreCase = true) ||
                it.professionalTitle.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active edit/preview state
    val currentProfile = MutableStateFlow<ResumeProfile?>(null)
    
    // AI state
    val isGenerating = MutableStateFlow(false)
    val suggestedSkills = MutableStateFlow<List<String>>(emptyList())
    val aiErrorMessage = MutableStateFlow<String?>(null)

    fun selectProfile(profileId: Int) {
        viewModelScope.launch {
            if (profileId == -1) {
                // Initialize a new profile
                currentProfile.value = ResumeProfile(
                    profileName = "New Resume Profile",
                    lastModified = System.currentTimeMillis()
                )
                suggestedSkills.value = emptyList()
                aiErrorMessage.value = null
            } else {
                repository.getProfileByIdSuspend(profileId)?.let { profile ->
                    currentProfile.value = profile
                    suggestedSkills.value = emptyList()
                    aiErrorMessage.value = null
                }
            }
        }
    }

    fun updateCurrentProfile(updated: ResumeProfile) {
        currentProfile.value = updated.copy(lastModified = System.currentTimeMillis())
    }

    fun saveCurrentProfile() {
        val profile = currentProfile.value ?: return
        viewModelScope.launch {
            val id = repository.insertProfile(profile)
            // Keep the id in the current active profile if it was auto-generated
            if (profile.id == 0) {
                currentProfile.value = profile.copy(id = id.toInt())
            }
        }
    }

    fun deleteProfile(profileId: Int) {
        viewModelScope.launch {
            repository.deleteProfileById(profileId)
        }
    }

    // AI Actions
    fun polishSummary() {
        val profile = currentProfile.value ?: return
        val currentSummary = profile.summary
        val title = profile.professionalTitle.ifBlank { "Professional" }
        
        if (currentSummary.isBlank()) {
            aiErrorMessage.value = "Please enter some summary text first to polish!"
            return
        }

        viewModelScope.launch {
            isGenerating.value = true
            aiErrorMessage.value = null
            val result = GeminiClient.polishSummary(currentSummary, title)
            isGenerating.value = false
            
            if (result == "API_KEY_MISSING") {
                aiErrorMessage.value = "Gemini API Key is missing. Please configure it in the Secrets Panel in AI Studio."
            } else if (result.startsWith("Error:")) {
                aiErrorMessage.value = result
            } else {
                updateCurrentProfile(profile.copy(summary = result))
            }
        }
    }

    fun polishExperienceDescription(index: Int) {
        val profile = currentProfile.value ?: return
        val experience = profile.experiences.getOrNull(index) ?: return
        val currentDesc = experience.description
        val role = experience.role.ifBlank { "Employee" }

        if (currentDesc.isBlank()) {
            aiErrorMessage.value = "Please enter some description details first to polish!"
            return
        }

        viewModelScope.launch {
            isGenerating.value = true
            aiErrorMessage.value = null
            val result = GeminiClient.polishExperience(currentDesc, role)
            isGenerating.value = false

            if (result == "API_KEY_MISSING") {
                aiErrorMessage.value = "Gemini API Key is missing. Please configure it in the Secrets Panel in AI Studio."
            } else if (result.startsWith("Error:")) {
                aiErrorMessage.value = result
            } else {
                val updatedList = profile.experiences.toMutableList()
                updatedList[index] = experience.copy(description = result)
                updateCurrentProfile(profile.copy(experiences = updatedList))
            }
        }
    }

    fun fetchSkillSuggestions() {
        val profile = currentProfile.value ?: return
        val title = profile.professionalTitle
        
        if (title.isBlank()) {
            aiErrorMessage.value = "Please enter a Professional Title on the Info tab first to suggest skills!"
            return
        }

        viewModelScope.launch {
            isGenerating.value = true
            aiErrorMessage.value = null
            val suggestions = GeminiClient.suggestSkills(title)
            isGenerating.value = false

            if (suggestions.isEmpty()) {
                aiErrorMessage.value = "Could not load suggestions. Please ensure Gemini API Key is configured in AI Studio secrets."
            } else {
                // Filter out skills already added
                val currentSkillNames = profile.skills.map { it.name.lowercase() }
                suggestedSkills.value = suggestions.filter { it.lowercase() !in currentSkillNames }
            }
        }
    }

    fun clearAIError() {
        aiErrorMessage.value = null
    }
}
