package com.poketlinux.probe.model

enum class Status(val label: String) {
    CONFIRMED("CONFIRMADO"),
    NOT_AVAILABLE("NO DISPONIBLE"),
    ACCESS_DENIED("ACCESO DENEGADO"),
    ERROR("ERROR"),
    PENDING("PENDIENTE DE VERIFICACION")
}
