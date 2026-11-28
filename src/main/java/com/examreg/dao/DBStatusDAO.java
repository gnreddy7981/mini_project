package com.examreg.dao;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Row counts and connectivity info for the admin DB check page. */
public class DBStatusDAO {

    private static final String[] TABLES = {"examreg"};

    public static class Status {
        public boolean connected;
        public String error;
        public String databaseName;
        public String serverVersion;
        public long responseMillis;
        public final Map<String, Long> counts = new LinkedHashMap<>();
    }

    public Status check() {
        Status st = new Status();
        long start = System.nanoTime();
        try (Connection c = DBConnection.getConnection()) {
            st.connected = c.isValid(3);
            st.databaseName = c.getCatalog();
            st.serverVersion = c.getMetaData().getDatabaseProductVersion();
            for (String t : TABLES) {              // table names are constants, not user input
                try (Statement s = c.createStatement();
                     ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + t)) {
                    rs.next();
                    st.counts.put(t, rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            st.connected = false;
            st.error = e.getMessage();
        }
        st.responseMillis = (System.nanoTime() - start) / 1_000_000;
        return st;
    }

    public long count(String table) throws SQLException {
        for (String t : TABLES) {
            if (t.equals(table)) {
                try (Connection c = DBConnection.getConnection();
                     Statement s = c.createStatement();
                     ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + t)) {
                    rs.next();
                    return rs.getLong(1);
                }
            }
        }
        throw new IllegalArgumentException("Unknown table");
    }
}
