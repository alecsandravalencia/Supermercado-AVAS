package com.example.miprimeraaplicacion.data.repository

import com.example.miprimeraaplicacion.data.local.UserDao
import com.example.miprimeraaplicacion.data.local.UserEntity
import kotlinx.coroutines.flow.Flow

class UserRepository(
    private val dao: UserDao
) {
    val users: Flow<List<UserEntity>> = dao.observeAll()
}
