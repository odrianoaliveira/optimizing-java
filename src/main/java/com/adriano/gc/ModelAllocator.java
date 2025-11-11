package com.adriano.gc;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ModelAllocator implements Runnable {

    public static void main(String[] args) {
        var allocator = new ModelAllocator();
        var thread = new Thread(allocator);
        thread.start();
    }

    private volatile boolean shutdown = false;
    private final double chanceOfLongLived = 0.02;
    private final int multiplierForLongLived = 20;
    private final int x = 1024;
    private final int y = 1024;
    private final int mbPerSec = 50;
    private final int shortLivedMs = 100;
    private final int nThreads = 8;
    private final Executor executor = Executors.newFixedThreadPool(nThreads);

    @Override
    public void run() {
        final int mainSleep = (int) 1000.0 / mbPerSec;

        while (!shutdown) {
            for (int i = 0; i < mbPerSec; i++) {
                var alloc = new ModelObjectAllocation(x, y, lifetime());
                executor.execute(alloc);
                try {
                    Thread.sleep(mainSleep);
                } catch (InterruptedException e) {
                    shutdown = true;
                }
            }
        }
    }

    private int lifetime() {
        var isLongLived = Math.random() < chanceOfLongLived;
        if (isLongLived) {
            return shortLivedMs * multiplierForLongLived;
        }

        return shortLivedMs;
    }

    static class ModelObjectAllocation implements Runnable {
        private final int[][] allocated;
        private final int lifeTime;

        private ModelObjectAllocation(int x, int y, int lifeTime) {
            this.allocated = new int[x][y];
            this.lifeTime = lifeTime;
        }

        @Override
        public void run() {
            try {
                Thread.sleep(lifeTime);
                System.out.println(System.currentTimeMillis() + ": " + allocated.length);
            } catch (InterruptedException e) {
                // Ignore
            }
        }
    }
}
