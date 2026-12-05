package com.muliamaulana.weatherapp.domain.util

import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class OfflineLabelTest {

    @Test
    fun `formatOfflineLabel shows the update time in the given time zone`() {
        val cachedAt = Instant.parse("2026-12-05T02:41:00Z").toEpochMilliseconds()

        assertEquals(
            "Offline · diperbarui 09.41",
            formatOfflineLabel(cachedAt, TimeZone.of("Asia/Jakarta"))
        )
    }
}
