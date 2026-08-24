package com.smartlab.federation;

import com.smartlab.core.domain.BookingRequest;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.HashSet;
import java.util.Set;

/** Starts two independent virtual sibling nodes for repeatable federation demonstrations. */
public final class VirtualRmiLabCluster implements AutoCloseable {
    private final Registry firstRegistry;
    private final Registry secondRegistry;
    private final RmiLabNode firstNode;
    private final RmiLabNode secondNode;

    private VirtualRmiLabCluster(Registry firstRegistry, Registry secondRegistry, RmiLabNode firstNode, RmiLabNode secondNode) {
        this.firstRegistry = firstRegistry; this.secondRegistry = secondRegistry; this.firstNode = firstNode; this.secondNode = secondNode;
    }

    public static VirtualRmiLabCluster start(int firstPort, int secondPort) throws Exception {
        Set<java.util.UUID> firstReservations = new HashSet<>();
        Set<java.util.UUID> secondReservations = new HashSet<>();
        Registry firstRegistry = LocateRegistry.createRegistry(firstPort);
        Registry secondRegistry = LocateRegistry.createRegistry(secondPort);
        RmiLabNode first = new RmiLabNode("lab-node-a", request -> reserve(firstReservations, request));
        RmiLabNode second = new RmiLabNode("lab-node-b", request -> reserve(secondReservations, request));
        Naming.rebind("rmi://localhost:" + firstPort + "/smartlab", first);
        Naming.rebind("rmi://localhost:" + secondPort + "/smartlab", second);
        return new VirtualRmiLabCluster(firstRegistry, secondRegistry, first, second);
    }

    private static synchronized boolean reserve(Set<java.util.UUID> reservations, BookingRequest request) {
        return reservations.add(request.requestId());
    }

    @Override public void close() throws Exception {
        java.rmi.server.UnicastRemoteObject.unexportObject(firstNode, true);
        java.rmi.server.UnicastRemoteObject.unexportObject(secondNode, true);
        java.rmi.server.UnicastRemoteObject.unexportObject(firstRegistry, true);
        java.rmi.server.UnicastRemoteObject.unexportObject(secondRegistry, true);
    }
}
