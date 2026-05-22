package com.example.flightsearchapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flightsearchapp.data.FlightDatabase
import com.example.flightsearchapp.data.FlightRepository
import com.example.flightsearchapp.data.SearchPreferences
import com.example.flightsearchapp.ui.theme.FlightSearchAppTheme
import com.example.flightsearchapp.ui_.FlightSearchScreen
import com.example.flightsearchapp.viewmodel.FlightViewModel
import com.example.flightsearchapp.viewmodel.FlightViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = FlightDatabase.getDatabase(applicationContext)
        val preferences = SearchPreferences(applicationContext)
        val repository = FlightRepository(
            dao = database.flightDao(),
            preferences = preferences
        )
        val factory = FlightViewModelFactory(repository)

        setContent {
            FlightSearchAppTheme {
                val flightViewModel: FlightViewModel = viewModel(factory = factory)

                FlightSearchScreen(
                    viewModel = flightViewModel
                )
            }
        }
    }
}