package com.example.flightsearchapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightDao {

    @Query("""
        SELECT * FROM airport
        WHERE UPPER(name) LIKE '%' || UPPER(:query) || '%'
        OR UPPER(iata_code) LIKE '%' || UPPER(:query) || '%'
        ORDER BY passengers DESC
    """)
    fun searchAirports(query: String): Flow<List<Airport>>

    @Query("""
        SELECT * FROM airport
        WHERE iata_code != :departureCode
        ORDER BY passengers DESC
    """)
    fun getDestinations(departureCode: String): Flow<List<Airport>>

    @Query("SELECT * FROM favorite")
    fun getFavorites(): Flow<List<Favorite>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorite(favorite: Favorite)

    @Query("""
        DELETE FROM favorite
        WHERE departure_code = :departureCode
        AND destination_code = :destinationCode
    """)
    suspend fun deleteFavorite(
        departureCode: String,
        destinationCode: String
    )

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM favorite
            WHERE departure_code = :departureCode
            AND destination_code = :destinationCode
        )
    """)
    fun isFavorite(
        departureCode: String,
        destinationCode: String
    ): Flow<Boolean>
}