package vn.skillbridge.controller;

import java.sql.*;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import vn.skillbridge.util.DBUtil;
import vn.skillbridge.util.PasswordUtil;

/** Thay password_hash = 'SEED' (du lieu mau) bang BCrypt cua "Test@1234" khi Tomcat khoi dong. */
@WebListener
public class SeedListener implements ServletContextListener {
    @Override public void contextInitialized(ServletContextEvent e) {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE ACCOUNT SET password_hash=? WHERE password_hash='SEED'")) {
            ps.setString(1, PasswordUtil.hash("Test@1234"));
            int n = ps.executeUpdate();
            if (n > 0) System.out.println("[SkillBridge] Da khoi tao mat khau mau cho " + n + " tai khoan.");
        } catch (Exception ex) {
            System.err.println("[SkillBridge] Khong ket noi duoc CSDL luc khoi dong: " + ex.getMessage());
        }
    }
}
