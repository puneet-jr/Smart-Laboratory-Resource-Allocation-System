package com.smartlab.api.api.concurrent;

import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/** Serializes local confirmation attempts per resource; PostgreSQL remains the cross-instance authority. */
@Component
public class ResourceLockCoordinator {
    private final ConcurrentHashMap<UUID, ReentrantLock> locks = new ConcurrentHashMap<>();

    public <T> T withResourceLock(UUID resourceId, Supplier<T> operation) {
        ReentrantLock lock = locks.computeIfAbsent(resourceId, ignored -> new ReentrantLock(true));
        lock.lock();
        try {
            return operation.get();
        } finally {
            lock.unlock();
        }
    }
}
