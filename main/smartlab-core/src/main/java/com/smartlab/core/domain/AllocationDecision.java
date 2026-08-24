package com.smartlab.core.domain;

import java.util.UUID;

public record AllocationDecision(UUID requestId, AllocationStatus status, double score, String reason) {
}
