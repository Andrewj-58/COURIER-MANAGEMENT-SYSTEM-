<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Track a parcel"/>
<c:set var="pageNav" value="track"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="wrap">
  <div class="page-head"><h1>Track a parcel</h1></div>

  <div class="label" style="max-width:640px;margin-bottom:34px">
    <div class="label-head"><span>Enter tracking number</span><span class="mono">GET /track</span></div>
    <div class="label-body">
      <form action="${ctx}/track" method="get" data-validate>
        <div class="field${not empty trackError ? ' has-error' : ''}">
          <label for="no">Tracking number</label>
          <input type="text" id="no" name="no" data-rules="required tracking" data-upper maxlength="13"
                 placeholder="CMS0000000000" autocomplete="off" value="<c:out value='${trackNo}'/>">
          <span class="field-error"><c:out value="${trackError}"/></span>
        </div>
        <button type="submit" class="btn">Find my parcel</button>
      </form>
    </div>
  </div>

  <c:if test="${not empty shipment}">
    <div class="label" style="margin-bottom:20px">
      <div class="label-head">
        <span class="trackno"><c:out value="${shipment.trackingNo}"/></span>
        <span class="chip st-${shipment.status}"><c:out value="${shipment.statusLabel}"/></span>
      </div>
      <div class="label-body">
        <div class="track-route">
          <div><small class="muted">From</small><br><b><c:out value="${shipment.senderCity}"/></b></div>
          <div class="line" aria-hidden="true"></div>
          <div><small class="muted">To</small><br><b><c:out value="${shipment.receiverCity}"/></b></div>
        </div>
        <p class="muted" style="margin:0">
          <span style="text-transform:capitalize"><c:out value="${fn:toLowerCase(shipment.serviceType)}"/></span> delivery
          &middot; <span style="text-transform:capitalize"><c:out value="${fn:toLowerCase(shipment.packageType)}"/></span>
          &middot; <c:out value="${shipment.weightKg}"/> kg
          &middot; booked <fmt:formatDate value="${shipment.createdAt}" pattern="dd MMM yyyy"/>
        </p>
      </div>
    </div>

    <div class="flat">
      <h2>Journey so far</h2>
      <ol class="timeline">
        <c:forEach var="e" items="${events}">
          <li>
            <b><c:out value="${e.statusLabel}"/> &middot; <c:out value="${e.location}"/></b>
            <c:if test="${not empty e.note}"><span><c:out value="${e.note}"/></span><br></c:if>
            <span class="when"><fmt:formatDate value="${e.createdAt}" pattern="dd MMM yyyy, HH:mm"/></span>
          </li>
        </c:forEach>
      </ol>
    </div>
  </c:if>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
