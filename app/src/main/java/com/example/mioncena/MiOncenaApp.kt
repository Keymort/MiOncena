package com.example.mioncena

import android.app.Application
import com.example.mioncena.data.AppDatabase
import com.example.mioncena.data.Repository

/** Contenedor sencillo de dependencias: una sola base de datos y un solo repositorio. */
class MiOncenaApp : Application() {
    val repository: Repository by lazy {
        Repository(AppDatabase.get(this), this)
    }
}
