package balletnet.dao;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utility class responsible for managing JDBC connections to the MySQL database
 * using credentials and server configuration loaded from {@code db.properties}.
 */
public class DatabaseConnection {

    private String dbServer;
    private String dbServerPort;
    private String dbName;
    private String dbusername;
    private String dbpassword;

    private Connection con = null;

    /**
     * Initializes the database connection parameters by loading {@code db.properties}
     * from the application classpath.
     *
     * @throws Exception if {@code db.properties} cannot be found or read
     */
    public DatabaseConnection() throws Exception {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new Exception("Configuration file 'db.properties' not found in classpath.");
            }
            props.load(input);
            this.dbServer = props.getProperty("db.server");
            this.dbServerPort = props.getProperty("db.port");
            this.dbName = props.getProperty("db.name");
            this.dbusername = props.getProperty("db.username");
            this.dbpassword = props.getProperty("db.password");
        }
    }

    /**
     * Loads the MySQL JDBC driver and opens a UTF-8 connection to the configured database.
     *
     * @return an active {@link Connection} instance
     * @throws Exception if the JDBC driver fails to load or the database connection cannot be established
     */
    public Connection getConnection() throws Exception {
        try {
            Class.forName("com.mysql.jdbc.Driver").newInstance();
        } catch (Exception e) {
            throw new Exception("MySQL Driver error: " + e.getMessage());
        }

        try {
            String url = "jdbc:mysql://" + dbServer + ":" + dbServerPort + "/" + dbName
                       + "?useUnicode=true&characterEncoding=UTF-8";
            con = DriverManager.getConnection(url, dbusername, dbpassword);
            return con;
        } catch (Exception e) {
            throw new Exception("Could not establish connection with the Database Server: " + e.getMessage());
        }
    }

    /**
     * Closes the active database connection if it is open.
     *
     * @throws SQLException if an error occurs while closing the connection
     */
    public void close() throws SQLException {
        try {
            if (con != null) {
                con.close();
            }
        } catch (SQLException e) {
            throw new SQLException("Could not close connection with the Database Server: " + e.getMessage());
        }
    }
}
