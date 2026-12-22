package com.poketlinux.probe.diagnostics

import com.poketlinux.probe.model.Status
import org.junit.Assert.assertEquals
import org.junit.Test

class NodeChecksTest {
    @Test
    fun classify_missingNodeIsNotAvailable() {
        assertEquals(Status.NOT_AVAILABLE, NodeChecks.classify(false, false, false))
    }

    @Test
    fun classify_statErrorIsError() {
        assertEquals(Status.ERROR, NodeChecks.classify(true, true, false))
    }

    @Test
    fun classify_openDeniedIsAccessDenied() {
        assertEquals(Status.ACCESS_DENIED, NodeChecks.classify(true, false, true))
    }

    @Test
    fun classify_okIsConfirmed() {
        assertEquals(Status.CONFIRMED, NodeChecks.classify(true, false, false))
    }
}
