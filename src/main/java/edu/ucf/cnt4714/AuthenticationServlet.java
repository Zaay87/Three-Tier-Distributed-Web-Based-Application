/*
Name: Zachary Ayres
Course: CNT 4714 - Fall 2026 - Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: Friday December 4, 2026
*/

package edu.ucf.cnt4714;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Authenticates users against the credentials database and
 * redirects authenticated users to their corresponding JSP pages.
 */
@WebServlet("/authenticate")
public class AuthenticationServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        request.setCharacterEncoding("UTF-8");

        // Retrieve the credentials submitted by the authentication form.
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // Invalidate any previous session before attempting authentication.
        HttpSession previousSession = request.getSession(false);

        if (previousSession != null) {
            previousSession.invalidate();
        }

        // Reject missing or empty credentials.
        if (username == null || password == null || username.isBlank() || password.isEmpty()) {

            response.sendRedirect(request.getContextPath() + "/errorpage.html");
            return;
        }

        // Determine the authorized landing page for the user.
        String destination = switch (username) {
            case "root" -> "/rootHome.jsp";
            case "client" -> "/clientHome.jsp";
            case "theaccountant" -> "/accountantHome.jsp";
            default -> null;
        };

        // Reject accounts that are not supported by the updated application.
        if (destination == null) {

            response.sendRedirect(request.getContextPath() + "/errorpage.html");
            return;
        }

        // Use a prepared statement to prevent SQL injection during authentication.
        String sql = "SELECT login_username, login_password FROM usercredentials WHERE login_username = ?";

        try (Connection connection = DatabaseConnection.getConnection(getServletContext(), "systemapp.properties");
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {

                // Compare credentials exactly, including case sensitivity.
                if (resultSet.next() && username.equals(resultSet.getString("login_username")) && password.equals(resultSet.getString("login_password"))) {

                    // Create a new session for the authenticated user.
                    HttpSession session = request.getSession(true);
                    session.setAttribute("username", username);

                    // Redirect the user to the appropriate JSP page.
                    response.sendRedirect(request.getContextPath() + destination);

                } else {

                    response.sendRedirect(request.getContextPath() + "/errorpage.html");
                }
            }

        } catch (SQLException exception) {

            // Record database errors without exposing credentials to the browser.
            getServletContext().log("Authentication database connection or query failed.", exception);

            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to connect to the authentication database.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        // Direct requests to the servlet return to the authentication page.
        response.sendRedirect(request.getContextPath() + "/authentication.html");
    }
}