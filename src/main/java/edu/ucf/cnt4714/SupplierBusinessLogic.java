/*
Name: Zachary Ayres
Course: CNT 4714 - Fall 2026 - Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: Friday December 4, 2026
*/

package edu.ucf.cnt4714;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.regex.Pattern;

/**
 * Implements the server-side business logic for updating
 * supplier statuses following changes to the shipments table.
 */
public class SupplierBusinessLogic {

    private static final Pattern SHIPMENT_COMMAND = Pattern.compile(
            "(?is)^\\s*(?:INSERT\\s+(?:INTO\\s+)?|UPDATE\\s+)"
                    + "(?:(?:`project4`|project4)\\s*\\.\\s*)?"
                    + "(?:`shipments`|shipments)(?=\\s|\\(|$)"
    );

    // Prevents instances of this utility class from being created.
    private SupplierBusinessLogic() {
    }

    /**
     * Determines whether the submitted SQL command is an
     * insertion or update involving the shipments table.
     */
    public static boolean shouldApply(String sqlCommand) {

        if (sqlCommand == null || sqlCommand.isBlank()) {
            return false;
        }

        return SHIPMENT_COMMAND.matcher(sqlCommand).find();
    }

    /**
     * Increases the status of every supplier with at least
     * one shipment quantity greater than or equal to 100.
     *
     * Returns the number of supplier records updated.
     */
    public static int apply(Connection connection) throws SQLException {

        String sql = """
                UPDATE project4.suppliers
                SET status = status + 5
                WHERE snum IN (
                    SELECT snum
                    FROM project4.shipments
                    WHERE quantity >= 100
                )
                """;

        // Execute the business logic using the existing root connection.
        try (Statement statement = connection.createStatement()) {

            return statement.executeUpdate(sql);
        }
    }
}