package com.smartlab.legacy;

import jakarta.ejb.Local;

@Local
public interface LegacyBookingFacade {
    long activeBookingCount();
}
