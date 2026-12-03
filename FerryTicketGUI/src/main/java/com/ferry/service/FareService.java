package com.ferry.service;

import com.ferry.model.FerrySchedule;
import com.ferry.model.Vehicle;

public class FareService {
    private static final long NON_VEHICLE_BASE_TARIFF = 25000L;
    private static final long ROUNDING_UNIT = 1000L;

    public static long calculateFare(FerrySchedule schedule, Vehicle vehicle) {
        long base = vehicle == null ? NON_VEHICLE_BASE_TARIFF : vehicle.getBaseTariff();
        double multiplier = schedule.getServiceType().getTariffMultiplier();
        long calculated = Math.round((base * multiplier) / ROUNDING_UNIT) * ROUNDING_UNIT;
        return calculated;
    }
}
