package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import beans.TodoBean;

public class TodoLogic {

	// UNIX_TIMESTAMP keeps the value independent of the JVM and session time zones.
	private static final String SELECT = "select id, taskname, taskurl, completed,"
			+ " unix_timestamp(created_at) as created_epoch from todo";

	public List<TodoBean> getAllTodo() throws SQLException {
		List<TodoBean> todoList = new ArrayList<>();

		try (Connection con = ConnectionBase.getConnection();
				PreparedStatement pstmt = con.prepareStatement(SELECT + " order by id");
				ResultSet rs = pstmt.executeQuery()) {

			while (rs.next()) {
				todoList.add(toBean(rs));
			}
		}
		return todoList;
	}

	/** Returns null when there is no such todo. */
	public TodoBean getTodoBean(int id) throws SQLException {
		try (Connection con = ConnectionBase.getConnection();
				PreparedStatement pstmt = con.prepareStatement(SELECT + " where id=?")) {

			pstmt.setInt(1, id);

			try (ResultSet rs = pstmt.executeQuery()) {
				return rs.next() ? toBean(rs) : null;
			}
		}
	}

	/** Returns the generated id. */
	public int insertTodo(TodoBean todoBean) throws SQLException {
		String sql = "insert into todo(taskname, taskurl) values(?,?)";

		try (Connection con = ConnectionBase.getConnection();
				PreparedStatement pstmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			pstmt.setString(1, todoBean.getTaskname());
			pstmt.setString(2, todoBean.getTaskurl());
			pstmt.executeUpdate();

			try (ResultSet keys = pstmt.getGeneratedKeys()) {
				keys.next();
				return keys.getInt(1);
			}
		}
	}

	/** Returns false when there is no such todo. */
	public boolean updateTodo(TodoBean todoBean) throws SQLException {
		String sql = "update todo set taskname=?, taskurl=? where id=?";

		try (Connection con = ConnectionBase.getConnection();
				PreparedStatement pstmt = con.prepareStatement(sql)) {

			pstmt.setString(1, todoBean.getTaskname());
			pstmt.setString(2, todoBean.getTaskurl());
			pstmt.setInt(3, todoBean.getId());

			// Connector/J counts matched rows, so saving without changes is still true.
			return pstmt.executeUpdate() > 0;
		}
	}

	/** Returns false when there is no such todo. */
	public boolean setCompleted(int id, boolean completed) throws SQLException {
		try (Connection con = ConnectionBase.getConnection();
				PreparedStatement pstmt = con.prepareStatement("update todo set completed=? where id=?")) {

			pstmt.setBoolean(1, completed);
			pstmt.setInt(2, id);
			return pstmt.executeUpdate() > 0;
		}
	}

	/** Returns false when there is no such todo. */
	public boolean deleteTodo(int id) throws SQLException {
		try (Connection con = ConnectionBase.getConnection();
				PreparedStatement pstmt = con.prepareStatement("delete from todo where id=?")) {

			pstmt.setInt(1, id);
			return pstmt.executeUpdate() > 0;
		}
	}

	private static TodoBean toBean(ResultSet rs) throws SQLException {
		TodoBean todoBean = new TodoBean(rs.getInt("id"), rs.getString("taskname"), rs.getString("taskurl"));
		todoBean.setCompleted(rs.getBoolean("completed"));
		todoBean.setCreatedAt(Instant.ofEpochSecond(rs.getLong("created_epoch")));
		return todoBean;
	}
}
