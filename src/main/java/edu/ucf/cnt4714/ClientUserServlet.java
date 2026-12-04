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

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Processes SQL commands submitted by client-level users.
 * Database permissions restrict the client to SELECT operations.
 */
@WebServlet("/client")
public class ClientUserServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String sqlCommand = request.getParameter("sqlCommand");

        PrintWriter out = response.getWriter();

        // Reject empty SQL commands.
        if (sqlCommand == null || sqlCommand.isBlank()) {

            out.print(ResultSetFormatter.formatError("Please enter a SQL command."));
            return;
        }

        sqlCommand = sqlCommand.trim();

        // Restrict commands to those supported by the project.
        if (!sqlCommand.matches("(?is)^(SELECT|INSERT|UPDATE|REPLACE|DELETE)\\b.*")) {

            out.print(ResultSetFormatter.formatError("Unsupported SQL command."));
            return;
        }

        // Connect using the restricted client database account.
        try (Connection connection = DatabaseConnection.getConnection(getServletContext(), "client.properties");
             Statement statement = connection.createStatement()) {

            // Execute the command and determine whether it returned a ResultSet.
            boolean hasResultSet = statement.execute(sqlCommand);

            if (hasResultSet) {

                // Format query results as an HTML table.
                try (ResultSet resultSet = statement.getResultSet()) {

                    out.print(ResultSetFormatter.formatResultSet(resultSet));
                }

            } else {

                // Update commands are normally denied by MySQL for this user.
                int rowsAffected = statement.getUpdateCount();

                out.print(ResultSetFormatter.formatSuccess("The statement executed successfully.\n" + rowsAffected + " row(s) affected."));
            }

        } catch (SQLException exception) {

            // Display database errors, including permission violations.
            out.print(ResultSetFormatter.formatError("Error executing the SQL statement:\n" + exception.getMessage()));
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        // Direct browser requests return to the client interface.
        response.sendRedirect(request.getContextPath() + "/clientHome.jsp");
    }
}