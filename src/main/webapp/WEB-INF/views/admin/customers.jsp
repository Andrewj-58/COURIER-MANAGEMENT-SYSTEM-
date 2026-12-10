<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Customers"/>
<c:set var="pageNav" value="admin-cust"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="wrap">
  <div class="page-head"><h1>Customers</h1><span class="muted">${fn:length(customers)} registered</span></div>
  <div class="table-wrap">
    <table class="tbl">
      <thead><tr><th>Name</th><th>Username</th><th>Email</th><th>Mobile</th><th>Bookings</th><th>Joined</th></tr></thead>
      <tbody>
        <c:forEach var="u" items="${customers}">
          <tr>
            <td><c:out value="${u.fullName}"/></td>
            <td class="mono"><c:out value="${u.username}"/></td>
            <td><c:out value="${u.email}"/></td>
            <td class="mono"><c:out value="${u.phone}"/></td>
            <td><b>${u.bookingCount}</b></td>
            <td><fmt:formatDate value="${u.createdAt}" pattern="dd MMM yyyy"/></td>
          </tr>
        </c:forEach>
        <c:if test="${empty customers}"><tr><td colspan="6" class="muted">No customers have registered yet.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
