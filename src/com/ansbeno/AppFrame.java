package com.ansbeno;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

public class AppFrame extends JFrame {

      transient Connection connection;

      // HEADER SECTION
      JPanel header;
      JLabel serverLabel;
      JTextField serverField;
      JTextField usernameField;
      JPasswordField passwordField;
      JButton connectServerBtn;
      JLabel emptyLabel;
      JLabel dbLabel;
      JLabel emptyLabel2;
      JComboBox<String> dbComboBox;
      JButton connectDbBtn;

      // MAIN SECTION
      JPanel main;
      // left section of main
      JPanel sidePanel;
      JLabel tableListLabel;
      JList<String> tableList;
      DefaultListModel<String> tableListModel = new DefaultListModel<>();

      // center section of main
      JPanel actionPanel;
      // statement panel
      JPanel stPanel;
      // result set panel
      JPanel rsPanel;
      // Components for statement panel
      JLabel statementLabel;
      JTextArea statementArea;
      JScrollPane statementScrollPane;
      // Button to execute the SQL statement
      JButton executeBtn;
      // Components for result set panel
      JLabel resultLabel;
      JTextArea resultArea;
      JScrollPane resultScrollPane;

      // Constructor to initialize the application frame
      AppFrame() {
            this.setTitle("SQL Tutor");
            this.addClosingEvent();
            this.setSize(600, 400);
            this.setLayout(new BorderLayout());
            this.header = new JPanel();
            this.serverLabel = new JLabel("Server");
            this.serverField = new JTextField("localhost:5432");
            this.usernameField = new JTextField("postgres");
            this.passwordField = new JPasswordField("123456");
            this.connectServerBtn = new JButton("Connect Server");
            this.emptyLabel = new JLabel("");
            this.dbLabel = new JLabel("Database");
            this.emptyLabel2 = new JLabel("");
            this.dbComboBox = new JComboBox<>();
            this.connectDbBtn = new JButton("Connect Database");
            this.header.setLayout(new GridLayout(5, 2));
            this.header.add(this.serverLabel);
            this.header.add(this.serverField);
            this.header.add(this.usernameField);
            this.header.add(this.passwordField);
            this.header.add(this.connectServerBtn);
            this.header.add(this.emptyLabel);
            this.header.add(this.dbLabel);
            this.header.add(this.emptyLabel2);
            this.header.add(this.dbComboBox);
            this.header.add(this.connectDbBtn);

            this.main = new JPanel(new BorderLayout());
            this.sidePanel = new JPanel(new BorderLayout());
            this.tableListLabel = new JLabel("Table List");
            this.tableList = new JList<>();
            this.sidePanel.add(this.tableListLabel, BorderLayout.NORTH);
            this.sidePanel.add(this.tableList, BorderLayout.CENTER);
            this.sidePanel.setPreferredSize(new Dimension(150, 0));

            this.actionPanel = new JPanel(new BorderLayout());

            this.stPanel = new JPanel(new BorderLayout());
            this.rsPanel = new JPanel(new BorderLayout());

            this.statementLabel = new JLabel("Statement");
            this.statementArea = new JTextArea("statement");
            this.statementArea.setRows(5);
            this.statementScrollPane = new JScrollPane(this.statementArea);
            this.executeBtn = new JButton("Execute");
            this.resultLabel = new JLabel("Result");
            this.resultArea = new JTextArea();
            this.resultScrollPane = new JScrollPane(this.resultArea);
            this.stPanel.add(this.statementLabel, BorderLayout.NORTH);
            this.stPanel.add(this.statementScrollPane, BorderLayout.CENTER);
            this.stPanel.add(this.executeBtn, BorderLayout.SOUTH);

            this.rsPanel.add(this.resultLabel, BorderLayout.NORTH);
            this.rsPanel.add(this.resultScrollPane, BorderLayout.CENTER);

            this.actionPanel.add(this.stPanel, BorderLayout.NORTH);
            this.actionPanel.add(this.rsPanel, BorderLayout.CENTER);

            this.main.add(this.sidePanel, BorderLayout.WEST);
            this.main.add(this.actionPanel, BorderLayout.CENTER);

            this.add(this.header, BorderLayout.NORTH);
            this.add(this.main, BorderLayout.CENTER);
            this.addFunctionality();
      }

