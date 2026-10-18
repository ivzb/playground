package com.oem.seatclimate;

oneway interface ISeatClimateCallback {
    void onSeatHeatLevelChanged(int seat, int level);
    void onSeatTemperatureChanged(int seat, float temperatureCelsius);
}