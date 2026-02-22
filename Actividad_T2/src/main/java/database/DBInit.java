package database;

import java.sql.Connection;

public class DBInit {
    public static void init() {
        try (Connection con = DB.getConnection()) {
            System.out.println("Conexión OK a MySQL");
        } catch (Exception e) {
            System.out.println(" Error de conexión MySQL: " + e.getMessage());
        }
    }
}
