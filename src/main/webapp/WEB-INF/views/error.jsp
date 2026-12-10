<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<c:set var="pageTitle" value="Something went wrong"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="wrap errpage">
  <div class="code"><c:out value="${empty code ? 'Oops' : code}"/></div>
  <h2>
    <c:choose>
      <c:when test="${code == 403}">You don't have access to this page.</c:when>
      <c:when test="${code == 404}">This page has gone missing.</c:when>
      <c:otherwise>The server hit a problem.</c:otherwise>
    </c:choose>
  </h2>
  <p class="muted">
    <c:choose>
      <c:when test="${code == 403}">Log in with an account that has permission, or go back and reload the form.</c:when>
      <c:when test="${code == 404}">Check the address, or head back home and start again.</c:when>
      <c:otherwise>Try again in a moment. If it keeps happening, check that MySQL is running and db.properties is correct.</c:otherwise>
    </c:choose>
  </p>
  <a class="btn" href="${ctx}/index.jsp">Back to home</a>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
