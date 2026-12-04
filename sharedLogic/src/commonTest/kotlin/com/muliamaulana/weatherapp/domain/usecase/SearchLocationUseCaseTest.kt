package com.muliamaulana.weatherapp.domain.usecase

import com.muliamaulana.weatherapp.domain.model.Location
import com.muliamaulana.weatherapp.domain.repository.LocationRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SearchLocationUseCaseTest {

    private class FakeLocationRepository : LocationRepository {
        val queries = mutableListOf<String>()

        override suspend fun searchLocation(
            query: String
        ): Result<List<Location>> {
            queries += query
            return Result.success(emptyList())
        }
    }

    @Test
    fun `short query does not call repository`() = runTest {
        val repository = FakeLocationRepository()
        val useCase = SearchLocationUseCase(repository)

        val result = useCase(" M ")

        assertEquals(emptyList(), result.getOrThrow())
        assertEquals(emptyList(), repository.queries)
    }

    @Test
    fun `query is trimmed before searching`() = runTest {
        val repository = FakeLocationRepository()
        val useCase = SearchLocationUseCase(repository)

        useCase("  Medan  ")

        assertEquals(listOf("Medan"), repository.queries)
    }
}
