package controller;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Marks a todo as done or not done. */
@WebServlet("/TodoToggle")
public class TodoToggle extends TodoServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		int id = idOf(request);
		boolean completed = Boolean.parseBoolean(request.getParameter("completed"));

		try {
			if (todoLogic.setCompleted(id, completed)) {
				redirectToList(request, response, completed ? "Task done" : "Task reopened", id);
			} else {
				response.sendError(HttpServletResponse.SC_NOT_FOUND);
			}
		} catch (SQLException e) {
			throw new ServletException(e);
		}
	}
}
