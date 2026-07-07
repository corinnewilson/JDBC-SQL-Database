//import JDBC
import java.sql.*;

public class PA2 {

    public static void main(String[] args) {

    Connection conn = null; // Database connection.
    Statement stmt = null;
    ResultSet rset = null;

    try {
        // Load SQLite JDBC driver
        Class.forName("org.sqlite.JDBC");

        // Get the connection to the database.
        // - "jdbc" : JDBC connection name prefix.
        // - "sqlite" : The concrete database implementation
        // (e.g., sqlserver, postgresql).
        // - "pa2.db" : The name of the database. In this project,
        // we use a local database named "pa2.db". This can also
        // be a remote database name.
        conn = DriverManager.getConnection("jdbc:sqlite:pa2.db");
        System.out.println("Opened database successfully.");

        stmt = conn.createStatement();
        
        stmt.executeUpdate("DROP TABLE IF EXISTS Connected;");
        stmt.executeUpdate("DROP TABLE IF EXISTS Delta;");
        stmt.executeUpdate("DROP TABLE IF EXISTS OldConnected;");

        stmt.executeUpdate(
            "CREATE TABLE Connected (Airline char(32), Origin char(32), Destination char(32), MinDuration int);"
        );
        stmt.executeUpdate(
            "CREATE TABLE Delta (Airline char(32), Origin char(32), Destination char(32), MinDuration int);"
        );
        stmt.executeUpdate(
            "CREATE TABLE OldConnected (Airline char(32), Origin char(32), Destination char(32), MinDuration int);"
        );

        // Connected = Flight
        stmt.executeUpdate(
            "INSERT INTO Connected (Airline, Origin, Destination, MinDuration) SELECT Airline, Origin, Destination, Duration FROM Flight;"
        );

        // Delta = Flight
        stmt.executeUpdate(
            "INSERT INTO Delta (Airline, Origin, Destination, MinDuration) SELECT Airline, Origin, Destination, Duration FROM Flight;"
        );

        boolean change;

        // While Delta not empty do
        do {
            change = false;

            // OldConnected = Connected
            stmt.executeUpdate(
                "DELETE FROM OldConnected;" +
                "INSERT INTO OldConnected (Airline, Origin, Destination, MinDuration) SELECT Airline, Origin, Destination, MinDuration FROM Connected;"
            );


            // Connected = (select * from Connected) UNION 
            //             (select Airline,Origin,Destination,MinDuration from Flight, Delta where ...)

            stmt.executeUpdate(
                "INSERT INTO Connected (Airline, Origin, Destination, MinDuration) " +
                "SELECT f.Airline, f.Origin, d.Destination, f.Duration + d.MinDuration AS MinDuration FROM Flight f, Delta d " +
                "WHERE f.Destination = d.Origin AND f.Airline = d.Airline AND f.Origin <> d.Destination " +
                "AND NOT EXISTS (SELECT 1 FROM Connected c " +
                                "WHERE c.Airline = f.Airline AND c.Origin = f.Origin AND c.Destination = d.Destination " +
                                "AND c.MinDuration <= (f.Duration + d.MinDuration));"
            );

            stmt.executeUpdate(
                "DELETE FROM Connected " +
                "WHERE (Airline, Origin, Destination, MinDuration) NOT IN (SELECT Airline, Origin, Destination, MIN(MinDuration) FROM Connected " +
                "GROUP BY Airline, Origin, Destination);"
                
            );


            // Delta = Connected - OldConnected
            stmt.executeUpdate(
                "DELETE FROM Delta;" +
                "INSERT INTO Delta (Airline, Origin, Destination, MinDuration) " +
                "SELECT * FROM Connected EXCEPT SELECT * FROM OldConnected;" 
            );

            rset = stmt.executeQuery("SELECT COUNT(*) from Delta;");
            int new_tuples = 0;

            if (rset.next()) {
                new_tuples = rset.getInt(1); 
            }

            if (new_tuples != 0) {
                change = true;
            }

        } while (change);

        // Drop tables
        stmt.executeUpdate(
            "DROP TABLE OldConnected;" +
            "DROP TABLE Delta;"
        );

    } catch (Exception e) {
        throw new RuntimeException("There was a runtime problem!", e);
    } finally {
        try {
            if (conn != null) {
                conn.close();
            }
            if (rset != null) {
                rset.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Cannot close the connection, resultset, or statement!", e);
        }
    }
    }
}