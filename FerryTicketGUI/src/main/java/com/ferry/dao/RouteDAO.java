package com.ferry.dao;

import com.ferry.model.Port;
import com.ferry.model.Route;
import com.ferry.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class RouteDAO {
    public ArrayList<Route> getAllRoutes() throws Exception {
        ArrayList<Route> routes = new ArrayList<Route>();
        String sql = "SELECT r.id, p1.id AS origin_id, p1.name AS origin_name, p1.city AS origin_city, "
                + "p2.id AS destination_id, p2.name AS destination_name, p2.city AS destination_city "
                + "FROM route r JOIN port p1 ON p1.id = r.origin_port_id "
                + "JOIN port p2 ON p2.id = r.destination_port_id ORDER BY p1.name, p2.name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Port origin = new Port(rs.getInt("origin_id"), rs.getString("origin_name"), rs.getString("origin_city"));
                Port destination = new Port(rs.getInt("destination_id"), rs.getString("destination_name"), rs.getString("destination_city"));
                routes.add(new Route(rs.getInt("id"), origin, destination));
            }
        }
        return routes;
    }
}
