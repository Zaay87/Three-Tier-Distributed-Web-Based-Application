/*
Name: Zachary Ayres
Course: CNT 4714 - Fall 2026 - Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: Friday December 4, 2026
*/

package edu.ucf.cnt4714;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

/**
 * Converts JDBC query results into HTML tables and formats
 * success and error messages for the web application.
 */
public class ResultSetFormatter {

    // Prevents instances of this utility class from being created.
    private ResultSetFormatter() {
    }

    /**
     * Generates an HTML table using the columns and rows
     * returned by a SQL query.
     */
    public static String formatResultSet(ResultSet resultSet) throws SQLException {

        StringBuilder html = new StringBuilder();

        ResultSetMetaData metadata = resultSet.getMetaData();
        int columnCount = metadata.getColumnCount();
        int rowCount = 0;

        html.append("<table class=\"results-table\">");

        // Generate the table headers dynamically.
        html.append("<thead><tr>");

        for (int column = 1; column <= columnCount; column++) {

            html.append("<th>");
            html.append(escapeHtml(metadata.getColumnLabel(column)));
            html.append("</th>");
        }

        html.append("</tr></thead>");
        html.append("<tbody>");

        // Generate a table row for every record returned.
        while (resultSet.next()) {

            html.append("<tr>");

            for (int column = 1; column <= columnCount; column++) {

                String value = resultSet.getString(column);

                html.append("<td>");
                html.append(escapeHtml(value));
                html.append("</td>");
            }

            html.append("</tr>");

            rowCount++;
        }

        // Display a message when the query returns no records.
        if (rowCount == 0) {

            html.append("<tr>");
            html.append("<td colspan=\"").append(columnCount).append("\">");
            html.append("No records found.");
            html.append("</td></tr>");
        }

        html.append("</tbody></table>");

        return html.toString();
    }

    /**
     * Formats successful database execution messages.
     */
    public static String formatSuccess(String message) {

        return "<div class=\"success-message\">" + escapeHtml(message) + "</div>";
    }

    /**
     * Formats SQL exceptions and other execution errors.
     */
    public static String formatError(String message) {

        return "<div class=\"error-message\">" + escapeHtml(message) + "</div>";
    }

    /**
     * Escapes special HTML characters to prevent database values
     * and error messages from being interpreted as HTML code.
     */
    public static String escapeHtml(String value) {

        if (value == null) {
            return "NULL";
        }

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}