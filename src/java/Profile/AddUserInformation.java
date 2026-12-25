package Profile;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

import Profile.DBConnection;
import Profile.ProfileBean;
import java.io.*;
import java.sql.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/**
 *
 * @author Student
 */
@WebServlet(urlPatterns = {"/AddUserInformation"})
public class AddUserInformation extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String studentID = request.getParameter("studentID");
        String program = request.getParameter("program");
        String email = request.getParameter("email");
        String hobbies = request.getParameter("hobbies");
        String selfIntroduction = request.getParameter("selfIntroduction");

        // Create ProfileBean object using the input data
        ProfileBean profile = new ProfileBean();
        profile.setName(name);
        profile.setStudentID(studentID);
        profile.setProgram(program);
        profile.setEmail(email);
        profile.setHobbies(hobbies);
        profile.setSelfIntroduction(selfIntroduction);

        // Insert into Java DB using JDBC
        String sql = "INSERT INTO profiles (student_id, name, program, email, hobbies, self_introduction) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, profile.getStudentID());
            ps.setString(2, profile.getName());
            ps.setString(3, profile.getProgram());
            ps.setString(4, profile.getEmail());
            ps.setString(5, profile.getHobbies());
            ps.setString(6, profile.getSelfIntroduction());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }

        // Send bean AND keep your original attributes so Profile.jsp won't break
        request.setAttribute("profile", profile);
        request.setAttribute("name", name);
        request.setAttribute("studentID", studentID);
        request.setAttribute("program", program);
        request.setAttribute("email", email);
        request.setAttribute("hobbies", hobbies);
        request.setAttribute("selfIntroduction", selfIntroduction);

        RequestDispatcher rd = request.getRequestDispatcher("Profile.jsp");
        rd.forward(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        String keyword = request.getParameter("keyword");

        // Unique Feature: Delete profile
        if ("delete".equals(action)) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM profiles WHERE id = ?")) {
                ps.setInt(1, Integer.parseInt(request.getParameter("id")));
                ps.executeUpdate();
            } catch (Exception e) {
                e.printStackTrace();
            }
            response.sendRedirect("AddUserInformation");
            return;
        }

        // List all profiles (or Search by name / studentID)
        List<ProfileBean> profileList = new ArrayList<>();
        String sql = "SELECT * FROM profiles";
        boolean hasSearch = (keyword != null && !keyword.trim().isEmpty());

        if (hasSearch) {
            sql += " WHERE UPPER(name) LIKE ? OR UPPER(student_id) LIKE ?";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasSearch) {
                String pattern = "%" + keyword.trim().toUpperCase() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProfileBean p = new ProfileBean();
                    p.setId(rs.getInt("id"));
                    p.setStudentID(rs.getString("student_id"));
                    p.setName(rs.getString("name"));
                    p.setProgram(rs.getString("program"));
                    p.setEmail(rs.getString("email"));
                    p.setHobbies(rs.getString("hobbies"));
                    p.setSelfIntroduction(rs.getString("self_introduction"));
                    profileList.add(p);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        request.setAttribute("profileList", profileList);
        request.setAttribute("keyword", keyword);
        RequestDispatcher rd = request.getRequestDispatcher("viewProfiles.jsp");
        rd.forward(request, response);
    }
} 
