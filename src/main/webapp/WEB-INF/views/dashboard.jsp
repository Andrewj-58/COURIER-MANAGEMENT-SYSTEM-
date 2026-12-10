<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Dashboard"/>
<c:set var="pageNav" value="home"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="wrap">
  <div class="page-head">
    <h1>Hello, <c:out value="${sessionScope.fullName}"/></h1>
    <a class="btn" href="${ctx}/app/book">Book a courier</a>
  </div>

  <div class="stats">
    <div class="stat"><b>${stats.TOTAL}</b><span>Total bookings</span></div>
    <div class="stat"><b>${stats.BOOKED}</b><span>Waiting for pickup</span></div>
    <div class="stat hot"><b>${stats.PICKED_UP + stats.IN_TRANSIT + stats.OUT_FOR_DELIVERY}</b><span>On the move</span></div>
    <div class="stat"><b>${stats.DELIVERED}</b><span>Delivered</span></div>
  </div>

  <section class="block">
    <h2>Latest shipments</h2>
    <c:choose>
      <c:when test="${empty recent}">
        <div class="empty">
          <h3>No shipments yet</h3>
          <p>Book your first courier and it will show up here with live tracking.</p>
          <a class="btn" href="${ctx}/app/book">Book a courier</a>
        </div>
      </c:when>
      <c:otherwise>
        <div class="table-wrap">
          <table class="tbl">
            <thead><tr><th>Tracking no.</th><th>To</th><th>Service</th><th>Status</th><th>Booked</th><th></th></tr></thead>
            <tbody>
              <c:forEach var="c" items="${recent}">
                <tr>
                  <td class="mono"><c:out value="${c.trackingNo}"/></td>
                  <td><c:out value="${c.receiverName}"/><br><span class="muted"><c:out value="${c.receiverCity}"/></span></td>
                  <td style="text-transform:capitalize"><c:out value="${fn:toLowerCase(c.serviceType)}"/></td>
                  <td><span class="chip st-${c.status}"><c:out value="${c.statusLabel}"/></span></td>
                  <td><fmt:formatDate value="${c.createdAt}" pattern="dd MMM yyyy"/></td>
                  <td><a href="${ctx}/track?no=${c.trackingNo}">Track</a></td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
        <p style="margin-top:14px"><a href="${ctx}/app/shipments">See all shipments</a></p>
      </c:otherwise>
    </c:choose>
  </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
