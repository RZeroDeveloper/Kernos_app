package com.rzerodev.kernos.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.ColumnInfo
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
    val giorno: Int,
    val prossima: LocalDate,
    @ColumnInfo(defaultValue = "MENSILE") val frequenza: Frequenza = Frequenza.MENSILE
)

enum class Frequenza(val nome: String, val mesi: Long) {
    SETTIMANALE("Ogni settimana", 0),
    MENSILE("Ogni mese", 1),
    TRIMESTRALE("Ogni 3 mesi", 3),
    ANNUALE("Ogni anno", 12)
}

fun scadenzaSuccessiva(data: LocalDate, giorno: Int, frequenza: Frequenza): LocalDate {
    if (frequenza == Frequenza.SETTIMANALE) return data.plusWeeks(1)
    val mese = YearMonth.from(data).plusMonths(frequenza.mesi)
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
                data = scadenzaSuccessiva(data, voce.giorno, voce.frequenza)
            }
            aggiorna(voce.copy(prossima = data))
        }
    }
}