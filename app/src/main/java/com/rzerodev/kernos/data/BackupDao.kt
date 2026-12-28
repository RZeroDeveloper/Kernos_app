package com.rzerodev.kernos.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

data class DatiBackup(
    val movimenti: List<Movimento>,
    val desideri: List<Desiderio>,
    val tag: List<Tag>,
    val legami: List<DesiderioTag>,
    val ricorrenti: List<Ricorrente> = emptyList()
)

@Dao
interface BackupDao {
    @Query("SELECT * FROM movimenti ORDER BY data, id")
    suspend fun movimenti(): List<Movimento>

    @Query("SELECT * FROM desideri")
    suspend fun desideri(): List<Desiderio>

    @Query("SELECT * FROM tag")
    suspend fun tag(): List<Tag>

    @Query("SELECT * FROM desiderio_tag")
    suspend fun legami(): List<DesiderioTag>

    @Query("SELECT * FROM ricorrenti")
    suspend fun ricorrenti(): List<Ricorrente>

    @Query("DELETE FROM ricorrenti")
    suspend fun svuotaRicorrenti()

    @Insert
    suspend fun inserisciRicorrenti(voci: List<Ricorrente>)

    @Transaction
    suspend fun leggiTutto() =
        DatiBackup(movimenti(), desideri(), tag(), legami(), ricorrenti())

    @Query("DELETE FROM desiderio_tag")
    suspend fun svuotaLegami()

    @Query("DELETE FROM desideri")
    suspend fun svuotaDesideri()

    @Query("DELETE FROM tag")
    suspend fun svuotaTag()

    @Query("DELETE FROM movimenti")
    suspend fun svuotaMovimenti()

    @Insert
    suspend fun inserisciMovimenti(voci: List<Movimento>)

    @Insert
    suspend fun inserisciDesideri(voci: List<Desiderio>)

    @Insert
    suspend fun inserisciTag(voci: List<Tag>)

    @Insert
    suspend fun inserisciLegami(voci: List<DesiderioTag>)

    /** Sostituisce tutto; se qualcosa fallisce non cambia nulla */
    @Transaction
    suspend fun ripristina(dati: DatiBackup) {
        svuotaLegami()
        svuotaDesideri()
        svuotaTag()
        svuotaMovimenti()
        inserisciMovimenti(dati.movimenti)
        inserisciDesideri(dati.desideri)
        inserisciTag(dati.tag)
        inserisciLegami(dati.legami)
        svuotaRicorrenti()
        inserisciRicorrenti(dati.ricorrenti)
    }
}