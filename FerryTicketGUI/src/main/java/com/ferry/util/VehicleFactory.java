package com.ferry.util;

import com.ferry.model.Bus;
import com.ferry.model.Car;
import com.ferry.model.Motorcycle;
import com.ferry.model.NonMotorVehicle;
import com.ferry.model.Vehicle;

public class VehicleFactory {
    public static Vehicle create(String categoryCode, String policeNumber, String engineText) {
        if (categoryCode == null) return null;
        switch (categoryCode) {
            case "1":
                return new NonMotorVehicle(0, policeNumber);
            case "2":
                return new Motorcycle(0, policeNumber, 500);
            case "3":
                return new Motorcycle(0, policeNumber, parseEngine(engineText, 501));
            case "4A":
            case "5A":
            case "5B":
                return new Car(0, policeNumber, categoryCode);
            case "6A":
                return new Bus(0, policeNumber);
            default:
                throw new IllegalArgumentException("Golongan kendaraan tidak dikenali.");
        }
    }

    private static int parseEngine(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
