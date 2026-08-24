package com.smartlab.legacy;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;

/** Servlet/JSP kiosk adapter. It delegates writes to Spring so it cannot bypass allocation guarantees. */
@WebServlet("/walk-in")
public class WalkInRegistrationServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            Instant startsAt = Instant.parse(request.getParameter("startsAt"));
            Instant endsAt = Instant.parse(request.getParameter("endsAt"));
            String body = "{\"resourceItemId\":\"" + json(request.getParameter("resourceId")) + "\",\"requestedStart\":\"" + startsAt
                    + "\",\"requestedEnd\":\"" + endsAt + "\",\"priorityClass\":\"" + json(request.getParameter("priorityClass"))
                    + "\",\"purpose\":\"" + json(request.getParameter("purpose")) + "\"}";
            HttpRequest apiRequest = HttpRequest.newBuilder(URI.create(environment("SMARTLAB_API_URL", "http://localhost:8080") + "/api/booking-requests"))
                    .header("Authorization", "Bearer " + request.getParameter("accessToken")).header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> apiResponse = HttpClient.newHttpClient().send(apiRequest, HttpResponse.BodyHandlers.ofString());
            if (apiResponse.statusCode() != 201) throw new IllegalStateException("API returned HTTP " + apiResponse.statusCode());
            response.sendRedirect("portal.jsp?message=Walk-in request submitted to the allocation queue");
        } catch (Exception exception) {
            request.setAttribute("error", "Booking was not created: " + exception.getMessage());
            request.getRequestDispatcher("/portal.jsp").forward(request, response);
        }
    }

    private String environment(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
    private String json(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }
}
