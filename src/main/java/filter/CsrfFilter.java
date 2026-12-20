package filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Set;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Rejects requests that can change data unless they carry the token of the session. */
@WebFilter("/*")
public class CsrfFilter extends HttpFilter {
	private static final long serialVersionUID = 1L;

	public static final String TOKEN = "csrfToken";

	private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");
	private static final SecureRandom RANDOM = new SecureRandom();

	/** The token to put in the forms. Creates the session and the token when needed. */
	public static String tokenOf(HttpServletRequest request) {
		HttpSession session = request.getSession();
		String token = (String) session.getAttribute(TOKEN);
		if (token == null) {
			byte[] bytes = new byte[32];
			RANDOM.nextBytes(bytes);
			token = HexFormat.of().formatHex(bytes);
			session.setAttribute(TOKEN, token);
		}
		return token;
	}

	@Override
	protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		if (SAFE_METHODS.contains(request.getMethod()) || hasValidToken(request)) {
			chain.doFilter(request, response);
		} else {
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
		}
	}

	private static boolean hasValidToken(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		String expected = session == null ? null : (String) session.getAttribute(TOKEN);
		String actual = request.getParameter(TOKEN);
		return expected != null && actual != null && MessageDigest.isEqual(
				expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
	}
}
