package com.smartlab.federation;

import java.io.Serializable;
import java.util.UUID;

public record FederatedAllocationResponse(UUID requestId, boolean accepted, String labNode, double finalScore,
                                          String reason) implements Serializable {
}
