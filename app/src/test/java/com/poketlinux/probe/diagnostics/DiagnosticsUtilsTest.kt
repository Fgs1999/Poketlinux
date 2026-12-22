package com.poketlinux.probe.diagnostics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DiagnosticsUtilsTest {

    @Test
    fun summarizeCpu_countsProcessorsAndHardware() {
        val cpuInfo = """
            processor   : 0
            processor   : 1
            processor   : 2
            processor   : 3
            Hardware    : Qualcomm Technologies, Inc SM6115
            CPU part    : 0xd05
            CPU part    : 0xd05
        """.trimIndent()
        val result = DiagnosticsUtils.summarizeCpu(cpuInfo)
        assertTrue(result.contains("nucleos=4"))
        assertTrue(result.contains("parts=0xd05"))
        assertTrue(result.contains("hardware=Qualcomm Technologies, Inc SM6115"))
    }

    @Test
    fun summarizeCpu_returnsErrorWhenInputIsError() {
        val result = DiagnosticsUtils.summarizeCpu("ERROR: File not found")
        assertEquals("ERROR: File not found", result)
    }

    @Test
    fun summarizeCpu_handlesEmptyInput() {
        val result = DiagnosticsUtils.summarizeCpu("")
        assertEquals("nucleos=0", result)
    }

    @Test
    fun extractMeminfo_returnsValueForKey() {
        val text = "MemTotal:       3912340 kB\nMemFree:         123456 kB\nMemAvailable:   2345678 kB\n"
        assertEquals("2345678 kB", DiagnosticsUtils.extractMeminfo(text, "MemAvailable"))
    }

    @Test
    fun extractMeminfo_returnsNullWhenKeyMissing() {
        val text = "MemTotal:       3912340 kB\n"
        assertNull(DiagnosticsUtils.extractMeminfo(text, "SwapTotal"))
    }

    @Test
    fun parseGroups_extractsGroupIds() {
        val status = "Name:   test\nGroups:  1000 1001 3003\n"
        assertEquals(listOf(1000, 1001, 3003), DiagnosticsUtils.parseGroups(status))
    }

    @Test
    fun parseGroups_returnsEmptyWhenNoGroupsLine() {
        val status = "Name:   test\n"
        assertEquals(emptyList<Int>(), DiagnosticsUtils.parseGroups(status))
    }

    @Test
    fun parseGroups_handlesEmptyGroups() {
        val status = "Groups:\n"
        assertEquals(emptyList<Int>(), DiagnosticsUtils.parseGroups(status))
    }

    @Test
    fun parseCap_returnsValue() {
        val status = "CapEff:  00000000a80425fb\nCapBnd:  00000000a80425fb\n"
        assertEquals("00000000a80425fb", DiagnosticsUtils.parseCap(status, "CapEff:"))
    }

    @Test
    fun parseCap_returnsNotAvailableWhenMissing() {
        val status = "Name: test\n"
        assertEquals("no disponible", DiagnosticsUtils.parseCap(status, "CapEff:"))
    }

    @Test
    fun parseProcField_returnsValue() {
        val status = "Seccomp: 2\n"
        assertEquals("2", DiagnosticsUtils.parseProcField(status, "Seccomp:"))
    }

    @Test
    fun parseSeccomp_returnsValue() {
        val status = "Seccomp: 0\n"
        assertEquals("0", DiagnosticsUtils.parseSeccomp(status))
    }

    @Test
    fun formatBytes_returnsString() {
        assertEquals("12345", DiagnosticsUtils.formatBytes(12345L))
    }

    @Test
    fun readText_returnsContentForExistingFile() {
        val tmp = File.createTempFile("probe-test", ".txt")
        tmp.writeText("  hello world  ")
        assertEquals("hello world", DiagnosticsUtils.readText(tmp.absolutePath))
        tmp.delete()
    }

    @Test
    fun readText_returnsErrorForMissingFile() {
        val result = DiagnosticsUtils.readText("/nonexistent/path/file.txt")
        assertTrue(result.startsWith("ERROR:"))
    }

    @Test
    fun readFirstLine_returnsFirstLine() {
        val tmp = File.createTempFile("probe-test", ".txt")
        tmp.writeText("first line\nsecond line\n")
        assertEquals("first line", DiagnosticsUtils.readFirstLine(tmp.absolutePath))
        tmp.delete()
    }

    @Test
    fun readFirstLine_returnsErrorForMissingFile() {
        val result = DiagnosticsUtils.readFirstLine("/nonexistent/path/file.txt")
        assertTrue(result.startsWith("ERROR:"))
    }
}
