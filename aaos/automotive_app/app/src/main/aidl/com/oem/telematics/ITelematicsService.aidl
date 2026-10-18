package com.oem.telematics;

import com.oem.telematics.ITelematicsCallback;

interface ITelematicsService {
    void triggerEmergencyPing(String reason);
    void registerCallback(ITelematicsCallback cb);
    void unregisterCallback(ITelematicsCallback cb);
}
