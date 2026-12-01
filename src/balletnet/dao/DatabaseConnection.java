package balletnet.dao; // προσαρμόζεις το package σου

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    private String dbServer;
    private String dbServerPort;
    private String dbName;
    private String dbusername;
    private String dbpassword;

    private Connection con = null;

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