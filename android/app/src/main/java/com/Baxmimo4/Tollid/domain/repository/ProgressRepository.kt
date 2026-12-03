package com.Baxmimo4.Tollid.domain.repository

import com.Baxmimo4.Tollid.domain.model.Progress

interface ProgressRepository {
    fun load(): Progress
    fun save(progress: Progress)
    fun clear()
}
