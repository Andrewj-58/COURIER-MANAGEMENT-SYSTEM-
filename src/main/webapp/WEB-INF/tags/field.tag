<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="name" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="type" %>
<%@ attribute name="rules" %>
<%@ attribute name="placeholder" %>
<%@ attribute name="maxlength" %>
<%@ attribute name="rows" %>
<%@ attribute name="hint" %>
<%@ attribute name="autocomplete" %>
<%@ attribute name="value" %>
<%@ attribute name="strength" %>
<c:set var="t" value="${empty type ? 'text' : type}"/>
<div class="field${not empty errors[name] ? ' has-error' : ''}">
  <label for="${name}">${label}</label>
  <c:choose>
    <c:when test="${t == 'textarea'}">
      <textarea id="${name}" name="${name}" rows="${empty rows ? 3 : rows}" data-rules="${rules}"
        <c:if test="${not empty maxlength}">maxlength="${maxlength}"</c:if>
        <c:if test="${not empty placeholder}">placeholder="${placeholder}"</c:if>><c:out value="${empty param[name] ? value : param[name]}"/></textarea>
    </c:when>
    <c:when test="${t == 'password'}">
      <input type="password" id="${name}" name="${name}" data-rules="${rules}"
        <c:if test="${not empty strength}">data-strength</c:if>
        <c:if test="${not empty autocomplete}">autocomplete="${autocomplete}"</c:if>
        <c:if test="${not empty maxlength}">maxlength="${maxlength}"</c:if>>
    </c:when>
    <c:otherwise>
      <input type="${t}" id="${name}" name="${name}" data-rules="${rules}"
        value="<c:out value="${empty param[name] ? value : param[name]}"/>"
        <c:if test="${not empty maxlength}">maxlength="${maxlength}"</c:if>
        <c:if test="${not empty placeholder}">placeholder="${placeholder}"</c:if>
        <c:if test="${not empty autocomplete}">autocomplete="${autocomplete}"</c:if>
        >
    </c:otherwise>
  </c:choose>
  <c:if test="${not empty hint}"><small class="hint">${hint}</small></c:if>
  <span class="field-error"><c:out value="${errors[name]}"/></span>
</div>
