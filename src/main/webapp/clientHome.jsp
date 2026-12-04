<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">

    <title>CNT 4714 Project 4 Enterprise System - Client</title>

    <link rel="stylesheet" href="css/styles.css">

    <script src="js/scripts.js" defer></script>
</head>
<body>

    <header class="client-header">

        <h1>Welcome to the Fall 2026 Project 4 Enterprise System</h1>

        <h2>A Servlet/JSP-based Multi-tiered Enterprise Application Using A Tomcat Container</h2>

    </header>

    <hr>

    <main>

        <p class="connection-information">

            You are connected to the Project 4 Enterprise System database as a
            <span class="client-role">client-level</span> user.

            <br>

            Please enter any SQL query or update command in the box below.

        </p>

        <!-- SQL command submission form -->
        <form id="commandForm"
              class="command-form"
              action="${pageContext.request.contextPath}/client"
              method="post">

            <textarea id="sqlCommand"
                      name="sqlCommand"
                      class="sql-input"
                      aria-label="SQL command"
                      spellcheck="false"></textarea>

            <div class="command-buttons">

                <button type="submit"
                        id="executeButton"
                        class="execute-button">

                    Execute Command

                </button>

                <button type="button"
                        id="resetButton"
                        class="reset-button">

                    Reset Form

                </button>

                <button type="button"
                        id="clearButton"
                        class="clear-button">

                    Clear Results

                </button>

            </div>

        </form>

        <p class="results-information">

            All execution results will appear below this line.

        </p>

        <hr>

        <!-- Query results and database messages are displayed here. -->
        <section class="execution-results">

            <h4>Execution Results:</h4>

            <div id="executionResults" aria-live="polite"></div>

        </section>

    </main>

</body>
</html>