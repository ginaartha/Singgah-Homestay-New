package models;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "singgah";
    private static final String URL = SERVER_URL + DB_NAME;
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static boolean initialized = false;

    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            initializeDatabaseIfNeeded();
            initialized = true;
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static void initializeDatabaseIfNeeded() {
        try (Connection serverConn = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement stmt = serverConn.createStatement()) {

            // Cek apakah database 'singgah' sudah ada di MySQL
            ResultSet rs = stmt.executeQuery("SHOW DATABASES LIKE '" + DB_NAME + "'");
            if (rs.next()) {
                return; // Database sudah ada, tidak perlu import ulang
            }

            // Jika belum ada, buat database dan jalankan file singgah.sql otomatis
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + DB_NAME + "`");
            stmt.executeUpdate("USE `" + DB_NAME + "`");

            File sqlFile = new File("singgah.sql");
            if (!sqlFile.exists()) {
                sqlFile = new File("src/singgah.sql");
            }

            if (sqlFile.exists()) {
                runSqlScript(stmt, sqlFile);
                System.out.println("Database 'singgah' berhasil dibuat otomatis dari " + sqlFile.getPath());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void runSqlScript(Statement stmt, File sqlFile) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(sqlFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();
                // Abaikan komentar SQL (-- atau /* */) dan baris kosong
                if (trimmed.isEmpty() || trimmed.startsWith("--") || trimmed.startsWith("/*") || trimmed.startsWith("*")) {
                    continue;
                }
                sb.append(line).append(" ");
                if (trimmed.endsWith(";")) {
                    String query = sb.toString().trim();
                    stmt.execute(query);
                    sb.setLength(0);
                }
            }
        }
    }
}