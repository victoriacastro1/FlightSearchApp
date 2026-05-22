package com.example.flightsearchapp.ui_

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.flightsearchapp.data.Airport
import com.example.flightsearchapp.data.Favorite
import com.example.flightsearchapp.viewmodel.FlightViewModel

@Composable
fun FlightSearchScreen(viewModel: FlightViewModel) {

    val searchText by viewModel.searchText.collectAsState()
    val suggestions by viewModel.suggestions.collectAsState()
    val selectedAirport by viewModel.selectedAirport.collectAsState()
    val destinations by viewModel.destinations.collectAsState()
    val favorites by viewModel.favorites.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Búsqueda de vuelos",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchText,
            onValueChange = { viewModel.onSearchTextChange(it) },
            label = { Text("Ingrese aeropuerto o código IATA") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {
            searchText.isBlank() -> {
                Text(
                    text = "Rutas favoritas",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn {
                    items(favorites) { favorite ->
                        FavoriteItem(favorite)
                    }
                }
            }

            selectedAirport == null -> {
                Text(
                    text = "Sugerencias",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn {
                    items(suggestions) { airport ->
                        AirportSuggestionItem(
                            airport = airport,
                            onClick = {
                                viewModel.selectAirport(airport)
                            }
                        )
                    }
                }
            }

            else -> {
                Text(
                    text = "Vuelos desde ${selectedAirport!!.iataCode}",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn {
                    items(destinations) { destination ->
                        FlightRouteItem(
                            departure = selectedAirport!!,
                            destination = destination,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AirportSuggestionItem(
    airport: Airport,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = airport.iataCode,
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = airport.name)
        }
    }
}

@Composable
fun FlightRouteItem(
    departure: Airport,
    destination: Airport,
    viewModel: FlightViewModel
) {
    val isFavorite by viewModel
        .isFavorite(departure.iataCode, destination.iataCode)
        .collectAsState(initial = false)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Salida: ${departure.iataCode}",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(text = departure.name)

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Destino: ${destination.iataCode}",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(text = destination.name)
            }

            IconButton(
                onClick = {
                    viewModel.toggleFavorite(
                        departure.iataCode,
                        destination.iataCode,
                        isFavorite
                    )
                }
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
                    contentDescription = "Favorito"
                )
            }
        }
    }
}

@Composable
fun FavoriteItem(favorite: Favorite) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Ruta favorita",
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = "${favorite.departureCode} → ${favorite.destinationCode}")
        }
    }
}