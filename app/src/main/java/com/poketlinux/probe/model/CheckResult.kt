package com.poketlinux.probe.model

data class CheckResult(
    val id: String,
    val title: String,
    val value: String,
    val status: Status,
    val method: String,
    val processContext: String,
    val timestamp: Long,
    val error: String? = null
)
