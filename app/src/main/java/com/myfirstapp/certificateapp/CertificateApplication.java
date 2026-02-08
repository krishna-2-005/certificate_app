package com.myfirstapp.certificateapp;

import android.app.Application;
import androidx.multidex.MultiDexApplication;
import com.google.firebase.FirebaseApp;

public class CertificateApplication extends MultiDexApplication {
    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);
    }
}