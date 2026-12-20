package beans;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TodoBeanTest {

	@ParameterizedTest
	@ValueSource(strings = { "https://example.com", "HTTP://localhost:8080/a?b=c|d#e", "https://ja.wikipedia.org/wiki/猫" })
	void acceptsWebUrls(String url) {
		assertTrue(TodoBean.isWebUrl(url));
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "example.com", "https://", "https:///path", "https://a b", "javascript:alert(1)",
			"data:text/html,x", "javascript:alert(1)//https://example.com", "x\nhttps://example.com" })
	void rejectsEverythingElse(String url) {
		assertFalse(TodoBean.isWebUrl(url));
	}

	@Test
	void labelDropsSchemeQueryAndTrailingSlash() {
		assertEquals("example.com/docs", new TodoBean(1, "a", "https://example.com/docs/?q=1#top").getUrlLabel());
		assertEquals("example.com", new TodoBean(1, "a", "https://example.com/").getUrlLabel());
	}

	@Test
	void nullsFromOldRowsBecomeEmpty() {
		assertEquals("", new TodoBean(1, null, null).getTaskurl());
	}
}
