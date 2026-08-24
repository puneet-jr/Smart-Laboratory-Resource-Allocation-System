package com.smartlab.federation;

import com.smartlab.core.domain.BookingRequest;
import com.smartlab.core.domain.PriorityClass;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class FederatedAllocationRequestTest {
    @Test
    void serializesItsCoreRequestForRmiTransport() {
        BookingRequest request = new BookingRequest(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                PriorityClass.RESEARCH, Instant.parse("2026-01-01T09:00:00Z"), Instant.parse("2026-01-01T10:00:00Z"), true, "test");
        assertDoesNotThrow(() -> {
            try (ObjectOutputStream output = new ObjectOutputStream(new ByteArrayOutputStream())) {
                output.writeObject(new FederatedAllocationRequest(request, 5));
            }
        });
    }
}
