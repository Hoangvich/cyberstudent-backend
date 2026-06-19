package com.example.cyberstudent.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class KafkaReplyTracker {
    private final ConcurrentHashMap<String, CompletableFuture<String>> trackers = new ConcurrentHashMap<>();

    public CompletableFuture<String> createTracker(String jobId) {
        CompletableFuture<String> future = new CompletableFuture<>();
        trackers.put(jobId, future);
        return future;
    }

    public void complete(String jobId, String result) {
        CompletableFuture<String> future = trackers.remove(jobId);
        if (future != null) {
            future.complete(result);
        }
    }

    public void fail(String jobId, Throwable error) {
        CompletableFuture<String> future = trackers.remove(jobId);
        if (future != null) {
            future.completeExceptionally(error);
        }
    }
}
