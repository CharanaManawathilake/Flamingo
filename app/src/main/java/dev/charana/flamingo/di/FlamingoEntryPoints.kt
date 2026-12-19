package dev.charana.flamingo.di

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.charana.flamingo.AppDatabase
import dev.charana.flamingo.data.local.dao.FileMovedDao
import dev.charana.flamingo.data.local.dao.RunHistoryDao
import dev.charana.flamingo.data.preferences.UserPreferencesRepository
import dev.charana.flamingo.data.repository.RuleRepository
import dev.charana.flamingo.domain.usecase.ExportRulesUseCase
import dev.charana.flamingo.domain.usecase.ImportRulesUseCase
import dev.charana.flamingo.domain.usecase.RulesAutoExportTrigger
import dev.charana.flamingo.update.AppReviewLauncher
import dev.charana.flamingo.update.PlayInAppUpdateProgressController
import dev.charana.flamingo.update.PlayInAppUpdateStarter
import dev.charana.flamingo.update.PlayUpdateSessionHandle
import dev.charana.flamingo.update.UpdateAvailableNotifier
import dev.charana.flamingo.update.UpdateCheckWorkScheduler

@EntryPoint
@InstallIn(SingletonComponent::class)
interface SettingsDependenciesEntryPoint {
    fun userPreferencesRepository(): UserPreferencesRepository

    fun exportRulesUseCase(): ExportRulesUseCase

    fun importRulesUseCase(): ImportRulesUseCase

    fun rulesAutoExportTrigger(): RulesAutoExportTrigger

    fun playInAppUpdateStarter(): PlayInAppUpdateStarter

    fun playInAppUpdateProgressController(): PlayInAppUpdateProgressController

    fun playUpdateSessionHandle(): PlayUpdateSessionHandle

    fun updateAvailableNotifier(): UpdateAvailableNotifier

    fun updateCheckWorkScheduler(): UpdateCheckWorkScheduler

    fun appReviewLauncher(): AppReviewLauncher

    fun ruleRepository(): RuleRepository
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface DevOptionsDependenciesEntryPoint {
    fun appDatabase(): AppDatabase

    fun userPreferencesRepository(): UserPreferencesRepository

    fun ruleRepository(): RuleRepository

    fun runHistoryDao(): RunHistoryDao

    fun fileMovedDao(): FileMovedDao

    fun updateCheckWorkScheduler(): UpdateCheckWorkScheduler

    fun updateAvailableNotifier(): UpdateAvailableNotifier
}
