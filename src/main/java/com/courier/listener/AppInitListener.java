package com.courier.listener;

import com.courier.dao.UserDAO;
import com.courier.dao.UserDAOImpl;
import com.courier.model.User;
import com.courier.util.PasswordUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** Runs once when Tomcat starts the app: checks the database and creates the default admin. */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            UserDAO dao = new UserDAOImpl();
            if (!dao.existsAdmin()) {
                User admin = new User();
                admin.setFullName("System Administrator");
                admin.setEmail("admin@courier.local");
                admin.setUsername("admin");
                admin.setPhone("9000000000");
                admin.setRole("ADMIN");
                admin.setPasswordHash(PasswordUtil.hash("Admin@123"));
                dao.create(admin);
                sce.getServletContext().log("[CMS] Default admin created: admin / Admin@123 (change it!)");
            }
            sce.getServletContext().log("[CMS] Database connection OK");
        } catch (Throwable t) {
            sce.getServletContext().log("[CMS] DATABASE NOT READY - check db.properties and run database/schema.sql", t);
        }
    }
}
