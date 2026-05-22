package com.example.flightsearchapp.data

class FlightRepository(
    private val dao: FlightDao,
    private val preferences: SearchPreferences
) {
    val savedSearchText = preferences.searchText

    fun searchAirports(query: String) = dao.searchAirports(query)

    fun getDestinations(departureCode: String) =
        dao.getDestinations(departureCode)

    fun getFavorites() = dao.getFavorites()

    fun isFavorite(departureCode: String, destinationCode: String) =
        dao.isFavorite(departureCode, destinationCode)

    suspend fun saveSearchText(text: String) {
        preferences.saveSearchText(text)
    }

    suspend fun addFavorite(departureCode: String, destinationCode: String) {
        dao.insertFavorite(
            Favorite(
                departureCode = departureCode,
                destinationCode = destinationCode
            )
        )
    }

    suspend fun removeFavorite(departureCode: String, destinationCode: String) {
        dao.deleteFavorite(departureCode, destinationCode)
    }
}