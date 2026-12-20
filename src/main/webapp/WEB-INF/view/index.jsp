<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="editing" value="${dialog == 'edit'}"/>
<!DOCTYPE html>
<html lang="en">
<head>
<%@ include file="head.jspf"%>
<title>BrewTodo — Java MySQL Todo App</title>
<script src="${ctx}/vendor/lottie/lottie_light.min.js" defer></script>
<script src="${ctx}/js/animations.js" defer></script>
<script src="${ctx}/js/app.js" defer></script>
</head>
<body data-index="${ctx}/TodoIndex">

<%@ include file="header.jspf"%>

<main>
  <section class="card">
    <div class="hero">
      <div class="hero-text">
        <h1><span id="greet">Welcome back.</span><br>Let's <em>brew</em> some tasks.</h1>
        <p>Every task keeps a name and a link — one place for what to do and where to do it.</p>
        <div class="stats">
          <div class="stat"><b id="sTotal">${fn:length(todoList)}</b>Total tasks</div>
          <div class="stat"><b id="sLinks">${linkCount}</b>With links</div>
          <div class="stat"><b id="sDate">—</b>Today</div>
        </div>
      </div>
      <div class="cup" id="cupAnim" aria-hidden="true"></div>
    </div>

    <div class="toolbar">
      <label class="search">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#8B7566" stroke-width="2.4" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="M20 20l-4-4"/></svg>
        <input id="q" type="search" placeholder="Search tasks…" aria-label="Search tasks" autocomplete="off">
      </label>
      <div class="chips" role="group" aria-label="Filter tasks">
        <button type="button" class="chip on" data-filter="all" aria-pressed="true">All</button>
        <button type="button" class="chip" data-filter="active" aria-pressed="false">Active</button>
        <button type="button" class="chip" data-filter="done" aria-pressed="false">Done</button>
        <button type="button" class="chip" data-filter="url" aria-pressed="false">With URL</button>
        <button type="button" class="chip" data-filter="recent" aria-pressed="false">Recent</button>
      </div>
    </div>

    <div class="list" id="list">
      <div class="empty" id="empty" ${empty todoList ? '' : 'hidden'}>
        <div class="cup" id="emptyCup" aria-hidden="true"></div>
        <span id="emptyText">Your cup is empty — add your first task.</span>
      </div>
      <c:forEach var="todo" items="${todoList}">
      <c:set var="name" value="${fn:escapeXml(todo.taskname)}"/>
      <c:set var="url" value="${fn:escapeXml(todo.taskurl)}"/>
      <div class="row${todo.completed ? ' done' : ''}${todo.id == flashId ? ' flash' : ''}" data-id="${todo.id}" data-name="${name}" data-url="${url}" data-created="${todo.createdAtMillis}">
        <div class="id">#${todo.id < 10 ? '0' : ''}${todo.id}</div>
        <div class="name">${name}<small><time datetime="${todo.createdAt}">Added ${fn:substringBefore(todo.createdAt, 'T')}</time></small></div>
        <c:choose>
          <c:when test="${todo.linkable}"><a class="link" href="${url}" title="${url}" target="_blank" rel="noopener noreferrer">🌐 ${fn:escapeXml(todo.urlLabel)}</a></c:when>
          <c:when test="${not empty url}"><span class="link none">🔗 ${url}</span></c:when>
          <c:otherwise><span class="link none">No link</span></c:otherwise>
        </c:choose>
        <div class="acts">
          <form method="post" action="${ctx}/TodoToggle">
            <input type="hidden" name="csrfToken" value="${csrfToken}">
            <input type="hidden" name="id" value="${todo.id}">
            <input type="hidden" name="completed" value="${not todo.completed}">
            <button type="submit" class="ic check" title="${todo.completed ? 'Mark as not done' : 'Mark as done'}" aria-label="Done: ${name}" aria-pressed="${todo.completed}"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12l5 5 9-10"/></svg></button>
          </form>
          <a class="ic" href="${ctx}/TodoUpdate?id=${todo.id}" data-action="edit" title="Edit" aria-label="Edit ${name}"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 20h4L19 9l-4-4L4 16z"/></svg></a>
          <a class="ic del" href="${ctx}/TodoDelete?id=${todo.id}" data-action="delete" title="Delete" aria-label="Delete ${name}"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13"/></svg></a>
        </div>
      </div>
      </c:forEach>
    </div>
  </section>
  <footer>BrewTodo · Servlet / JSP / MySQL</footer>
