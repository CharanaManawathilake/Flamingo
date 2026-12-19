package dev.charana.flamingo.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dev.charana.flamingo.data.preferences.UserPreferencesRepository
import dev.charana.flamingo.diagnostics.DiagnosticLog
import dev.charana.flamingo.domain.usecase.ExportRulesUseCase

@HiltWorker
class ScheduledRulesExportWorker
    @AssistedInject
    constructor(
        @Assisted private val context: Context,
        @Assisted params: WorkerParameters,
        private val userPreferencesRepository: UserPreferencesRepository,
        private val exportRulesUseCase: ExportRulesUseCase,
    ) : CoroutineWorker(context, params) {
        override suspend fun doWork(): Result {
            val prefs = userPreferencesRepository.getPreferencesSnapshot()
            val backupDestinations =
                listOf(
                    prefs.exportFolderUri,
                    prefs.cloudExportFolderUri,
                ).filter { it.isNotBlank() }
            if (!prefs.scheduledExportEnabled || backupDestinations.isEmpty()) {
                return Result.success()
            }
            return exportRulesUseCase.exportRulesToTreeUris(backupDestinations).fold(
                onSuccess = { fileNames ->
                    DiagnosticLog.record(
                        context,
                        "Scheduled backup export completed: destinations=${backupDestinations.size}, files=${fileNames.size}",
                    )
                    Result.success()
                },
                onFailure = { error ->
                    val attemptNumber = runAttemptCount + 1
                    val willRetry = attemptNumber < MAX_RUN_ATTEMPTS_PER_PERIOD
                    DiagnosticLog.record(
                        context,
                        "Scheduled backup export failed: destinations=${backupDestinations.size}, " +
                            "attempt=$attemptNumber, willRetry=$willRetry",
                        error,
                    )
                    if (willRetry) {
                        Result.retry()
                    } else {
                        Result.failure()
                    }
                },
            )
        }

        companion object {
            const val WORK_NAME = "scheduled_rules_export"
            private const val MAX_RUN_ATTEMPTS_PER_PERIOD = 3
        }
    }
