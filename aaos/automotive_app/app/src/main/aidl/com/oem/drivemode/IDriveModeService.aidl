package com.oem.drivemode;

import com.oem.drivemode.IDriveModeCallback;

interface IDriveModeService {
    const int DRIVE_MODE_ECO = 0;
    const int DRIVE_MODE_NORMAL = 1;
    const int DRIVE_MODE_SPORT = 2;

    int getDriveMode();
    void registerCallback(IDriveModeCallback cb);
    void unregisterCallback(IDriveModeCallback cb);
}