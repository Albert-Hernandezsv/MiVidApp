package com.example.mividapp;

import android.app.Application;

public class MyApp extends Application {
    private static MyApp INSTANCE;
    public static MyApp get() { return INSTANCE; }

    @Override public void onCreate() {
        super.onCreate();
        INSTANCE = this;
        // FirebaseApp.initializeApp(this); // opcional
    }
}
