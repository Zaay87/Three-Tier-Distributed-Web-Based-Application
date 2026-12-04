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
 * Processes SQL commands submitted by root-level users
 * and applies the required supplier status business logic.
 */
@WebServlet("/root")
public class RootUserServlet extends HttpServlet {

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

        // Connect using the root-level database account.
        try (Connection connection = DatabaseConnection.getConnection(getServletContext(), "root.properties")) {

            // Keep the user command and business logic in one transaction.
            connection.setAutoCommit(false);

            try (Statement statement = connection.createStatement()) {

                String result;

                boolean hasResultSet = statement.execute(sqlCommand);

                if (hasResultSet) {

                    // Format query results without executing business logic.
                    try (ResultSet resultSet = statement.getResultSet()) {

                        result = ResultSetFormatter.formatResultSet(resultSet);
                    }

                } else {

                    int rowsAffected = statement.getUpdateCount();

                    StringBuilder message = new StringBuilder();

                    message.append("The statement executed successfully.\n");
                    message.append(rowsAffected).append(" row(s) affected.\n\n");

                    // Apply business logic only after a successful
                    // insertion or update to the shipments table.
                    if (SupplierBusinessLogic.shouldApply(sqlCommand)) {

                        int suppliersUpdated = SupplierBusinessLogic.apply(connection);

                        message.append("Business Logic Detected! - Updating Supplier Status\n");
                        message.append("Business Logic updated ").append(suppliersUpdated).append(" supplier status marks.");

                    } else {

                        message.append("Business Logic Not Triggered!");
                    }

                    result = ResultSetFormatter.formatSuccess(message.toString());
                }

                // Commit both the original command and any business logic.
                connection.commit();

                // Display success only after the transaction is committed.
                out.print(result);

            } catch (SQLException exception) {

                // Undo the transaction if either operation fails.
                try {

                    connection.rollback();

                } catch (SQLException rollbackException) {

                    exception.addSuppressed(rollbackException);
                }

                throw exception;
            }

        } catch (SQLException exception) {

            // Display SQL errors and referential integrity violations.
            out.print(ResultSetFormatter.formatError("Error executing the SQL statement:\n" + exception.getMessage()));
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        // Direct browser requests return to the root interface.
        response.sendRedirect(request.getContextPath() + "/rootHome.jsp");
    }
}