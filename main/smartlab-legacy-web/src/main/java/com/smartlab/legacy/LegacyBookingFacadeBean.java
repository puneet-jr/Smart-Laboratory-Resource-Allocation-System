package com.smartlab.legacy;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/** Deploy this WAR to WildFly with a SmartLab datasource to run the EJB demonstration. */
@Stateless
public class LegacyBookingFacadeBean implements LegacyBookingFacade {
    @Resource(lookup = "java:jboss/datasources/SmartLabDS")
    private DataSource dataSource;

    @Override
    public long activeBookingCount() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "select count(*) from booking_requests where status in ('CONFIRMED', 'CHECKED_IN')");
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getLong(1);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not read active bookings", exception);
        }
    }
}
