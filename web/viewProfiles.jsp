<%-- 
    Document   : viewProfiles
    Created on : Dec 25, 2026, 10:57:28 PM
    Author     : Student
--%>

<%@ page import="java.util.List, Profile.ProfileBean" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    List<ProfileBean> list = (List<ProfileBean>) request.getAttribute("profileList");
    String keyword = (String) request.getAttribute("keyword");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>All Student Profiles</title>
    <style>
        body { font-family: 'Trebuchet MS', sans-serif; background-color: #b2ac88; padding: 20px; }
        table { width: 100%; border-collapse: collapse; background: #fff; margin-top: 15px; }
        th, td { border: 1px solid #999; padding: 8px; text-align: left; }
        th { background: #eee; }
    </style>
</head>
<body>
    <h2>All Student Profiles</h2>
    <form action="AddUserInformation" method="get">
        <input type="text" name="keyword" placeholder="Search Name or Student ID..." value="<%= keyword != null ? keyword : "" %>">
        <button type="submit">Search</button>
        <a href="AddUserInformation">Reset</a> |
        <a href="index.html">Add New Profile</a>
    </form>

    <table>
        <tr>
            <th>Student ID</th>
            <th>Name</th>
            <th>Program</th>
            <th>Email</th>
            <th>Hobbies</th>
            <th>Self Introduction</th>
            <th>Action</th>
        </tr>
        <% if (list != null && !list.isEmpty()) {
            for (ProfileBean p : list) { %>
        <tr>
            <td><%= p.getStudentID() %></td>
            <td><%= p.getName() %></td>
            <td><%= p.getProgram() %></td>
            <td><%= p.getEmail() %></td>
            <td><%= p.getHobbies() %></td>
            <td><%= p.getSelfIntroduction() %></td>
            <td>
                <a href="AddUserInformation?action=delete&id=<%= p.getId() %>"
                   onclick="return confirm('Delete this profile?');">Delete</a>
            </td>
        </tr>
        <%  }
           } else { %>
        <tr><td colspan="7" style="text-align:center;">No profiles found.</td></tr>
        <% } %>
    </table>
</body>
</html>
