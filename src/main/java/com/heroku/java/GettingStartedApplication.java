package com.heroku.java;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Map;

@SpringBootApplication
@Controller
public class GettingStartedApplication {
    private final DataSource dataSource;

    @Autowired
    public GettingStartedApplication(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/database")
    String database(Map<String, Object> model) {
        try (Connection connection = dataSource.getConnection()) {
            final var statement = connection.createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS table_timestamp_and_random_string (tick timestamp, random_string varchar(50))");
            String random = getRandomString();
            statement.executeUpdate("INSERT INTO table_timestamp_and_random_string VALUES (now(), '" + random + "')");
    
            System.out.println("Inserted into DB: " + random);  // <-- This prints to Railway logs
    
            final var resultSet = statement.executeQuery("SELECT tick, random_string FROM table_timestamp_and_random_string");
            final var output = new ArrayList<>();
            while (resultSet.next()) {
                String tick = resultSet.getTimestamp("tick").toString();
                String randomString = resultSet.getString("random_string");
                output.add("Read from DB: " + tick + ", Random: " + randomString);
                System.out.println("Read from DB: " + tick + ", Random: " + randomString);  // <-- Logs to Railway
            }
    
            model.put("records", output);
            return "database";
    
        } catch (Throwable t) {
            model.put("message", t.getMessage());
            return "error";
        }
    }
    
    
    private String getRandomString() {
      int length = 10; // length of the random string
      String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
      StringBuilder sb = new StringBuilder();
      for (int i = 0; i < length; i++) {
          int index = (int) (Math.random() * characters.length());
          sb.append(characters.charAt(index));
      }
      return sb.toString();
  }
  
    public static void main(String[] args) {
        SpringApplication.run(GettingStartedApplication.class, args);
    }
}
