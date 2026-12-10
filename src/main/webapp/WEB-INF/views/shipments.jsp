<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="My shipments"/>
<c:set var="pageNav" value="ship"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="wrap">
  <div class="page-head">
    <h1>My shipments</h1>
    <a class="btn" href="${ctx}/app/book">Book a courier</a>
  </div>

  <c:choose>
    <c:when test="${empty shipments}">
      <div class="empty">
        <h3>Nothing booked yet</h3>
        <p>Your bookings will appear here as soon as you make one.</p>
        <a class="btn" href="${ctx}/app/book">Book a courier</a>
      </div>
    </c:when>
    <c:otherwise>
      <div class="ship-list">
        <c:forEach var="c" items="${shipments}">
          <article class="label ship">
            <div class="label-head">
              <span class="trackno" style="font-size:1.05rem"><c:out value="${c.trackingNo}"/></span>
              <span class="chip st-${c.status}"><c:out value="${c.statusLabel}"/></span>
            </div>
            <div class="label-body">
              <div class="party">
                <small>From</small><b><c:out value="${c.senderName}"/></b>
                <p><c:out value="${c.senderAddress}"/>, <c:out value="${c.senderCity}"/> <c:out value="${c.senderPincode}"/></p>
                <p class="mono"><c:out value="${c.senderPhone}"/></p>
              </div>
              <div class="arrow" aria-hidden="true">&rarr;</div>
              <div class="party">
                <small>To</small><b><c:out value="${c.receiverName}"/></b>
                <p><c:out value="${c.receiverAddress}"/>, <c:out value="${c.receiverCity}"/> <c:out value="${c.receiverPincode}"/></p>
                <p class="mono"><c:out value="${c.receiverPhone}"/></p>
              </div>
            </div>
            <div class="ship-foot">
              <div class="meta">
                <span style="text-transform:capitalize"><c:out value="${fn:toLowerCase(c.serviceType)}"/></span>
                <span style="text-transform:capitalize"><c:out value="${fn:toLowerCase(c.packageType)}"/></span>
                <span><c:out value="${c.weightKg}"/> kg</span>
                <b>&#8377;<fmt:formatNumber value="${c.cost}" minFractionDigits="2" maxFractionDigits="2"/></b>
                <span class="muted"><fmt:formatDate value="${c.createdAt}" pattern="dd MMM yyyy, HH:mm"/></span>
              </div>
              <div class="actions">
                <a class="btn btn-sm btn-ghost" href="${ctx}/track?no=${c.trackingNo}">Track</a>
                <c:if test="${c.cancellable}">
                  <form class="inline" action="${ctx}/app/shipments" method="post" data-confirm="Cancel this booking? This cannot be undone.">
                    <input type="hidden" name="csrf" value="<c:out value='${sessionScope.csrf}'/>">
                    <input type="hidden" name="id" value="${c.id}">
                    <button type="submit" class="btn btn-sm btn-danger">Cancel booking</button>
                  </form>
                </c:if>
              </div>
            </div>
          </article>
        </c:forEach>
      </div>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
