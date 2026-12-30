package com.rzerodev.kernos.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.time.LocalDate

enum class TipoMovimento { SPESA, ENTRATA }

/** Vale per le spese; le entrate restano in ALTRO */
enum class Categoria(val nome: String) {
    CIBO("Cibo"),
    USCITE("Uscite"),
    SALUTE("Salute"),
    CURA_PERSONALE("Cura Personale"),
    TRASPORTI("Trasporti"),
    VIAGGI("Viaggi"),
    SHOPPING("Shopping"),
    REGALI("Regali"),
    CASA("Casa"),
    ABBONAMENTI("Abbonamenti"),
    ISTRUZIONE ("Istruzione"),
    ALTRO("Altro")
}

@Entity(tableName = "movimenti", indices = [Index("data")])
data class Movimento(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: TipoMovimento,
    val data: LocalDate,
    val importoCentesimi: Long,
    val descrizione: String,
    @ColumnInfo(defaultValue = "ALTRO") val categoria: Categoria = Categoria.ALTRO
)

@Entity(tableName = "desideri")
data class Desiderio(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val prezzoCentesimi: Long,
    val note: String = "",
    val acquistato: Boolean = false,
    @ColumnInfo(defaultValue = "1") val priorita: Int = 1,
    @ColumnInfo(defaultValue = "") val lista: String = "",
    val movimentoId: Long? = null
)

@Entity(tableName = "tag", indices = [Index(value = ["nome"], unique = true)])
data class Tag(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(collate = ColumnInfo.NOCASE) val nome: String
)

@Entity(
    tableName = "desiderio_tag",
    primaryKeys = ["desiderioId", "tagId"],
    foreignKeys = [
        ForeignKey(
            entity = Desiderio::class,
            parentColumns = ["id"],
            childColumns = ["desiderioId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Tag::class,
            parentColumns = ["id"],
            childColumns = ["tagId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tagId")]
)
data class DesiderioTag(
    val desiderioId: Long,
    val tagId: Long
)

data class DesiderioConTag(
    @Embedded val desiderio: Desiderio,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = DesiderioTag::class,
            parentColumn = "desiderioId",
            entityColumn = "tagId"
        )
    )
    val tag: List<Tag>
)