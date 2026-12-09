package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_themes")
data class SavedThemeEntity(
  @PrimaryKey val id: String,
  val name: String,
  val description: String,
  val themeJson: String,
  val sourcePresetId: String?,
  val updatedAt: Long,
)

@Dao
interface SavedThemeDao {
  @Query("SELECT * FROM saved_themes ORDER BY updatedAt DESC")
  fun observeAll(): Flow<List<SavedThemeEntity>>

  @Query("SELECT * FROM saved_themes WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): SavedThemeEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: SavedThemeEntity)

  @Query("UPDATE saved_themes SET name = :newName, themeJson = :updatedJson, updatedAt = :updatedAt WHERE id = :id")
  suspend fun rename(id: String, newName: String, updatedJson: String, updatedAt: Long)

  @Query("DELETE FROM saved_themes WHERE id = :id")
  suspend fun deleteById(id: String)
}

@Database(entities = [SavedThemeEntity::class], version = 1, exportSchema = false)
abstract class StudioDatabase : RoomDatabase() {
  abstract fun savedThemeDao(): SavedThemeDao

  companion object {
    @Volatile private var instance: StudioDatabase? = null

    fun getInstance(context: Context): StudioDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                StudioDatabase::class.java,
                "wa_glass_studio.db",
              )
              .build()
              .also { instance = it }
        }
  }
}
