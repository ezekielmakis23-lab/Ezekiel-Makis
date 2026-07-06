package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WorkExperience(
    val company: String = "",
    val role: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val description: String = ""
)

@JsonClass(generateAdapter = true)
data class Education(
    val institution: String = "",
    val degree: String = "",
    val fieldOfStudy: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val details: String = ""
)

@JsonClass(generateAdapter = true)
data class Skill(
    val name: String = "",
    val level: String = "Intermediate" // "Beginner", "Intermediate", "Expert"
)

@JsonClass(generateAdapter = true)
data class Project(
    val name: String = "",
    val role: String = "",
    val link: String = "",
    val description: String = "",
    val technologies: String = ""
)

@Entity(tableName = "resume_profiles")
data class ResumeProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val profileName: String = "My Resume",
    val lastModified: Long = System.currentTimeMillis(),
    val templateType: String = "MODERN", // "MODERN", "CREATIVE", "CLASSIC"
    val themeColorHex: String = "#1E3A8A", // Blue 900
    
    // Personal Info
    val fullName: String = "",
    val professionalTitle: String = "",
    val email: String = "",
    val phone: String = "",
    val location: String = "",
    val website: String = "",
    val linkedin: String = "",
    val github: String = "",
    val summary: String = "",
    
    // Resume Sections
    val experiences: List<WorkExperience> = emptyList(),
    val educations: List<Education> = emptyList(),
    val skills: List<Skill> = emptyList(),
    val projects: List<Project> = emptyList()
)
