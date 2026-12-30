package com.rzerodev.kernos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Movimento::class, Desiderio::class, Tag::class, DesiderioTag::class, Ricorrente::class],
    version = 7,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class KernosDatabase : RoomDatabase() {
    abstract fun movimentoDao(): MovimentoDao
    abstract fun desiderioDao(): DesiderioDao
    abstract fun backupDao(): BackupDao
    abstract fun ricorrenteDao(): RicorrenteDao

    companion object {
        private val DA_6_A_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE desideri ADD COLUMN movimentoId INTEGER")
            }
        }
        private val DA_5_A_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ricorrenti ADD COLUMN frequenza TEXT NOT NULL DEFAULT 'MENSILE'")
            }
        }
        private val DA_4_A_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE desideri ADD COLUMN lista TEXT NOT NULL DEFAULT ''")
            }
        }
        private val DA_3_A_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE desideri ADD COLUMN priorita INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val DA_2_A_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ricorrenti` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`tipo` TEXT NOT NULL, `descrizione` TEXT NOT NULL, " +
                            "`importoCentesimi` INTEGER NOT NULL, `categoria` TEXT NOT NULL, " +
                            "`giorno` INTEGER NOT NULL, `prossima` INTEGER NOT NULL)"
                )
            }
        }

        private val DA_1_A_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE movimenti ADD COLUMN categoria TEXT NOT NULL DEFAULT 'ALTRO'"
                )
            }
        }

        @Volatile
        private var istanza: KernosDatabase? = null

        fun get(context: Context): KernosDatabase =
            istanza ?: synchronized(this) {
                istanza ?: Room.databaseBuilder(
                    context.applicationContext,
                    KernosDatabase::class.java,
                    "kernos.db"
                ).addMigrations(DA_1_A_2, DA_2_A_3, DA_3_A_4, DA_4_A_5, DA_5_A_6, DA_6_A_7).build().also { istanza = it }
            }
    }
}