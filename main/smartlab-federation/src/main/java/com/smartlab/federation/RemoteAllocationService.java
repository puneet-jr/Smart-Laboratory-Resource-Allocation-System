package com.smartlab.federation;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RemoteAllocationService extends Remote {
    FederatedAllocationResponse requestSpillover(FederatedAllocationRequest request) throws RemoteException;
}
