package com.rzerodev.kernos.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "ricorrenti")
data class Ricorrente(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: TipoMovimento,
    val descrizione: String,
    val importoCentesimi: Long,
    val categoria: Categoria,
    /** Giorno del mese scelto, es. 31 */
    val giorno: Int,
    val prossima: LocalDate
)

/** Stesso giorno del mese dopo, o l'ultimo se il mese è più corto */
fun meseSuccessivo(data: LocalDate, giorno: Int): LocalDate {
    val mese = YearMonth.from(data).plusMonths(1)
    return mese.atDay(minOf(giorno, mese.lengthOfMonth()))
}

@Dao
interface RicorrenteDao {
    @Query("SELECT * FROM ricorrenti ORDER BY prossima")
    fun tutti(): Flow<List<Ricorrente>>

    @Insert
    suspend fun inserisci(ricorrente: Ricorrente)

    @Delete
    suspend fun elimina(ricorrente: Ricorrente)

    @Update
    suspend fun aggiorna(ricorrente: Ricorrente)

    @Query("SELECT * FROM ricorrenti WHERE prossima <= :oggi")
    suspend fun scaduti(oggi: LocalDate): List<Ricorrente>

    @Insert
    suspend fun inserisciMovimento(movimento: Movimento)

    /** Registra tutte le scadenze arrivate, anche se l'app è rimasta chiusa per mesi */
    @Transaction
    suspend fun genera(oggi: LocalDate) {
        scaduti(oggi).forEach { voce ->
            var data = voce.prossima
            while (data <= oggi) {
                inserisciMovimento(
                    Movimento(
                        tipo = voce.tipo,
                        data = data,
                        importoCentesimi = voce.importoCentesimi,
                        descrizione = voce.descrizione,
                        categoria = voce.categoria
                    )
                )
                data = meseSuccessivo(data, voce.giorno)
            }
            aggiorna(voce.copy(prossima = data))
        }
    }
}