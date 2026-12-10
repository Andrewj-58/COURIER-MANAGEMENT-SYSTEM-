<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Admin overview"/>
<c:set var="pageNav" value="admin-home"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="wrap">
  <div class="page-head">
    <h1>Operations overview</h1>
    <a class="btn" href="${ctx}/admin/shipments">Manage shipments</a>
  </div>

  <div class="stats">
    <div class="stat"><b>${stats.TOTAL}</b><span>Total shipments</span></div>
    <div class="stat hot"><b>${stats.BOOKED}</b><span>Waiting for pickup</span></div>
    <div class="stat"><b>${customerCount}</b><span>Registered customers</span></div>
    <div class="stat"><b>&#8377;<fmt:formatNumber value="${revenue}" maxFractionDigits="0"/></b><span>Booked revenue</span></div>
  </div>

  <div class="grid-2" style="align-items:start">
    <section class="flat block">
      <h2>Shipments by status</h2>
      <c:forEach var="e" items="${stats}">
        <c:if test="${e.key != 'TOTAL'}">
          <div style="display:grid;grid-template-columns:150px 1fr 36px;gap:10px;align-items:center;margin-bottom:10px">
            <span class="chip st-${e.key}" style="justify-self:start"><c:out value="${e.key}"/></span>
            <div class="meter" style="margin:0"><i style="width:<fmt:formatNumber value='${stats.TOTAL > 0 ? e.value * 100 / stats.TOTAL : 0}' maxFractionDigits='0'/>%;background:var(--route)"></i></div>
            <b class="right">${e.value}</b>
          </div>
        </c:if>
      </c:forEach>
    </section>

    <section class="block">
      <h2>Newest bookings</h2>
      <div class="table-wrap">
        <table class="tbl" style="min-width:420px">
          <thead><tr><th>Tracking no.</th><th>Customer</th><th>Status</th></tr></thead>
          <tbody>
            <c:forEach var="c" items="${recent}">
              <tr>
                <td class="mono"><c:out value="${c.trackingNo}"/></td>
                <td><c:out value="${c.customerName}"/></td>
                <td><span class="chip st-${c.status}"><c:out value="${c.statusLabel}"/></span></td>
              </tr>
            </c:forEach>
            <c:if test="${empty recent}"><tr><td colspan="3" class="muted">No bookings yet.</td></tr></c:if>
          </tbody>
        </table>
      </div>
    </section>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
