package com.rzerodev.kernos.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimentoDao {
    @Query("SELECT * FROM movimenti ORDER BY data DESC, id DESC")
    fun tutti(): Flow<List<Movimento>>

    @Query("SELECT * FROM movimenti")
    suspend fun elenco(): List<Movimento>

    @Insert
    suspend fun inserisci(movimenti: List<Movimento>)

    @Upsert
    suspend fun salva(movimento: Movimento)

    @Delete
    suspend fun elimina(movimento: Movimento)
}