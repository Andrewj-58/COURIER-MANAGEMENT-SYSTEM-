<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Create account"/>
<c:set var="pageNav" value="register"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="wrap auth">
  <div>
    <h1>Create your account</h1>
    <p class="lead">One account is all you need to book and track parcels.</p>
    <ul>
      <li>Usernames use 4-20 letters, numbers or underscores.</li>
      <li>Passwords need 8+ characters with upper and lower case letters, a number and a symbol.</li>
      <li>Phone numbers are 10-digit Indian mobile numbers.</li>
    </ul>
    <p class="switch">Already registered? <a href="${ctx}/login.jsp">Log in</a></p>
  </div>

  <div class="label">
    <div class="label-head"><span>New customer</span><span class="mono">POST /register</span></div>
    <div class="label-body">
      <form action="${ctx}/register" method="post" data-validate>
        <x:field name="fullName" label="Full name" rules="required name" autocomplete="name" maxlength="60"/>
        <div class="grid-2">
          <x:field name="email" label="Email" type="email" rules="required email" autocomplete="email" maxlength="100"/>
          <x:field name="phone" label="Mobile number" type="tel" rules="required phone" autocomplete="tel" maxlength="10" placeholder="9876543210"/>
        </div>
        <x:field name="username" label="Username" rules="required username" autocomplete="username" maxlength="20"/>
        <div class="grid-2">
          <x:field name="password" label="Password" type="password" rules="required password" autocomplete="new-password" maxlength="64" strength="true"/>
          <x:field name="confirm" label="Confirm password" type="password" rules="required match:#password" autocomplete="new-password" maxlength="64"/>
        </div>
        <button type="submit" class="btn btn-block">Create account</button>
      </form>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
