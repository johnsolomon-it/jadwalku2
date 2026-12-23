package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun count(): Int

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query("SELECT COUNT(*) FROM notes")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface SpinDao {
    @Query("SELECT * FROM spin_items ORDER BY sortOrder ASC, id ASC")
    fun observeItems(): Flow<List<SpinItemEntity>>

    @Query("SELECT COUNT(*) FROM spin_items")
    suspend fun itemCount(): Int

    @Insert
    suspend fun insertItem(item: SpinItemEntity)

    @Insert
    suspend fun insertItems(items: List<SpinItemEntity>)

    @Query("DELETE FROM spin_items WHERE id = :id")
    suspend fun deleteItemById(id: Long)

    @Query("DELETE FROM spin_items")
    suspend fun clearItems()

    @Transaction
    suspend fun replaceAllItems(labels: List<String>) {
        clearItems()
        insertItems(labels.mapIndexed { idx, label -> SpinItemEntity(label = label, sortOrder = idx) })
    }

    @Query("SELECT * FROM spin_setlists ORDER BY createdAt DESC")
    fun observeSetlists(): Flow<List<SpinSetlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSetlist(setlist: SpinSetlistEntity)

    @Query("DELETE FROM spin_setlists WHERE id = :id")
    suspend fun deleteSetlistById(id: String)
}
