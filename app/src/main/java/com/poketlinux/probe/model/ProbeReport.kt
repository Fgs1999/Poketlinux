package com.poketlinux.probe.model

data class Section(val name: String, val checks: List<CheckResult>)

data class ProbeReport(
    val sections: List<Section>,
    val generatedAt: Long
)
