package com.example

import android.app.Application
import com.example.data.ChispaRepository
import com.example.data.ai.PlaceholderTutorAiRepository
import com.example.data.ai.TutorAiRepository
import com.example.data.local.ChispaDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.speech.VoiceController

class ChispaApp : Application() {
    val database: ChispaDatabase by lazy { ChispaDatabase.getInstance(this) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(this) }
    val repository: ChispaRepository by lazy { ChispaRepository(database.chispaDao(), preferencesRepository) }
    val tutorAi: TutorAiRepository by lazy { PlaceholderTutorAiRepository() }
    val voiceController: VoiceController by lazy { VoiceController(this) }
}
