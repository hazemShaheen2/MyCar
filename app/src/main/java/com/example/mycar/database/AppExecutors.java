package com.example.mycar.database;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AppExecutors {
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private AppExecutors() {}

    public static ExecutorService io() {
        return IO;
    }
}
