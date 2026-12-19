package dev.charana.flamingo.ui.feedback

import dev.charana.flamingo.domain.model.OperationMode
import dev.charana.flamingo.domain.usecase.UndoResult
import org.junit.Assert.assertFalse
import org.junit.Test

class UndoUserMessageTest {
    @Test
    fun concurrentUndoResultReturnsNullUserMessage() {
        val result =
            UndoResult(
                totalReversed = 0,
                totalFailed = 0,
                errors = emptyList(),
                operationMode = OperationMode.MOVE,
                isAlreadyInProgress = true,
            )

        assertFalse(
            "Concurrent undo should not display a user failure message",
            result.shouldDisplayUserMessage(),
        )
    }
}
