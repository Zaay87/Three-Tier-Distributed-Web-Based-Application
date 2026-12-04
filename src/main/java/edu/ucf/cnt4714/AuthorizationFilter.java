/*
Name: Zachary Ayres
Course: CNT 4714 - Fall 2026 - Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: Friday December 4, 2026
*/

package edu.ucf.cnt4714;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Restricts access to protected JSP pages and servlet endpoints
 * based on the authenticated user's session.
 */
@WebFilter(urlPatterns = {
        "/rootHome.jsp",
        "/clientHome.jsp",
        "/accountantHome.jsp",
        "/root",
        "/client",
        "/accountant"
})
public class AuthorizationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        HttpSession session = request.getSession(false);

        // Redirect unauthenticated users to the login page.
        if (session == null || session.getAttribute("username") == null) {

            response.sendRedirect(request.getContextPath() + "/authentication.html");
            return;
        }

        String username = (String) session.getAttribute("username");

        // Determine which account is authorized for the requested resource.
        String requiredUsername = switch (request.getServletPath()) {

            case "/rootHome.jsp", "/root" -> "root";

            case "/clientHome.jsp", "/client" -> "client";

            case "/accountantHome.jsp", "/accountant" -> "theaccountant";

            default -> null;
        };

        // Prevent users from accessing another account's interface.
        if (!username.equals(requiredUsername)) {

            response.sendError(HttpServletResponse.SC_FORBIDDEN, "You are not authorized to access this resource.");
            return;
        }

        // Prevent authenticated pages from being stored in the browser cache.
        response.setHeader("Cache-Control", "no-store");

        // Allow authorized requests to continue.
        chain.doFilter(request, response);
    }
}