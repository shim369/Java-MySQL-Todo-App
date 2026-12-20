<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" isErrorPage="true"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="status" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<!DOCTYPE html>
<html lang="en">
<head>
<%@ include file="head.jspf"%>
<title>Error — BrewTodo</title>
</head>
<body>
<%@ include file="header.jspf"%>
<main>
  <section class="card message">
    <c:choose>
      <c:when test="${status == 403}"><h1>This page has expired.</h1><p>Nothing was changed. Go back to the list and try again.</p></c:when>
      <c:when test="${status == 404}"><h1>Nothing here.</h1><p>The page or task does not exist. It may have been deleted.</p></c:when>
      <c:otherwise><h1>Something went wrong.</h1><p>The request could not be completed. Please try again later.</p></c:otherwise>
    </c:choose>
    <a class="btn" href="${ctx}/TodoIndex">← Back to list</a>
  </section>
</main>
</body>
</html>
