package model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;

import org.junit.jupiter.api.Test;

import beans.TodoBean;

class TodoValidatorTest {

	private static Set<String> invalidFields(String name, String url) {
		return TodoValidator.validate(new TodoBean(0, name, url)).keySet();
	}

	@Test
	void urlIsOptional() {
		assertEquals(Set.of(), invalidFields("Buy beans", ""));
		assertEquals(Set.of(), invalidFields("Buy beans", "https://example.com"));
	}

	@Test
	void nameIsRequired() {
		assertEquals(Set.of("taskname"), invalidFields(null, null));
		assertEquals(Set.of("taskname"), invalidFields("  ", ""));
	}

	@Test
	void lengthsMatchTheColumns() {
		String url = "https://example.com/";
		assertEquals(Set.of(), invalidFields("a".repeat(255), url + "a".repeat(255 - url.length())));
		assertEquals(Set.of("taskname", "taskurl"),
				invalidFields("a".repeat(256), url + "a".repeat(256 - url.length())));
	}

	@Test
	void scriptUrlsAreRejected() {
		assertEquals(Set.of("taskurl"), invalidFields("x", "javascript:alert(1)"));
	}
}
