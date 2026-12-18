<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${not empty sessionScope.flash}">
  <div class="alert alert-${sessionScope.flashType} alert-dismissible fade show" role="alert">
    <c:out value="${sessionScope.flash}"/>
    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
  </div>
  <c:remove var="flash" scope="session"/>
  <c:remove var="flashType" scope="session"/>
</c:if>