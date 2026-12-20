package filter;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

class CsrfFilterTest {

	private final HttpServletRequest request = mock();
	private final HttpServletResponse response = mock();
	private final HttpSession session = mock();
	private final FilterChain chain = mock();

	private void send(String method, String sessionToken, String sentToken) throws Exception {
		when(request.getMethod()).thenReturn(method);
		when(request.getSession(false)).thenReturn(session);
		when(session.getAttribute(CsrfFilter.TOKEN)).thenReturn(sessionToken);
		when(request.getParameter(CsrfFilter.TOKEN)).thenReturn(sentToken);
		new CsrfFilter().doFilter(request, response, chain);
	}

	private void assertPassed() throws Exception {
		verify(chain).doFilter(request, response);
		verify(response, never()).sendError(anyInt());
	}

	private void assertRejected() throws Exception {
		verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
		verify(chain, never()).doFilter(any(), any());
	}

	@Test
	void getNeedsNoToken() throws Exception {
		send("GET", null, null);
		assertPassed();
	}

	@Test
	void postWithTheSessionTokenPasses() throws Exception {
		send("POST", "abc", "abc");
		assertPassed();
	}

	@Test
	void postWithoutTokenIsRejected() throws Exception {
		send("POST", "abc", null);
		assertRejected();
	}

	@Test
	void postWithWrongTokenIsRejected() throws Exception {
		send("POST", "abc", "abd");
		assertRejected();
	}

	@Test
	void postIsRejectedWhenTheSessionHasNoToken() throws Exception {
		send("POST", null, null);
		assertRejected();
	}

	@Test
	void postWithoutSessionIsRejected() throws Exception {
		when(request.getMethod()).thenReturn("POST");
		when(request.getParameter(CsrfFilter.TOKEN)).thenReturn("abc");
		new CsrfFilter().doFilter(request, response, chain);
		assertRejected();
	}
}
