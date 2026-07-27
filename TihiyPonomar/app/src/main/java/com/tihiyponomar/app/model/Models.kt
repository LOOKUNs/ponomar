package com.tihiyponomar.app.model

enum class ServiceType(val title: String) {
    LITURGY("Божественная Литургия"),
    HIERARCHICAL("Архиерейская Литургия"),
    VESPERS("Всенощное бдение"),
    PANIKHIDA("Панихида")
}

enum class Role(val title: String) {
    ALTAR("Старший алтарник"),
    BELL("Звонарь"),
    PROSPHORA("Просфорник"),
    NOVICE("Послушник")
}

data class ServiceStep(
    val id: Int,
    val title: String,
    val description: String,
    val critical: Boolean = false,          // критический момент — сильная вибрация
    val tip: String? = null
)

data class ServiceLogEntry(
    val id: Long = System.currentTimeMillis(),
    val serviceType: ServiceType,
    val role: Role,
    val date: Long = System.currentTimeMillis(),
    val note: String = "",
    val completedSteps: Int = 0,
    val totalSteps: Int = 0
)
