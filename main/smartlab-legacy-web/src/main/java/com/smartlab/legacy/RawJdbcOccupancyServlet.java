package com.smartlab.legacy;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/** Read-only raw JDBC report retained for the Servlet/JDBC syllabus demonstration. */
@WebServlet("/jdbc-occupancy")
public class RawJdbcOccupancyServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain");
        try (Connection connection = DriverManager.getConnection(env("SMARTLAB_DB_URL", "jdbc:postgresql://localhost:5432/smartlab"), env("SMARTLAB_DB_USER", "smartlab"), env("SMARTLAB_DB_PASSWORD", "smartlab"));
             PreparedStatement statement = connection.prepareStatement("select count(*) from booking_requests where status in ('CONFIRMED', 'CHECKED_IN')");
             ResultSet result = statement.executeQuery()) {
            result.next(); response.getWriter().println("Active bookings: " + result.getLong(1));
        } catch (Exception exception) { response.sendError(503, "Reporting database unavailable"); }
    }
    private String env(String name, String fallback) { String value = System.getenv(name); return value == null || value.isBlank() ? fallback : value; }
}
