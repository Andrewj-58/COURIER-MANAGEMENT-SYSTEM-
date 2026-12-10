<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Book a courier"/>
<c:set var="pageNav" value="book"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="wrap">
  <div class="page-head"><h1>Book a courier</h1></div>

  <div class="label" style="margin-bottom:30px">
    <div class="label-head"><span>Booking form</span><span class="mono">POST /app/book</span></div>
    <div class="label-body">
      <c:if test="${not empty errors}"><div class="flash err" style="margin:0 0 18px">Some details need fixing. Check the highlighted fields.</div></c:if>
      <form action="${ctx}/app/book" method="post" data-validate>
        <input type="hidden" name="csrf" value="<c:out value='${sessionScope.csrf}'/>">

        <div class="grid-2">
          <fieldset>
            <legend>Sender (pickup)</legend>
            <x:field name="senderName" label="Name" rules="required name" maxlength="60" value="${sessionScope.fullName}"/>
            <x:field name="senderPhone" label="Mobile number" type="tel" rules="required phone" maxlength="10" value="${sessionScope.phone}"/>
            <x:field name="senderAddress" label="Pickup address" type="textarea" rules="required address" maxlength="200"/>
            <div class="grid-2">
              <x:field name="senderCity" label="City" rules="required city" maxlength="40"/>
              <x:field name="senderPincode" label="PIN code" rules="required pincode" maxlength="6"/>
            </div>
          </fieldset>

          <fieldset>
            <legend>Receiver (delivery)</legend>
            <x:field name="receiverName" label="Name" rules="required name" maxlength="60"/>
            <x:field name="receiverPhone" label="Mobile number" type="tel" rules="required phone" maxlength="10"/>
            <x:field name="receiverAddress" label="Delivery address" type="textarea" rules="required address" maxlength="200"/>
            <div class="grid-2">
              <x:field name="receiverCity" label="City" rules="required city" maxlength="40"/>
              <x:field name="receiverPincode" label="PIN code" rules="required pincode" maxlength="6"/>
            </div>
          </fieldset>
        </div>

        <fieldset>
          <legend>Parcel</legend>
          <div class="grid-3">
            <div class="field${not empty errors.packageType ? ' has-error' : ''}">
              <label for="packageType">Package type</label>
              <select id="packageType" name="packageType" data-rules="required">
                <c:forEach var="t" items="${['DOCUMENT','PARCEL','FRAGILE','ELECTRONICS','CLOTHING']}">
                  <option value="${t}" ${(empty param.packageType ? 'PARCEL' : param.packageType) == t ? 'selected' : ''}>${fn:toUpperCase(fn:substring(t,0,1))}${fn:toLowerCase(fn:substring(t,1,-1))}</option>
                </c:forEach>
              </select>
              <span class="field-error"><c:out value="${errors.packageType}"/></span>
            </div>
            <x:field name="weight" label="Weight (kg)" type="text" rules="required weight" maxlength="5" hint="Between 0.1 and 50 kg"/>
            <div class="field${not empty errors.serviceType ? ' has-error' : ''}">
              <label for="serviceType">Delivery speed</label>
              <select id="serviceType" name="serviceType" data-rules="required">
                <option value="STANDARD" ${empty param.serviceType or param.serviceType == 'STANDARD' ? 'selected' : ''}>Standard (3-5 days)</option>
                <option value="EXPRESS" ${param.serviceType == 'EXPRESS' ? 'selected' : ''}>Express (1-2 days)</option>
                <option value="OVERNIGHT" ${param.serviceType == 'OVERNIGHT' ? 'selected' : ''}>Overnight (next morning)</option>
              </select>
              <span class="field-error"><c:out value="${errors.serviceType}"/></span>
            </div>
          </div>
          <x:field name="description" label="Note for the courier (optional)" type="textarea" rows="2" rules="max:200" maxlength="200" hint="What is inside, or how to handle it."/>
        </fieldset>

        <div class="estimate"><span>Estimated price</span><strong id="estimate">--</strong></div>
        <button type="submit" class="btn">Confirm booking</button>
      </form>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
