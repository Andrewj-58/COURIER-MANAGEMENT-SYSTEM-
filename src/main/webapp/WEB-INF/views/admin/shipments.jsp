<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="All shipments"/>
<c:set var="pageNav" value="admin-ship"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="wrap">
  <div class="page-head"><h1>All shipments</h1></div>

  <form class="toolbar" action="${ctx}/admin/shipments" method="get">
    <div class="field">
      <label for="q">Search</label>
      <input type="text" id="q" name="q" maxlength="60" placeholder="Tracking no. or name" value="<c:out value='${filterQ}'/>">
    </div>
    <div class="field">
      <label for="status">Status</label>
      <select id="status" name="status">
        <option value="">Any status</option>
        <c:forEach var="s" items="${statuses}">
          <option value="${s}" ${filterStatus == s.name() ? 'selected' : ''}>${s.label}</option>
        </c:forEach>
      </select>
    </div>
    <button type="submit" class="btn btn-sm">Filter</button>
    <a class="btn btn-sm btn-ghost" href="${ctx}/admin/shipments">Clear</a>
  </form>

  <div class="table-wrap">
    <table class="tbl" style="min-width:900px">
      <thead><tr><th>Tracking no.</th><th>Customer</th><th>Route</th><th>Service</th><th>Price</th><th>Status</th><th>Update</th></tr></thead>
      <tbody>
        <c:forEach var="c" items="${shipments}">
          <tr>
            <td class="mono"><c:out value="${c.trackingNo}"/><br>
              <span class="muted" style="font-weight:400"><fmt:formatDate value="${c.createdAt}" pattern="dd MMM yyyy"/></span></td>
            <td><c:out value="${c.customerName}"/></td>
            <td><c:out value="${c.senderCity}"/> &rarr; <c:out value="${c.receiverCity}"/><br>
              <span class="muted"><c:out value="${c.receiverName}"/> &middot; <c:out value="${c.receiverPhone}"/></span></td>
            <td><span style="text-transform:capitalize"><c:out value="${fn:toLowerCase(c.serviceType)}"/></span><br>
              <span class="muted"><c:out value="${c.weightKg}"/> kg</span></td>
            <td>&#8377;<fmt:formatNumber value="${c.cost}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><span class="chip st-${c.status}"><c:out value="${c.statusLabel}"/></span></td>
            <td>
              <c:choose>
                <c:when test="${c.closed}"><span class="muted">Closed</span></c:when>
                <c:otherwise>
                  <details class="update">
                    <summary>Update status</summary>
                    <form action="${ctx}/admin/shipments" method="post" data-validate>
                      <input type="hidden" name="csrf" value="<c:out value='${sessionScope.csrf}'/>">
                      <input type="hidden" name="id" value="${c.id}">
                      <input type="hidden" name="fs" value="<c:out value='${filterStatus}'/>">
                      <input type="hidden" name="fq" value="<c:out value='${filterQ}'/>">
                      <div class="field">
                        <label for="st-${c.id}">New status</label>
                        <select id="st-${c.id}" name="status" data-rules="required">
                          <c:forEach var="s" items="${statuses}">
                            <option value="${s}" ${s.name() == c.status ? 'selected' : ''}>${s.label}</option>
                          </c:forEach>
                        </select>
                        <span class="field-error"></span>
                      </div>
                      <div class="field">
                        <label for="loc-${c.id}">Current location</label>
                        <input type="text" id="loc-${c.id}" name="location" maxlength="80" data-rules="required min:2 max:80" placeholder="e.g. Hyderabad hub">
                        <span class="field-error"></span>
                      </div>
                      <div class="field">
                        <label for="note-${c.id}">Note (optional)</label>
                        <input type="text" id="note-${c.id}" name="note" maxlength="150" data-rules="max:150">
                        <span class="field-error"></span>
                      </div>
                      <button type="submit" class="btn btn-sm btn-dark">Save update</button>
                    </form>
                  </details>
                </c:otherwise>
              </c:choose>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty shipments}"><tr><td colspan="7" class="muted">No shipments match this filter.</td></tr></c:if>
      </tbody>
    </table>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
