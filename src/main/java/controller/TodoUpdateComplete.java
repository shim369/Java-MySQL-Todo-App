package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import beans.TodoBean;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.TodoValidator;

/** Saves the changes to a todo. */
@WebServlet("/TodoUpdateComplete")
public class TodoUpdateComplete extends TodoServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		TodoBean form = formOf(request);
		Map<String, String> errors = TodoValidator.validate(form);

		if (!errors.isEmpty()) {
			response.setStatus(HttpServletResponse.SC_UNPROCESSABLE_CONTENT);
			showList(request, response, "edit", form, errors);
			return;
		}

		try {
			if (todoLogic.updateTodo(form)) {
				redirectToList(request, response, "Task updated", form.getId());
			} else {
				response.sendError(HttpServletResponse.SC_NOT_FOUND);
			}
		} catch (SQLException e) {
			throw new ServletException(e);
		}
	}
}
