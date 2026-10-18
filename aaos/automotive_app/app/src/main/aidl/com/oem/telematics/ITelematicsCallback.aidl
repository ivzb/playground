package com.oem.telematics;

oneway interface ITelematicsCallback {
    void onDiagnosticReceived(in String payloadJson);
}
