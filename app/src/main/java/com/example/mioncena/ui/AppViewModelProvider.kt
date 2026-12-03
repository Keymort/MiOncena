package com.example.mioncena.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mioncena.MiOncenaApp
import com.example.mioncena.ui.formations.FormationEditViewModel
import com.example.mioncena.ui.formations.FormationsViewModel
import com.example.mioncena.ui.matches.MatchEditViewModel
import com.example.mioncena.ui.matches.MatchesViewModel
import com.example.mioncena.ui.players.PlayerEditViewModel
import com.example.mioncena.ui.players.PlayersViewModel

/** Fábrica única para crear todos los ViewModels con el repositorio de la app. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { PlayersViewModel(app().repository) }
        initializer { PlayerEditViewModel(createSavedStateHandle(), app().repository, app()) }
        initializer { FormationsViewModel(app().repository) }
        initializer { FormationEditViewModel(createSavedStateHandle(), app().repository) }
        initializer { MatchesViewModel(app().repository) }
        initializer { MatchEditViewModel(createSavedStateHandle(), app().repository) }
    }
}

fun CreationExtras.app(): MiOncenaApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MiOncenaApp
