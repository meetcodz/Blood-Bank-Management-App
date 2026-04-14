package com.bloodbank.app;

import android.app.Application;
import org.osmdroid.config.Configuration;

public class BloodBankApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Configure OSMDroid
        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().load(
                this,
                getSharedPreferences("osmdroid", MODE_PRIVATE)
        );
    }
}
