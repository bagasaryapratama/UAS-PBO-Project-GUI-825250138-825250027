package com.ferry.dao;

import com.ferry.model.FerrySchedule;
import com.ferry.model.Port;
import com.ferry.model.Route;
import com.ferry.model.ServiceType;
import com.ferry.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;

public class ScheduleDAO {
    private final String selectSql = "SELECT s.id, s.ferry_name, s.service_type, s.departure_at, "
            + "s.check_in_at, s.duration_minutes, s.deck, s.active, r.id AS route_id, "
            + "p1.id AS origin_id, p1.name AS origin_name, p1.city AS origin_city, "
            + "p2.id AS destination_id, p2.name AS destination_name, p2.city AS destination_city "
            + "FROM ferry_schedule s JOIN route r ON r.id=s.route_id "
            + "JOIN port p1 ON p1.id=r.origin_port_id JOIN port p2 ON p2.id=r.destination_port_id ";

    public ArrayList<FerrySchedule> getAvailableSchedules() throws Exception {
        return getSchedules(selectSql + "WHERE s.active=TRUE AND s.departure_at > CURRENT_TIMESTAMP ORDER BY s.departure_at");
    }

    public ArrayList<FerrySchedule> getAllSchedules() throws Exception {
        return getSchedules(selectSql + "ORDER BY s.departure_at DESC");
    }

    private ArrayList<FerrySchedule> getSchedules(String sql) throws Exception {
        ArrayList<FerrySchedule> schedules = new ArrayList<FerrySchedule>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Port origin = new Port(rs.getInt("origin_id"), rs.getString("origin_name"), rs.getString("origin_city"));
                Port destination = new Port(rs.getInt("destination_id"), rs.getString("destination_name"), rs.getString("destination_city"));
                Route route = new Route(rs.getInt("route_id"), origin, destination);
                FerrySchedule schedule = new FerrySchedule(rs.getInt("id"), route,
                        rs.getString("ferry_name"), ServiceType.valueOf(rs.getString("service_type")),
                        rs.getTimestamp("departure_at").toLocalDateTime(),
                        rs.getTimestamp("check_in_at").toLocalDateTime(),
                        rs.getInt("duration_minutes"), rs.getInt("deck"), rs.getBoolean("active"));
                schedules.add(schedule);
            }
        }
        return schedules;
    }

    public void insert(FerrySchedule schedule) throws Exception {
        String sql = "INSERT INTO ferry_schedule (route_id, ferry_name, service_type, departure_at, check_in_at, duration_minutes, deck, active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setScheduleValues(statement, schedule);
            statement.executeUpdate();
        }
    }

    public void update(FerrySchedule schedule) throws Exception {
        String sql = "UPDATE ferry_schedule SET route_id=?, ferry_name=?, service_type=?, departure_at=?, check_in_at=?, duration_minutes=?, deck=?, active=? WHERE id=?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setScheduleValues(statement, schedule);
            statement.setInt(9, schedule.getId());
            statement.executeUpdate();
        }
    }

    private void setScheduleValues(PreparedStatement statement, FerrySchedule schedule) throws Exception {
        statement.setInt(1, schedule.getRoute().getId());
        statement.setString(2, schedule.getFerryName());
        statement.setString(3, schedule.getServiceType().name());
        statement.setTimestamp(4, Timestamp.valueOf(schedule.getDepartureAt()));
        statement.setTimestamp(5, Timestamp.valueOf(schedule.getCheckInAt()));
        statement.setInt(6, schedule.getDurationMinutes());
        statement.setInt(7, schedule.getDeck());
        statement.setBoolean(8, schedule.isActive());
    }

    public void delete(int scheduleId) throws Exception {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM ferry_schedule WHERE id=?")) {
            statement.setInt(1, scheduleId);
            statement.executeUpdate();
        }
    }
}
