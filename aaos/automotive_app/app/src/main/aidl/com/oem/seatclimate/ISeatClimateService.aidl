package com.oem.seatclimate;

import com.oem.seatclimate.ISeatClimateCallback;

interface ISeatClimateService {
    const int SEAT_DRIVER = 1;
    const int SEAT_FRONT_PASSENGER = 2;

    const int HEAT_LEVEL_OFF = 0;
    const int HEAT_LEVEL_LOW = 1;
    const int HEAT_LEVEL_HIGH = 2;

    void setSeatHeatLevel(int seat, int level);
    int getSeatHeatLevel(int seat);
    void registerCallback(ISeatClimateCallback cb);
    void unregisterCallback(ISeatClimateCallback cb);
}