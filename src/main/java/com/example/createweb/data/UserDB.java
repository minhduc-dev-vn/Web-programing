package com.example.createweb.data;

import com.example.createweb.business.User;
import com.example.createweb.servlet.ConnectionPool;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDB {

    public static boolean emailExists(String email) throws SQLException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        if (connection == null) {
            throw new SQLException("Unable to obtain database connection.");
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        String query = "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?)";

        try {
            ps = connection.prepareStatement(query);
            ps.setString(1, email);
            rs = ps.executeQuery();
            return rs.next();
        } finally {
            DBUtil.closeResultSet(rs);
            DBUtil.closeStatement(ps);
            pool.freeConnection(connection);
        }
    }

    public static int insert(User user) throws SQLException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        if (connection == null) {
            throw new SQLException("Unable to obtain database connection.");
        }

        PreparedStatement ps = null;
        String query = "INSERT INTO users (email, first_name, last_name, date_of_birth) "
                     + "VALUES (?, ?, ?, ?)";

        try {
            ps = connection.prepareStatement(query);
            ps.setString(1, user.getEmail());
            ps.setString(2, user.getFirstName());
            ps.setString(3, user.getLastName());
            ps.setDate(4, user.getDateOfBirth() != null
                    ? Date.valueOf(user.getDateOfBirth())
                    : null);
            return ps.executeUpdate();
        } finally {
            DBUtil.closeStatement(ps);
            pool.freeConnection(connection);
        }
    }
}