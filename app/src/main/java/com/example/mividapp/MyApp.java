package com.example.mividapp;

import android.app.Application;
import com.google.firebase.FirebaseApp;

public class MyApp extends Application {
    private static MyApp INSTANCE;

    public static MyApp get() { return INSTANCE; }

    @Override public void onCreate() {
        super.onCreate();
        INSTANCE = this;
        // INICIALIZACIÓN OBLIGATORIA
        FirebaseApp.initializeApp(this);
    }
}