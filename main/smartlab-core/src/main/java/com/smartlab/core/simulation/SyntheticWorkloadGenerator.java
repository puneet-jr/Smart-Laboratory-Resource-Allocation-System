package com.smartlab.core.simulation;

import com.smartlab.core.domain.BookingRequest;
import com.smartlab.core.domain.PriorityClass;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/** Deterministic generator: the same specification always yields the same request sequence. */
public final class SyntheticWorkloadGenerator {
    public List<BookingRequest> generate(WorkloadSpec spec) {
        Random random = new Random(spec.seed());
        List<UUID> resources = identifiers(spec.resourceCount(), random);
        List<UUID> requesters = identifiers(spec.requesterCount(), random);
        List<BookingRequest> requests = new ArrayList<>();
        PriorityClass[] priorities = PriorityClass.values();
        for (int index = 0; index < spec.requestCount(); index++) {
            int duration = spec.minimumDurationMinutes()
                    + random.nextInt(spec.maximumDurationMinutes() - spec.minimumDurationMinutes() + 1);
            int latestStart = Math.max(0, spec.horizonMinutes() - duration);
            Instant startsAt = spec.startsAt().plusSeconds(random.nextInt(latestStart + 1) * 60L);
            requests.add(new BookingRequest(new UUID(random.nextLong(), random.nextLong()),
                    resources.get(random.nextInt(resources.size())), requesters.get(random.nextInt(requesters.size())),
                    new UUID(0L, 1L), priorities[random.nextInt(priorities.length)], startsAt,
                    startsAt.plusSeconds(duration * 60L), random.nextDouble() >= spec.incompatibleRate(), "synthetic-" + index));
        }
        return List.copyOf(requests);
    }

    private List<UUID> identifiers(int count, Random random) {
        List<UUID> identifiers = new ArrayList<>();
        for (int index = 0; index < count; index++) identifiers.add(new UUID(random.nextLong(), random.nextLong()));
        return identifiers;
    }
}
