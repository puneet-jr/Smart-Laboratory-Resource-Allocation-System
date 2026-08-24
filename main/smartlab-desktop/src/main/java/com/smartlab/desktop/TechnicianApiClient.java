package com.smartlab.desktop;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Small dependency-free REST adapter; credentials are held only in the running desktop client. */
final class TechnicianApiClient {
    private static final Pattern FIELD = Pattern.compile("\\\"(resourceId|resourceName|resourceStatus|bookingStatus|nextBookingStart)\\\":(null|\\\"([^\\\"]*)\\\")");
    private final HttpClient client = HttpClient.newHttpClient();

    List<OccupancyRow> occupancy(String baseUrl, String token) throws Exception {
        HttpResponse<String> response = send(baseUrl, token, "/api/technician/occupancy");
        if (response.statusCode() != 200) throw new IllegalStateException("API returned HTTP " + response.statusCode());
        List<OccupancyRow> rows = new ArrayList<>();
        for (String object : response.body().replace("[{", "{").replace("}]", "}").split("\\},\\{")) {
            Matcher matcher = FIELD.matcher(object);
            String id = null, name = null, resourceStatus = null, bookingStatus = null, next = null;
            while (matcher.find()) {
                String value = matcher.group(2).equals("null") ? "" : matcher.group(3);
                switch (matcher.group(1)) {
                    case "resourceId" -> id = value;
                    case "resourceName" -> name = value;
                    case "resourceStatus" -> resourceStatus = value;
                    case "bookingStatus" -> bookingStatus = value;
                    case "nextBookingStart" -> next = value;
                    default -> { }
                }
            }
            if (id != null) rows.add(new OccupancyRow(id, name, resourceStatus, bookingStatus, next));
        }
        return rows;
    }

    void checkIn(String baseUrl, String token, String bookingId) throws Exception { mutate(baseUrl, token, "/api/technician/bookings/" + bookingId + "/check-in"); }
    void checkOut(String baseUrl, String token, String bookingId) throws Exception { mutate(baseUrl, token, "/api/technician/bookings/" + bookingId + "/check-out"); }
    void beginMaintenance(String baseUrl, String token, String resourceId, String description) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl.replaceAll("/$", "") + "/api/technician/resources/" + resourceId + "/maintenance"))
                .header("Authorization", "Bearer " + token).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"description\":\"" + description.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}")).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 300) throw new IllegalStateException("API returned HTTP " + response.statusCode());
    }
    void returnToService(String baseUrl, String token, String resourceId) throws Exception { mutate(baseUrl, token, "/api/technician/resources/" + resourceId + "/return-to-service"); }
    private void mutate(String baseUrl, String token, String path) throws Exception {
        HttpResponse<String> response = send(baseUrl, token, path);
        if (response.statusCode() >= 300) throw new IllegalStateException("API returned HTTP " + response.statusCode());
    }
    private HttpResponse<String> send(String baseUrl, String token, String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl.replaceAll("/$", "") + path))
                .header("Authorization", "Bearer " + token).POST(HttpRequest.BodyPublishers.noBody()).build();
        if (path.endsWith("occupancy")) request = HttpRequest.newBuilder(URI.create(baseUrl.replaceAll("/$", "") + path))
                .header("Authorization", "Bearer " + token).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    record OccupancyRow(String resourceId, String resourceName, String resourceStatus, String bookingStatus, String nextBookingStart) { }
}
