package com.timemanager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SynchronizedTimeTrackerTest {

    @Test
    void concurrentAdditions_doNotLoseUpdates() throws InterruptedException {
        SynchronizedTimeTracker tracker = new SynchronizedTimeTracker();
        Thread[] threads = new Thread[4];

        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    tracker.addSeconds(1);
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }

        assertEquals(4000, tracker.getTotalSeconds());
    }
}
