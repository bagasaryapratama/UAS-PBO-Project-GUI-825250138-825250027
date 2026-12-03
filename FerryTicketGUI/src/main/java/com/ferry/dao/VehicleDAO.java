package com.ferry.dao;

import com.ferry.model.Car;
import com.ferry.model.Motorcycle;
import com.ferry.model.Vehicle;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;

public class VehicleDAO {
    public int insert(Connection connection, Vehicle vehicle, int bookingId) throws Exception {
        String sql = "INSERT INTO booking_vehicle (booking_id, vehicle_type, police_number, category_code, "
                + "category_description, engine_cc, purpose, base_tariff) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, bookingId);
            statement.setString(2, vehicle.getVehicleType());
            statement.setString(3, vehicle.getPoliceNumber());
            statement.setString(4, vehicle.getCategoryCode());
            statement.setString(5, vehicle.getCategoryDescription());
            if (vehicle instanceof Motorcycle) statement.setInt(6, ((Motorcycle) vehicle).getEngineCc());
            else statement.setNull(6, java.sql.Types.INTEGER);
            if (vehicle instanceof Car) statement.setString(7, ((Car) vehicle).getPurpose());
            else statement.setNull(7, java.sql.Types.VARCHAR);
            statement.setLong(8, vehicle.getBaseTariff());
            statement.executeUpdate();
            try (java.sql.ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    vehicle.setId(keys.getInt(1));
                    return vehicle.getId();
                }
            }
        }
        throw new java.sql.SQLException("Data kendaraan gagal disimpan.");
    }
}
