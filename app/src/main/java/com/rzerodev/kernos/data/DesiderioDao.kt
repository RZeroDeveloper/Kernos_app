package com.rzerodev.kernos.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface DesiderioDao {
    @Transaction
    @Query("SELECT * FROM desideri ORDER BY acquistato, nome COLLATE NOCASE")
    fun tutti(): Flow<List<DesiderioConTag>>

    @Query("SELECT * FROM tag ORDER BY nome")
    fun tuttiITag(): Flow<List<Tag>>

    @Upsert
    suspend fun upsert(desiderio: Desiderio): Long

    @Delete
    suspend fun elimina(desiderio: Desiderio)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserisciTag(tag: Tag): Long

    @Query("SELECT id FROM tag WHERE nome = :nome")
    suspend fun idTag(nome: String): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun collega(legame: DesiderioTag)

    @Query("DELETE FROM desiderio_tag WHERE desiderioId = :desiderioId")
    suspend fun scollegaTutti(desiderioId: Long)

    @Transaction
    suspend fun salva(desiderio: Desiderio, nomiTag: List<String>) {
        val risultato = upsert(desiderio)
        // In caso di modifica upsert restituisce -1
        val id = if (desiderio.id == 0L) risultato else desiderio.id
        scollegaTutti(id)
        nomiTag.map { it.trim() }.filter { it.isNotEmpty() }.forEach { nome ->
            inserisciTag(Tag(nome = nome))
            collega(DesiderioTag(id, idTag(nome)))
        }
    }

    @Query("UPDATE desideri SET acquistato = 1, prezzoCentesimi = :importo WHERE id = :id AND acquistato = 0")
    suspend fun segnaAcquistato(id: Long, importo: Long): Int

    @Insert
    suspend fun inserisciMovimento(movimento: Movimento)

    @Transaction
    suspend fun acquista(desiderio: Desiderio, importoCentesimi: Long, data: LocalDate) {
        if (segnaAcquistato(desiderio.id, importoCentesimi) == 1) {
            inserisciMovimento(
                Movimento(
                    tipo = TipoMovimento.SPESA,
                    data = data,
                    importoCentesimi = importoCentesimi,
                    descrizione = desiderio.nome,
                    categoria = Categoria.SHOPPING
                )
            )
        }
    }
}