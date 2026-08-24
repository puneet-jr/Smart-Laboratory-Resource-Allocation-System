package com.smartlab.api.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlab.api.domain.Department;
import com.smartlab.api.domain.Lab;
import com.smartlab.api.domain.ResourceItem;
import com.smartlab.api.domain.ResourceStatus;
import com.smartlab.api.domain.ResourceType;
import com.smartlab.api.domain.Role;
import com.smartlab.api.domain.User;
import com.smartlab.api.repository.DepartmentRepository;
import com.smartlab.api.repository.BookingRequestRepository;
import com.smartlab.api.repository.LabRepository;
import com.smartlab.api.repository.ResourceItemRepository;
import com.smartlab.api.repository.UserRepository;
import com.smartlab.api.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:smartlab;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
class SecurityIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private DepartmentRepository departments;
    @Autowired private BookingRequestRepository bookingRequests;
    @Autowired private LabRepository labs;
    @Autowired private ResourceItemRepository resources;
    @Autowired private UserRepository users;
    @Autowired private PasswordEncoder passwords;
    @Autowired private JwtService jwt;

    private Department department;
    private Lab lab;
    private ResourceItem resource;
    private String studentToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        bookingRequests.deleteAll();
        resources.deleteAll();
        labs.deleteAll();
        users.deleteAll();
        departments.deleteAll();
        department = departments.save(new Department(UUID.randomUUID(), "Computing"));
        lab = labs.save(new Lab(UUID.randomUUID(), "Software Lab", department, "A-101"));
        resource = resources.save(new ResourceItem(UUID.randomUUID(), lab, "Seat 1", ResourceType.SEAT, 1,
                "Java basics", ResourceStatus.AVAILABLE));
        users.save(new User(UUID.randomUUID(), "Student", "student@test.edu", passwords.encode("password123"), Role.STUDENT, department));
        users.save(new User(UUID.randomUUID(), "Admin", "admin@test.edu", passwords.encode("password123"), Role.ADMIN, department));
        studentToken = jwt.issue("student@test.edu", Role.STUDENT);
        adminToken = jwt.issue("admin@test.edu", Role.ADMIN);
    }

    @Test
    void allowsAdminButRejectsStudentForLabCreation() throws Exception {
        String payload = json.writeValueAsString(new LabRequest("New Lab", department.getId(), "A-102"));
        mvc.perform(post("/api/labs").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/labs").header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isForbidden());
    }

    @Test
    void storesStudentBookingRequestAsPending() throws Exception {
        BookingCreateRequest request = new BookingCreateRequest(resource.getId(), Instant.now().plusSeconds(3600),
                Instant.now().plusSeconds(7200), com.smartlab.api.domain.PriorityClass.STUDENT_PROJECT, "Compiler practical");
        mvc.perform(post("/api/booking-requests").header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void exposesSwaggerWithoutAuthentication() throws Exception {
        mvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
    }
}
