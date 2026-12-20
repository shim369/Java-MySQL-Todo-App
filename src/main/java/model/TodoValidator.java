package model;

import java.util.LinkedHashMap;
import java.util.Map;

import beans.TodoBean;

public final class TodoValidator {

	/** Length of the VARCHAR columns. */
	private static final int MAX_LENGTH = 255;

	private TodoValidator() {
	}

	/** Returns error messages by field name. Empty when the todo can be saved. */
	public static Map<String, String> validate(TodoBean todoBean) {
		Map<String, String> errors = new LinkedHashMap<>();
		String name = todoBean.getTaskname();
		String url = todoBean.getTaskurl();

		if (name.isBlank()) {
			errors.put("taskname", "Enter a task name.");
		} else if (name.length() > MAX_LENGTH) {
			errors.put("taskname", "Use 255 characters or fewer.");
		}

		if (url.length() > MAX_LENGTH) {
			errors.put("taskurl", "Use 255 characters or fewer.");
		} else if (!url.isEmpty() && !TodoBean.isWebUrl(url)) {
			errors.put("taskurl", "Enter a URL that starts with http:// or https://.");
		}
		return errors;
	}
}
