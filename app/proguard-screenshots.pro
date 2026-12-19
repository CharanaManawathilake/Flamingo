# Keep rules for running the screenshot suite against the release-type devRelease build.
# Applied ONLY when building with -PscreenshotsOnDevRelease=true (../capture_screenshots.ps1),
# so normal devRelease/release outputs are unchanged. The androidTest code seeds demo data
# through these app classes, which R8 would otherwise strip or rename.
# Regenerate after changing the screenshot tests: list the app classes they reference with
#   jdeps -verbose:class <androidTest classes>/dev/charana/flamingo/screenshots

-keep class dev.charana.flamingo.AppDatabase { *; }
-keep class dev.charana.flamingo.MainActivity { *; }
-keep class dev.charana.flamingo.data.local.dao.FileMovedDao { *; }
-keep class dev.charana.flamingo.data.local.dao.RunHistoryDao { *; }
-keep class dev.charana.flamingo.data.preferences.AppColorSource { *; }
-keep class dev.charana.flamingo.data.preferences.AppPreferences { *; }
-keep class dev.charana.flamingo.data.preferences.AppPreferences$Companion { *; }
-keep class dev.charana.flamingo.data.preferences.AppThemeMode { *; }
-keep class dev.charana.flamingo.data.preferences.FolderAccessMode { *; }
-keep class dev.charana.flamingo.data.preferences.PrimaryRuleAction { *; }
-keep class dev.charana.flamingo.data.preferences.SwipeAction { *; }
-keep class dev.charana.flamingo.data.preferences.ThemePaletteStyle { *; }
-keep class dev.charana.flamingo.data.preferences.UpdateCheckSchedule { *; }
-keep class dev.charana.flamingo.data.preferences.UserPreferencesRepository { *; }
-keep class dev.charana.flamingo.data.repository.RuleRepository { *; }
-keep class dev.charana.flamingo.devtools.DemoRuleSeed { *; }
-keep class dev.charana.flamingo.devtools.DevMockFileMove { *; }
-keep class dev.charana.flamingo.di.DevOptionsDependenciesEntryPoint { *; }
-keep class dev.charana.flamingo.domain.model.ConflictPolicy { *; }
-keep class dev.charana.flamingo.domain.model.FileMoved { *; }
-keep class dev.charana.flamingo.domain.model.FileOrientation { *; }
-keep class dev.charana.flamingo.domain.model.FileUndoStatus { *; }
-keep class dev.charana.flamingo.domain.model.HistorySortDirection { *; }
-keep class dev.charana.flamingo.domain.model.HistorySortKey { *; }
-keep class dev.charana.flamingo.domain.model.OperationMode { *; }
-keep class dev.charana.flamingo.domain.model.Rule { *; }
-keep class dev.charana.flamingo.domain.model.RuleIcon { *; }
-keep class dev.charana.flamingo.domain.model.RuleSchedule { *; }
-keep class dev.charana.flamingo.domain.model.RunHistory { *; }
-keep class dev.charana.flamingo.domain.model.RunStatus { *; }
-keep class dev.charana.flamingo.domain.model.ScheduleType { *; }
-keep class dev.charana.flamingo.domain.model.TriggerType { *; }

# Top-level screenshot seeding hook in SettingsScreen.kt. Nothing in the app calls it, so R8 would
# otherwise strip it and the androidTest fails with NoSuchMethodError.
-keep class dev.charana.flamingo.ui.screens.settings.SettingsScreenKt {
    void seedSettingsCollapsedSectionKeysForScreenshots(java.util.Set);
}

# The Hilt component implementing the entry point the tests use.
-keep class * implements dev.charana.flamingo.di.DevOptionsDependenciesEntryPoint { *; }

# Libraries the androidTest APK shares with the app. At runtime the test uses the app APK's copy,
# so anything R8 strips from the app (e.g. androidx.tracing, which only the test runner needs)
# fails with NoClassDefFoundError / NoSuchMethodError. Derived from the test APK's references
# (Compose UI test, coroutines test, AndroidX Test, Room migration tests); kept by package so
# edits to the tests don't need new rules.
-keep class androidx.activity.** { *; }
-keep class androidx.arch.core.** { *; }
-keep class androidx.collection.** { *; }
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }
-keep class androidx.concurrent.futures.** { *; }
-keep class androidx.core.** { *; }
-keep class androidx.lifecycle.** { *; }
-keep class androidx.room.** { *; }
-keep class androidx.sqlite.** { *; }
-keep class androidx.tracing.** { *; }
-keep class com.google.common.util.concurrent.ListenableFuture { *; }
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class kotlin.** { *; }
-keep class kotlinx.coroutines.** { *; }
-keep class kotlinx.serialization.** { *; }