      // Adds a window listener to handle the closing event of the application
      private void addClosingEvent() {
            this.addWindowListener(new WindowAdapter() {

                  @Override
                  public void windowClosing(WindowEvent e) {
                        System.out.println("Closing application...");
                        System.exit(0);
                  }

            });
      }

      // Connects to the server and retrieves the list of databases
      private void addServerConnection() {

            String server = this.serverField.getText();
            String username = this.usernameField.getText();
            String password = new String(this.passwordField.getPassword());

            try {
                  this.connection = Connect.getServerConnection(username, password, server);
                  try (Statement statement = this.connection.createStatement()) {
                        String query = "SELECT datname FROM pg_database;";

                        ResultSet resultSet = statement.executeQuery(query);

                        while (resultSet.next()) {
                              this.dbComboBox.addItem(resultSet.getString(1));
                        }
                  }

            } catch (SQLException e) {
                  JOptionPane.showMessageDialog(null, "Connection error: " + e.getMessage(), "Error",
                              JOptionPane.ERROR_MESSAGE);

                  System.out.println(e.getMessage());

            }

      }

      @SuppressWarnings("unused")
      private void addFunctionality() {
            this.connectServerBtn.addActionListener(e -> this.addServerConnection());
            this.connectDbBtn.addActionListener(e -> this.addDatabaseConnection());
            this.tableList.addListSelectionListener(e -> this.showTable());
            this.executeBtn.addActionListener(e -> this.executeStatement());
      }

      // Executes the SQL statement from the text area and displays the results in the
      // result area
      private void executeStatement() {
            try (Statement st = connection.createStatement()) {
                  String sql = this.statementArea.getText();
                  ResultSet results = st.executeQuery(sql);
                  StringBuilder resultBuilder = new StringBuilder();
                  ResultSetMetaData metaData = results.getMetaData();
                  int columnCount = metaData.getColumnCount();
                  for (int i = 1; i <= columnCount; i++) {
                        resultBuilder.append(metaData.getColumnName(i)).append(" | ");
                  }
                  resultBuilder.append("\n");
                  while (results.next()) {
                        for (int i = 1; i <= columnCount; i++) {
                              resultBuilder.append(results.getString(i)).append(" | ");
                        }
                        resultBuilder.append("\n");
                  }
                  this.resultArea.setText(resultBuilder.toString());

            } catch (SQLException ex) {
                  ex.printStackTrace();
            }
      }

      // Displays the schema of the selected table in the result area
      private void showTable() {
            try {
                  String tableName = this.tableList.getSelectedValue();
                  String sql = "SELECT * FROM " + tableName;
                  try (Statement st = connection.createStatement()) {

                        ResultSet rs = st.executeQuery(sql);
                        ResultSetMetaData metaData = rs.getMetaData();
                        StringBuilder schema = new StringBuilder("    Table: " + tableName + "\n");
                        for (int i = 1; i <= metaData.getColumnCount(); i++) {
                              String columnName = metaData.getColumnName(i);
                              String columnType = metaData.getColumnTypeName(i);
                              int precision = metaData.getPrecision(i);

                              schema.append(String.format("       |--> %s <%s> (%d)\n", columnName, columnType,
                                          precision));
                        }
                        this.resultArea.setText(schema.toString());
                  }

            } catch (SQLException e) {
                  e.printStackTrace();
            }
      }

      // Connects to the selected database and retrieves the list of tables
      private void addDatabaseConnection() {

            String server = this.serverField.getText();
            String username = this.usernameField.getText();
            String password = new String(this.passwordField.getPassword());
            String database = (String) this.dbComboBox.getSelectedItem();

            try {
                  this.connection.close();
                  this.connection = Connect.getDbConnection(username, password, server, database);

                  DatabaseMetaData dbMeta = this.connection.getMetaData();
                  String[] types = { "TABLE" };
                  ResultSet resultSet = dbMeta.getTables(database, null, "%", types);
                  this.tableListModel.clear();
                  while (resultSet.next()) {
                        this.tableListModel.addElement(resultSet.getString("table_name"));
                  }

                  this.tableList.setModel(tableListModel);

                  this.validate();

            } catch (SQLException e) {
                  JOptionPane.showMessageDialog(null, "Connection error: " + e.getMessage(), "Error",
                              JOptionPane.ERROR_MESSAGE);

            }

      }
}
