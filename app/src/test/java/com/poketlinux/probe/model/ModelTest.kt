package com.poketlinux.probe.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ModelTest {

    @Test
    fun statusLabelsAreSpanish() {
        assertEquals("CONFIRMADO", Status.CONFIRMED.label)
        assertEquals("NO DISPONIBLE", Status.NOT_AVAILABLE.label)
        assertEquals("ACCESO DENEGADO", Status.ACCESS_DENIED.label)
        assertEquals("ERROR", Status.ERROR.label)
        assertEquals("PENDIENTE DE VERIFICACION", Status.PENDING.label)
    }

    @Test
    fun checkResultDefaultsErrorToNull() {
        val cr = CheckResult("id", "title", "value", Status.CONFIRMED, "method", "ctx", 123L)
        assertEquals(null, cr.error)
    }

    @Test
    fun checkResultHoldsError() {
        val cr = CheckResult("id", "title", "value", Status.ERROR, "method", "ctx", 123L, "boom")
        assertEquals("boom", cr.error)
    }

    @Test
    fun sectionHoldsChecks() {
        val s = Section("Dispositivo", emptyList())
        assertEquals("Dispositivo", s.name)
        assertEquals(0, s.checks.size)
    }

    @Test
    fun probeReportHoldsSectionsAndTimestamp() {
        val r = ProbeReport(listOf(Section("A", emptyList())), 42L)
        assertEquals(1, r.sections.size)
        assertEquals(42L, r.generatedAt)
    }
}
