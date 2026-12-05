package com.muliamaulana.weatherapp.ios

import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull

class KoinHelperTest {

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `weatherService starts Koin once and returns a service`() {
        KoinHelper.start()
        KoinHelper.start()

        assertNotNull(KoinHelper.weatherService())
    }
}
