package com.smartlab.federation;

import java.rmi.Naming;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Remote failures return an empty result so the caller can keep a local-only service available. */
public class RmiSpilloverClient {
    private final ExecutorService calls = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "smartlab-rmi-spillover");
        thread.setDaemon(true);
        return thread;
    });
    private Instant circuitOpenUntil = Instant.EPOCH;

    public Optional<FederatedAllocationResponse> request(String rmiUrl, FederatedAllocationRequest request) {
        return request(List.of(rmiUrl), request, Duration.ofSeconds(2));
    }

    /** Local-only fallback is represented by Optional.empty(); callers never need to fail a booking request on RMI loss. */
    public synchronized Optional<FederatedAllocationResponse> request(List<String> rmiUrls, FederatedAllocationRequest request,
                                                                       Duration timeout) {
        if (Instant.now().isBefore(circuitOpenUntil)) return Optional.empty();
        for (String rmiUrl : rmiUrls) {
            try {
                FederatedAllocationResponse response = calls.submit(() -> {
                    RemoteAllocationService remote = (RemoteAllocationService) Naming.lookup(rmiUrl);
                    return remote.requestSpillover(request);
                }).get(timeout.toMillis(), TimeUnit.MILLISECONDS);
                if (response.accepted()) return Optional.of(response);
            } catch (Exception ignored) {
                // Try the next sibling node. The circuit opens only after every node failed.
            }
        }
        circuitOpenUntil = Instant.now().plusSeconds(30);
        return Optional.empty();
    }

    public synchronized boolean isCircuitOpen() { return Instant.now().isBefore(circuitOpenUntil); }

    public void close() { calls.shutdownNow(); }

    /* Kept as a source-compatible helper for single-node demonstrations. */
    public Optional<FederatedAllocationResponse> requestLegacy(String rmiUrl, FederatedAllocationRequest request) {
        try {
            RemoteAllocationService remote = (RemoteAllocationService) Naming.lookup(rmiUrl);
            return Optional.of(remote.requestSpillover(request));
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }
}
