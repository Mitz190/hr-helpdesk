package com.hrhelpdesk.listener;

import com.hrhelpdesk.dao.LeaveDAO;
import com.hrhelpdesk.dao.UserDAO;
import com.hrhelpdesk.model.User;
import com.hrhelpdesk.util.MongoUtil;
import com.hrhelpdesk.util.PasswordUtil;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/** Creates indexes and seeds demo users on first startup. Remove the seeding for real deployments. */
@WebListener
public class AppStartupListener implements ServletContextListener {

    private static final String DEMO_PASSWORD = "Password@123";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            UserDAO dao = new UserDAO();
            dao.ensureIndexes();
            new LeaveDAO().ensureIndexes();

            if (dao.count() > 0) return;

            String manager = add(dao, "Rahul Mehta", "manager@company.com", "MANAGER", "Engineering", null);
            add(dao, "Priya Sharma", "hr@company.com", "HR", "Human Resources", null);
            add(dao, "Anita Desai", "anita@company.com", "EMPLOYEE", "Engineering", manager);
            add(dao, "Karan Patel", "karan@company.com", "EMPLOYEE", "Engineering", manager);

            sce.getServletContext().log("Seeded demo users.");
        } catch (Exception e) {
            sce.getServletContext().log("Could not reach MongoDB. Check the MONGODB_URI variable and Atlas Network Access.", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        MongoUtil.close();
    }

    private String add(UserDAO dao, String name, String email, String role, String dept, String managerId) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash(PasswordUtil.hash(DEMO_PASSWORD));
        u.setRole(role);
        u.setDepartment(dept);
        u.setManagerId(managerId);
        u.setLeaveBalance(20);
        return dao.create(u);
    }
}