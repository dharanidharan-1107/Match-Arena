package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.QueueJoinEvent;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulated player session producer running on a virtual thread.
 * Waits a randomized jitter interval before publishing a QueueJoinEvent
 * into the bounded intake queue.
 */
public class QueueJoinProducer implements Runnable {

    private final int playerId;
    private final String region;
    private final BlockingQueue<QueueJoinEvent> boundedQueue;
    private final int maxJitterMs;

    public QueueJoinProducer(int playerId, String region,
                             BlockingQueue<QueueJoinEvent> boundedQueue, int maxJitterMs) {
        if (playerId <= 0) {
            throw new IllegalArgumentException("Player ID must be positive: " + playerId);
        }
        if (region == null || region.trim().isEmpty()) {
            throw new IllegalArgumentException("Region cannot be blank");
        }
        if (boundedQueue == null) {
            throw new IllegalArgumentException("Bounded queue cannot be null");
        }
        this.playerId = playerId;
        this.region = region.trim().toUpperCase();
        this.boundedQueue = boundedQueue;
        this.maxJitterMs = Math.max(0, maxJitterMs);
    }

    @Override
    public void run() {
        try {
            if (maxJitterMs > 0) {
                Thread.sleep(ThreadLocalRandom.current().nextInt(maxJitterMs + 1));
            }
            QueueJoinEvent event = new QueueJoinEvent(playerId, region, System.nanoTime());
            boundedQueue.put(event);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
