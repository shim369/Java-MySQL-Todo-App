package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import beans.TodoBean;
import filter.CsrfFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.TodoLogic;

/** What the todo servlets share: rendering the list, reading parameters and redirecting. */
abstract class TodoServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private static final String FLASH_MESSAGE = "flashMessage";
	private static final String FLASH_ID = "flashId";

	/** Stateless, so it can be shared between requests. */
	protected static final TodoLogic todoLogic = new TodoLogic();

	/** Shows the list, with the "add", "edit" or "delete" dialog open unless dialog is null. */
	protected static void showList(HttpServletRequest request, HttpServletResponse response, String dialog,
			TodoBean form, Map<String, String> errors) throws ServletException, IOException {

		List<TodoBean> todoList;
		try {
			todoList = todoLogic.getAllTodo();
		} catch (SQLException e) {
			throw new ServletException(e);
		}

		request.setAttribute("todoList", todoList);
		request.setAttribute("linkCount", todoList.stream().filter(t -> !t.getTaskurl().isEmpty()).count());
		request.setAttribute("dialog", dialog);
		request.setAttribute("form", form);
		request.setAttribute("errors", errors);
		request.setAttribute(CsrfFilter.TOKEN, CsrfFilter.tokenOf(request));
		moveFlashToRequest(request);

		response.setHeader("Cache-Control", "no-store");
		request.getRequestDispatcher("/WEB-INF/view/index.jsp").forward(request, response);
	}

	/** Shows the dialog for the todo in the id parameter, or 404 when there is none. */
	protected static void showDialogForId(HttpServletRequest request, HttpServletResponse response, String dialog)
			throws ServletException, IOException {

		TodoBean todoBean;
		try {
			todoBean = todoLogic.getTodoBean(idOf(request));
		} catch (SQLException e) {
			throw new ServletException(e);
		}

		if (todoBean == null) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
		} else {
			showList(request, response, dialog, todoBean, Map.of());
		}
	}

	/** Redirects to the list, which shows the message once and highlights the todo with the id. */
	protected static void redirectToList(HttpServletRequest request, HttpServletResponse response, String message,
			int id) throws IOException {
		HttpSession session = request.getSession();
		session.setAttribute(FLASH_MESSAGE, message);
		session.setAttribute(FLASH_ID, id);
		response.sendRedirect(request.getContextPath() + "/TodoIndex");
	}

	/** Returns 0, which no todo has, when the id is missing or not a number. */
	protected static int idOf(HttpServletRequest request) {
		try {
			return Integer.parseInt(request.getParameter("id"));
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	protected static TodoBean formOf(HttpServletRequest request) {
		return new TodoBean(idOf(request), stripped(request, "taskname"), stripped(request, "taskurl"));
	}

	private static String stripped(HttpServletRequest request, String name) {
		String value = request.getParameter(name);
		return value == null ? "" : value.strip();
	}

	private static void moveFlashToRequest(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null) {
			return;
		}
		for (String name : List.of(FLASH_MESSAGE, FLASH_ID)) {
			request.setAttribute(name, session.getAttribute(name));
			session.removeAttribute(name);
		}
	}
}
