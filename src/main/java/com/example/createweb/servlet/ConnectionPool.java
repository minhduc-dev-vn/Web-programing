package com.example.createweb.servlet;

import org.postgresql.ds.PGSimpleDataSource;

import java.sql.Connection;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class ConnectionPool {

    private static ConnectionPool pool = null;
    private static DataSource dataSource = null;

    private ConnectionPool() {
        String dbUrl = System.getenv("DB_URL");
        if (dbUrl != null && !dbUrl.isBlank()) {
            PGSimpleDataSource ds = new PGSimpleDataSource();
            ds.setUrl(dbUrl);
            ds.setUser(System.getenv("DB_USER"));
            ds.setPassword(System.getenv("DB_PASSWORD"));
            dataSource = ds;
            return;
        }

        try {
            InitialContext ic = new InitialContext();
            dataSource = (DataSource) ic.lookup("java:/comp/env/jdbc/murach");
        } catch (NamingException e) {
            System.out.println("JNDI lookup failed, falling back to PGSimpleDataSource: " + e.getMessage());
            dataSource = createFallbackDataSource();
        }
    }

    private DataSource createFallbackDataSource() {
        PGSimpleDataSource ds = new PGSimpleDataSource();
        ds.setUrl("jdbc:postgresql://localhost:5432/murach");
        ds.setUser("postgres");
        ds.setPassword("1");
        return ds;
    }

    public static synchronized ConnectionPool getInstance() {
        if (pool == null) {
            pool = new ConnectionPool();
        }
        return pool;
    }

    public Connection getConnection() {
        try {
            if (dataSource == null) {
                dataSource = createFallbackDataSource();
            }
            return dataSource.getConnection();
        } catch (SQLException e) {
            if (!(dataSource instanceof PGSimpleDataSource)) {
                System.out.println("JNDI DataSource connection failed (" + e.getMessage()
                        + "), falling back to PGSimpleDataSource.");
                dataSource = createFallbackDataSource();
                try {
                    return dataSource.getConnection();
                } catch (SQLException fallbackEx) {
                    System.out.println(fallbackEx);
                    return null;
                }
            }
            System.out.println(e);
            return null;
        }
    }

    public void freeConnection(Connection c) {
        if (c == null) {
            return;
        }
        try {
            c.close();
        } catch (SQLException e) {
            System.out.println(e);
        }
    }
}