package com.muliamaulana.weatherapp.domain.util

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

private val UpdatedTimeFormat = LocalDateTime.Format {
    hour()
    char('.')
    minute()
}

fun formatOfflineLabel(cachedAt: Long): String {
    return formatOfflineLabel(cachedAt, TimeZone.currentSystemDefault())
}

internal fun formatOfflineLabel(
    cachedAt: Long,
    timeZone: TimeZone
): String {
    val updatedAt = Instant.fromEpochMilliseconds(cachedAt)
        .toLocalDateTime(timeZone)
    return "Offline · diperbarui ${UpdatedTimeFormat.format(updatedAt)}"
}
