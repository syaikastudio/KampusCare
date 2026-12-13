@Database(
    entities = [CatatanEntity::class],
    version = 1,
    exportSchema = true
)
abstract class KampusCareDatabase : RoomDatabase() {

    abstract fun catatanDao(): CatatanDao
}