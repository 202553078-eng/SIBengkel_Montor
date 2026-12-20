package com.sibengkel.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Koneksi {

    private static Properties muatKonfigurasi() {
        Properties config = new Properties();
        try (InputStream in = Koneksi.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException("File db.properties tidak ditemukan");
            }
            config.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca db.properties", e);
        }
        return config;
    }

    public static Connection getConnection() throws SQLException {
        Properties config = muatKonfigurasi();
        return DriverManager.getConnection(
                config.getProperty("db.url"),
                config.getProperty("db.user"),
                config.getProperty("db.password"));
    }
}