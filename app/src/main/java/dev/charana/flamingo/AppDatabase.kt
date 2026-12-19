package dev.charana.flamingo

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.charana.flamingo.data.local.dao.FileMovedDao
import dev.charana.flamingo.data.local.dao.RuleDao
import dev.charana.flamingo.data.local.dao.RunHistoryDao
import dev.charana.flamingo.data.local.database.Converters
import dev.charana.flamingo.data.local.entity.FileMovedEntity
import dev.charana.flamingo.data.local.entity.RuleEntity
import dev.charana.flamingo.data.local.entity.RunHistoryEntity

const val APP_DATABASE_NAME = "flamingo.db"
const val LEGACY_APP_DATABASE_NAME = "media_organizer.db"

@Database(
    entities = [RuleEntity::class, RunHistoryEntity::class, FileMovedEntity::class],
    // Literal required by Room KSP. Keep in sync with [dev.charana.flamingo.domain.export.APP_DATABASE_SCHEMA_VERSION].
    version = 15,
    exportSchema = true,
    // 2 -> 3, 5 -> 6, 6 -> 7, 7 -> 8, 8 -> 9, 9 -> 10, 10 -> 11, 11 -> 12, and 12 -> 13 are manual migrations
    // in [dev.charana.flamingo.di.DatabaseModule].
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
    ],
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun ruleDao(): RuleDao

    abstract fun runHistoryDao(): RunHistoryDao

    abstract fun fileMovedDao(): FileMovedDao
}
