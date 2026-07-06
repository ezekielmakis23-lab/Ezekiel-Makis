package com.example.data

import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    @TypeConverter
    fun fromExperienceList(list: List<WorkExperience>?): String? {
        if (list == null) return null
        val type = Types.newParameterizedType(List::class.java, WorkExperience::class.java)
        return moshi.adapter<List<WorkExperience>>(type).toJson(list)
    }

    @TypeConverter
    fun toExperienceList(json: String?): List<WorkExperience>? {
        if (json == null) return null
        val type = Types.newParameterizedType(List::class.java, WorkExperience::class.java)
        return moshi.adapter<List<WorkExperience>>(type).fromJson(json) ?: emptyList()
    }

    @TypeConverter
    fun fromEducationList(list: List<Education>?): String? {
        if (list == null) return null
        val type = Types.newParameterizedType(List::class.java, Education::class.java)
        return moshi.adapter<List<Education>>(type).toJson(list)
    }

    @TypeConverter
    fun toEducationList(json: String?): List<Education>? {
        if (json == null) return null
        val type = Types.newParameterizedType(List::class.java, Education::class.java)
        return moshi.adapter<List<Education>>(type).fromJson(json) ?: emptyList()
    }

    @TypeConverter
    fun fromSkillList(list: List<Skill>?): String? {
        if (list == null) return null
        val type = Types.newParameterizedType(List::class.java, Skill::class.java)
        return moshi.adapter<List<Skill>>(type).toJson(list)
    }

    @TypeConverter
    fun toSkillList(json: String?): List<Skill>? {
        if (json == null) return null
        val type = Types.newParameterizedType(List::class.java, Skill::class.java)
        return moshi.adapter<List<Skill>>(type).fromJson(json) ?: emptyList()
    }

    @TypeConverter
    fun fromProjectList(list: List<Project>?): String? {
        if (list == null) return null
        val type = Types.newParameterizedType(List::class.java, Project::class.java)
        return moshi.adapter<List<Project>>(type).toJson(list)
    }

    @TypeConverter
    fun toProjectList(json: String?): List<Project>? {
        if (json == null) return null
        val type = Types.newParameterizedType(List::class.java, Project::class.java)
        return moshi.adapter<List<Project>>(type).fromJson(json) ?: emptyList()
    }
}
