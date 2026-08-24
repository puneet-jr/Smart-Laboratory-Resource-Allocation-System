package com.smartlab.api.api.concurrent;

import com.smartlab.api.domain.BookingRequest;
import com.smartlab.api.domain.Department;
import com.smartlab.api.domain.Lab;
import com.smartlab.api.domain.PriorityClass;
import com.smartlab.api.domain.ResourceItem;
import com.smartlab.api.domain.ResourceStatus;
import com.smartlab.api.domain.ResourceType;
import com.smartlab.api.domain.Role;
import com.smartlab.api.domain.User;
import com.smartlab.api.repository.BookingDecisionAuditRepository;
import com.smartlab.api.repository.BookingRequestRepository;
import com.smartlab.api.repository.DepartmentRepository;
import com.smartlab.api.repository.LabRepository;
import com.smartlab.api.repository.ResourceItemRepository;
import com.smartlab.api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:concurrency;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
class ConcurrentConfirmationIntegrationTest {
    @Autowired private BookingConfirmationService confirmations;
    @Autowired private BookingRequestRepository bookingRequests;
    @Autowired private BookingDecisionAuditRepository audits;
    @Autowired private DepartmentRepository departments;
    @Autowired private LabRepository labs;
    @Autowired private ResourceItemRepository resources;
    @Autowired private UserRepository users;
    @Autowired private PasswordEncoder passwords;

    private BookingRequest first;
    private BookingRequest second;

    @BeforeEach
    void setUp() {
        audits.deleteAll();
        bookingRequests.deleteAll();
        resources.deleteAll();
        labs.deleteAll();
        users.deleteAll();
        departments.deleteAll();
        Department department = departments.save(new Department(UUID.randomUUID(), "Computing"));
        Lab lab = labs.save(new Lab(UUID.randomUUID(), "Software Lab", department, "A-101"));
        ResourceItem resource = resources.save(new ResourceItem(UUID.randomUUID(), lab, "Seat 1", ResourceType.SEAT, 1,
                "Java basics", ResourceStatus.AVAILABLE));
        User student = users.save(new User(UUID.randomUUID(), "Student", "student@test.edu", passwords.encode("password123"),
                Role.STUDENT, department));
        users.save(new User(UUID.randomUUID(), "Admin", "admin@test.edu", passwords.encode("password123"), Role.ADMIN, department));
        Instant start = Instant.now().plusSeconds(3600);
        first = bookingRequests.save(new BookingRequest(UUID.randomUUID(), student, resource, start, start.plusSeconds(3600),
                PriorityClass.STUDENT_PROJECT, "First request"));
        second = bookingRequests.save(new BookingRequest(UUID.randomUUID(), student, resource, start.plusSeconds(900), start.plusSeconds(4500),
                PriorityClass.STUDENT_PROJECT, "Overlapping request"));
    }

    @Test
    void confirmsAtMostOneOverlappingRequestUnderConcurrentLoad() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            List<Future<Boolean>> results = List.of(
                    executor.submit(() -> confirm(first.getId(), ready, start)),
                    executor.submit(() -> confirm(second.getId(), ready, start)));
            ready.await();
            start.countDown();
            long confirmed = results.stream().filter(this::completedSuccessfully).count();

            assertThat(confirmed).isEqualTo(1);
            assertThat(audits.count()).isEqualTo(1);
        } finally {
            executor.shutdownNow();
        }
    }

    private boolean confirm(UUID id, CountDownLatch ready, CountDownLatch start) throws Exception {
        ready.countDown();
        start.await();
        try {
            confirmations.confirm(id, "admin@test.edu");
            return true;
        } catch (BookingConflictException exception) {
            return false;
        }
    }

    private boolean completedSuccessfully(Future<Boolean> result) {
        try {
            return result.get();
        } catch (Exception exception) {
            throw new AssertionError("Concurrent confirmation failed unexpectedly", exception);
        }
    }
}
