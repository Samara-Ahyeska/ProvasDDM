package com.emdia.app.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.emdia.app.AppContainer
import com.emdia.app.EmDiaApp

/** Fábrica única de ViewModels, alimentada pelo [AppContainer]. */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { SessaoViewModel(container().authRepository) }
        initializer { LoginViewModel(container().authRepository) }
        initializer { CadastroViewModel(container().authRepository) }
        initializer { HomeViewModel(container().pendenciaRepository, container().limitesRepository) }
        initializer { ListaViewModel(container().pendenciaRepository) }
        initializer {
            FormularioViewModel(
                createSavedStateHandle(),
                container().pendenciaRepository,
                container().limitesRepository
            )
        }
        initializer { LimitesViewModel(container().pendenciaRepository, container().limitesRepository) }
    }
}

private fun CreationExtras.container(): AppContainer =
    (this[androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as EmDiaApp).container
