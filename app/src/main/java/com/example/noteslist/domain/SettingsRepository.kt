package com.example.noteslist.domain

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val stackSpacing: Flow<Float>
    val stackMaxVisible: Flow<Int>
    suspend fun setStackSpacing(dp: Float)
    suspend fun setStackMaxVisible(count: Int)

    companion object {
        const val DEFAULT_STACK_SPACING = 20f
        const val DEFAULT_STACK_MAX_VISIBLE = 3
    }
}
