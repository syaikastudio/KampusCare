package id.antasari.kampuscare.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import id.antasari.kampuscare.data.entity.CatatanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatatanDao {

    @Insert
    suspend fun insert(catatan: CatatanEntity): Long

    @Update
    suspend fun update(catatan: CatatanEntity): Int

    @Query("SELECT * FROM catatan WHERE id = :id")
    suspend fun getById(id: Long): CatatanEntity?

    @Query("DELETE FROM catatan WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT COUNT(*) FROM catatan")
    suspend fun hitung(): Int

    @Query("SELECT * FROM catatan WHERE id = :id")
    fun observeById(id: Long): Flow<CatatanEntity?>

    @Query("SELECT * FROM catatan ORDER BY waktuDibuat ASC, id ASC")
    fun observeTerlama(): Flow<List<CatatanEntity>>

    @Query("SELECT * FROM catatan ORDER BY waktuDibuat DESC, id DESC")
    fun observeTerbaru(): Flow<List<CatatanEntity>>

    @Query("SELECT COUNT(*) FROM catatan")
    fun observeJumlah(): Flow<Int>
}
