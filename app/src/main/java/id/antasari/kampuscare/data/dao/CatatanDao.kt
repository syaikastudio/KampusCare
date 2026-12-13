import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CatatanDao {

    @Insert
    suspend fun insert(catatan: CatatanEntity): Long

    @Update
    suspend fun update(catatan: CatatanEntity)

    @Delete
    suspend fun delete(catatan: CatatanEntity)

    @Query("SELECT * FROM catatan_fasilitas WHERE id = :id")
    suspend fun getById(id: Int): CatatanEntity?

    @Query("""
        SELECT * FROM catatan_fasilitas
        ORDER BY waktuDibuat DESC, id DESC
    """)
    fun getTerbaru(): Flow<List<CatatanEntity>>

    @Query("""
        SELECT * FROM catatan_fasilitas
        ORDER BY waktuDibuat ASC, id ASC
    """)
    fun getTerlama(): Flow<List<CatatanEntity>>

    @Query("SELECT COUNT(*) FROM catatan_fasilitas")
    fun getJumlah(): Flow<Int>
}