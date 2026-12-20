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

/** Saves a new todo. */
@WebServlet("/TodoInsertComplete")
public class TodoInsertComplete extends TodoServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		TodoBean form = formOf(request);
		Map<String, String> errors = TodoValidator.validate(form);

		if (!errors.isEmpty()) {
			response.setStatus(HttpServletResponse.SC_UNPROCESSABLE_CONTENT);
			showList(request, response, "add", form, errors);
			return;
		}

		try {
			int id = todoLogic.insertTodo(form);
			redirectToList(request, response, "Task added", id);
		} catch (SQLException e) {
			throw new ServletException(e);
		}
	}
}
