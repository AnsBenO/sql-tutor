package com.ansbeno;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Connect {
      private Connect() {
      }
      public static Connection getServerConnection(String username, String password, String server)
                  throws SQLException {
            Connection connect = null;
            String uid = username;
            String psw = password;
            String driverPath = "org.postgresql.Driver";
            String db = "jdbc:postgresql://" + server + "/";

            try {
                  Class.forName(driverPath);
                  connect = DriverManager.getConnection(db, uid, psw);
                  System.out.println("Connection has been established with: " + db);

                  return connect;

            } catch (ClassNotFoundException e) {

                  e.printStackTrace();
                  return null;
            }
      }

      public static Connection getDbConnection(String username, String password, String server, String database)
                  throws SQLException {
            Connection connect = null;
            String uid = username;
            String psw = password;
            String driverPath = "org.postgresql.Driver";
            String db = "jdbc:postgresql://" + server + "/" + database;

            try {
                  Class.forName(driverPath);
                  connect = DriverManager.getConnection(db, uid, psw);
                  System.out.println("Connection has been established with: " + db);

                  return connect;

            } catch (ClassNotFoundException e) {

                  e.printStackTrace();
                  return null;
            }
      }

}
