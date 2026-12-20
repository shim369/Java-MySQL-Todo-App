package beans;

import java.time.Instant;
import java.util.regex.Pattern;

public final class TodoBean {

	private static final Pattern WEB_URL = Pattern.compile("^https?://[^\\s/?#]+\\S*$", Pattern.CASE_INSENSITIVE);

	private int id;
	private String taskname = "";
	private String taskurl = "";
	private boolean completed;
	private Instant createdAt;

	public TodoBean() {
	}

	public TodoBean(int id, String taskname, String taskurl) {
		this.id = id;
		setTaskname(taskname);
		setTaskurl(taskurl);
	}

	/** Only http(s) URLs are safe to render as a link ("javascript:" and the like are not). */
	public static boolean isWebUrl(String url) {
		return WEB_URL.matcher(url).matches();
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getTaskname() {
		return taskname;
	}

	public void setTaskname(String taskname) {
		this.taskname = taskname == null ? "" : taskname;
	}

	public String getTaskurl() {
		return taskurl;
	}

	public void setTaskurl(String taskurl) {
		this.taskurl = taskurl == null ? "" : taskurl;
	}

	public boolean isCompleted() {
		return completed;
	}

	public void setCompleted(boolean completed) {
		this.completed = completed;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public long getCreatedAtMillis() {
		return createdAt == null ? 0 : createdAt.toEpochMilli();
	}

	public boolean isLinkable() {
		return isWebUrl(taskurl);
	}

	/** Host and path of the URL, without the scheme, query and trailing slash. */
	public String getUrlLabel() {
		return taskurl.replaceFirst("(?i)^https?://", "").replaceFirst("[?#].*$", "").replaceFirst("/$", "");
	}
}
