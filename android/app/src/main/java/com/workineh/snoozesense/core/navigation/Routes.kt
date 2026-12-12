package com.workineh.snoozesense.core.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val DASHBOARD = "dashboard"
    const val MONITORING = "monitoring"
    const val HISTORY = "history"
    const val REPORTS = "reports"
    const val REPORT_DETAIL = "report/{sessionId}"
    const val SETTINGS = "settings"

    fun reportDetail(sessionId: Long) = "report/$sessionId"
}
