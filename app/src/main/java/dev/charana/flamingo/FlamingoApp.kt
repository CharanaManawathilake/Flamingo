package dev.charana.flamingo

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import dev.charana.flamingo.data.preferences.UserPreferencesRepository
import dev.charana.flamingo.data.repository.RunHistoryRepository
import dev.charana.flamingo.diagnostics.DiagnosticLog
import dev.charana.flamingo.update.UpdateApkCacheMaintenance
import dev.charana.flamingo.update.UpdateAvailableNotifier
import dev.charana.flamingo.update.UpdateCheckWorkScheduler
import dev.charana.flamingo.worker.LogPruneWorker
import dev.charana.flamingo.worker.RuleTrashSweepWorker
import dev.charana.flamingo.worker.RunNotificationChannels
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class FlamingoApp :
    Application(),
    Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var userPreferencesRepository: Lazy<UserPreferencesRepository>

    @Inject
    lateinit var updateApkCacheMaintenance: UpdateApkCacheMaintenance

    @Inject
    lateinit var updateCheckWorkScheduler: UpdateCheckWorkScheduler

    @Inject
    lateinit var updateAvailableNotifier: UpdateAvailableNotifier

    @Inject
    lateinit var runHistoryRepository: Lazy<RunHistoryRepository>

    private val appStartupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() =
            Configuration
                .Builder()
                .setWorkerFactory(workerFactory)
                .build()

    override fun onCreate() {
        super.onCreate()
        val processStartedAt = System.currentTimeMillis()
        DiagnosticLog.installCrashHandler(this)
        DiagnosticLog.record(this, "FlamingoApp.onCreate started")
        appStartupScope.launch {
            runCatching {
                val prefs = userPreferencesRepository.get()
                prefs.migrateLegacyEnhancedShadingPreferenceIfNeeded()
                prefs.migrateLegacyCustomSeedIfNeeded()
                prefs.migrateLegacyAutoCheckToScheduleIfNeeded()
                prefs.migrateLegacyBlackThemeIfNeeded()
                prefs.migrateDeferredFolderAccessIfNeeded()
                updateCheckWorkScheduler.syncFromPreferences()
            }.onFailure { error ->
                DiagnosticLog.record(this@FlamingoApp, "Startup preference migration/update scheduling failed", error)
            }
            runCatching {
                runHistoryRepository
                    .get()
                    .reconcileInterruptedRuns(
                        startedBefore = processStartedAt,
                        errorMessage = getString(R.string.history_run_interrupted),
                    ).takeIf { interruptedCount -> interruptedCount > 0 }
                    ?.let { interruptedCount ->
                        DiagnosticLog.record(
                            this@FlamingoApp,
                            "Marked stale in-progress runs as interrupted: count=$interruptedCount",
                        )
                    }
            }.onFailure { error ->
                DiagnosticLog.record(this@FlamingoApp, "Interrupted run reconciliation failed", error)
            }
        }
        updateAvailableNotifier.ensureNotificationChannel()
        RunNotificationChannels.ensure(this)
        updateApkCacheMaintenance.enqueueStartupCleanup(appStartupScope)
        scheduleLogPruneWorker()
        scheduleRuleTrashSweepWorker()
    }

    private fun scheduleLogPruneWorker() {
        val request = PeriodicWorkRequestBuilder<LogPruneWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            LogPruneWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    private fun scheduleRuleTrashSweepWorker() {
        val request = PeriodicWorkRequestBuilder<RuleTrashSweepWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            RuleTrashSweepWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }
}
