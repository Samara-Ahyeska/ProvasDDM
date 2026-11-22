package com.example.prova6.repository

import com.example.prova6.data.OverviewMock
import com.example.prova6.model.OverviewUiState

class OverviewRepository {
    fun getOverviewState(): OverviewUiState = OverviewMock.initialState()
}