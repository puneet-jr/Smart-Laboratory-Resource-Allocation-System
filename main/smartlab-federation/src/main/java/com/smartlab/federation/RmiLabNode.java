package com.smartlab.federation;

import com.smartlab.core.algorithm.AllocationScorer;
import com.smartlab.core.algorithm.UsageSnapshot;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/** A lab-owned RMI endpoint. Its persistence adapter will be connected in Phase 3. */
public class RmiLabNode extends UnicastRemoteObject implements RemoteAllocationService {
    private final String nodeName;
    private final LocalAvailabilityGateway availabilityGateway;

    public RmiLabNode(String nodeName, LocalAvailabilityGateway availabilityGateway) throws RemoteException {
        this.nodeName = nodeName;
        this.availabilityGateway = availabilityGateway;
    }

    @Override
    public FederatedAllocationResponse requestSpillover(FederatedAllocationRequest request) {
        double score = AllocationScorer.score(request.bookingRequest(), UsageSnapshot.EMPTY) - request.distancePenalty();
        boolean accepted = availabilityGateway.tryReserve(request.bookingRequest());
        return new FederatedAllocationResponse(request.bookingRequest().requestId(), accepted, nodeName, score,
                accepted ? "Reserved by remote lab node" : "No compatible remote slot available");
    }

    @FunctionalInterface
    public interface LocalAvailabilityGateway {
        boolean tryReserve(com.smartlab.core.domain.BookingRequest request);
    }
}
