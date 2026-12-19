package dev.charana.flamingo.ui.common

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.runtime.Composable

@Composable
fun FlamingoPredictiveBackHandler(
    enabled: Boolean = true,
    onBack: () -> Unit,
) {
    PredictiveBackHandler(enabled = enabled) { progress ->
        progress.collect { }
        onBack()
    }
}
