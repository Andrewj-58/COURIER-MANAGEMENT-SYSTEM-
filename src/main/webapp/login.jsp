<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Log in"/>
<c:set var="pageNav" value="login"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="wrap auth">
  <div>
    <h1>Welcome back</h1>
    <p class="lead">Log in to book couriers, follow your parcels and manage your shipments.</p>
    <c:if test="${param.registered == '1'}"><div class="flash" style="margin-bottom:16px">Account created. You can log in now.</div></c:if>
    <c:if test="${param.loggedout == '1'}"><div class="flash" style="margin-bottom:16px">You have been logged out.</div></c:if>
    <c:if test="${param.required == '1'}"><div class="flash err" style="margin-bottom:16px">Please log in to open that page.</div></c:if>
    <c:if test="${param.expired == '1'}"><div class="flash err" style="margin-bottom:16px">Your session timed out. Please log in again.</div></c:if>
  </div>

  <div class="label">
    <div class="label-head"><span>Customer &amp; admin login</span><span class="mono">POST /login</span></div>
    <div class="label-body">
      <c:if test="${not empty loginError}"><div class="flash err" style="margin:0 0 16px"><c:out value="${loginError}"/></div></c:if>
      <form action="${ctx}/login" method="post" data-validate>
        <x:field name="username" label="Username or email" rules="required" autocomplete="username" maxlength="100"/>
        <x:field name="password" label="Password" type="password" rules="required" autocomplete="current-password" maxlength="64"/>
        <button type="submit" class="btn btn-block">Log in</button>
      </form>
      <p class="switch">New here? <a href="${ctx}/register.jsp">Create an account</a></p>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
