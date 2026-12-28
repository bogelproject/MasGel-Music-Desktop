package com.metrolist.desktop.utils

internal fun isMasGelCrashReportingAvailable(): Boolean =
    !System.getenv("MASGEL_SENTRY_DSN").isNullOrBlank()
