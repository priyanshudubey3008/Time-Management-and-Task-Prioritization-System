package com.timemanager.web;

import com.timemanager.DatabaseInitializer;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Creates the database, tables and default accounts when the web app starts on Tomcat.
 */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            DatabaseInitializer.initialize();
        } catch (Exception e) {
            event.getServletContext().log("Database setup failed: " + e.getMessage());
        }
    }
}

