package com.smartlab.federation;

import com.smartlab.core.domain.BookingRequest;

import java.io.Serializable;

public record FederatedAllocationRequest(BookingRequest bookingRequest, double distancePenalty) implements Serializable {
}
