package com.example.carappservice

import android.content.Intent
import androidx.car.app.Screen
import androidx.car.app.Session
import com.example.carappservice.screen.MainScreen

class PlacesSession : Session() {
    override fun onCreateScreen(intent: Intent): Screen {
        return MainScreen(carContext)
    }
}