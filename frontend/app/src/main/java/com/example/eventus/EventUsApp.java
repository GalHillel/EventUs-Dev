package com.example.eventus;

import android.app.Application;

import com.example.eventus.data.Session;

public class EventUsApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Session.init(this);
    }
}