</main>

<!-- Add / Edit -->
<div class="overlay${dialog == 'add' or editing ? ' open' : ''}" id="formOv">
  <form class="dialog card form" id="todoForm" method="post" role="dialog" aria-modal="true" aria-labelledby="formTitle"
        action="${ctx}/${editing ? 'TodoUpdateComplete' : 'TodoInsertComplete'}"
        data-insert="${ctx}/TodoInsertComplete" data-update="${ctx}/TodoUpdateComplete">
    <input type="hidden" name="csrfToken" value="${csrfToken}">
    <input type="hidden" name="id" value="${editing ? form.id : ''}">
    <h2><span class="badge"><svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" aria-hidden="true"><path d="M12 5v14M5 12h14"/></svg></span><span id="formTitle">${editing ? 'Edit Todo' : 'Add Todo'}</span></h2>
    <p class="sub" id="formSub">${editing ? 'Refill this task — update the details.' : 'A fresh cup — what\'s next on your list?'}</p>
    <div class="field">
      <label for="fName">TASK NAME</label>
      <input id="fName" name="taskname" class="${empty errors.taskname ? '' : 'err'}" value="${fn:escapeXml(form.taskname)}" maxlength="255" required aria-describedby="fNameErr" autocomplete="off" placeholder="e.g. Review PreparedStatement usage">
      <p class="field-err" id="fNameErr" ${empty errors.taskname ? 'hidden' : ''}>${errors.taskname}</p>
    </div>
    <div class="field">
      <label for="fUrl">TASK URL</label>
      <input id="fUrl" name="taskurl" class="${empty errors.taskurl ? '' : 'err'}" value="${fn:escapeXml(form.taskurl)}" maxlength="255" inputmode="url" aria-describedby="fUrlErr" autocomplete="off" placeholder="https://example.com">
      <p class="field-err" id="fUrlErr" ${empty errors.taskurl ? 'hidden' : ''}>${errors.taskurl}</p>
    </div>
    <div class="formacts">
      <a class="btn ghost" href="${ctx}/TodoIndex" data-close>← Back to list</a>
      <button type="submit" class="btn" id="formBtn">${editing ? 'Update task' : 'Save task'}</button>
    </div>
  </form>
</div>

<!-- Delete -->
<div class="overlay${dialog == 'delete' ? ' open' : ''}" id="delOv">
  <div class="dialog card confirm" role="alertdialog" aria-modal="true" aria-labelledby="delTitle" aria-describedby="delText">
    <div class="trash" id="trashAnim" aria-hidden="true"></div>
    <div>
      <h3 id="delTitle">Delete this task?</h3>
      <p id="delText"><c:if test="${dialog == 'delete'}">“${fn:escapeXml(form.taskname)}” will be removed.</c:if></p>
      <form class="b2" id="delForm" method="post" action="${ctx}/TodoDeleteComplete">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="id" value="${dialog == 'delete' ? form.id : ''}">
        <button type="submit" class="btn danger">Delete</button>
        <a class="btn ghost" id="delCancel" href="${ctx}/TodoIndex" data-close>Cancel</a>
      </form>
    </div>
  </div>
</div>

<c:if test="${not empty flashMessage}">
<div class="toast show" id="toast" role="status"><span class="dot"><svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12l5 5 9-10"/></svg></span><span>${flashMessage}</span></div>
</c:if>
</body>
</html>
