<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${empty param.title ? 'HR Helpdesk' : param.title}"/> · HR Helpdesk</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
  <link href="<c:url value='/assets/css/style.css'/>" rel="stylesheet">
</head>
<body>
<c:if test="${not empty sessionScope.user}">
  <nav class="navbar navbar-expand-lg navbar-dark navbar-hr sticky-top">
    <div class="container">
      <a class="navbar-brand d-flex align-items-center gap-2" href="<c:url value='/dashboard'/>">
        <span class="brand-mark"><i class="bi bi-people-fill"></i></span> HR Helpdesk
      </a>
      <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav">
        <span class="navbar-toggler-icon"></span>
      </button>
      <div class="collapse navbar-collapse" id="mainNav">
        <ul class="navbar-nav me-auto ms-lg-4">
          <li class="nav-item">
            <a class="nav-link ${param.active == 'dashboard' ? 'active' : ''}" href="<c:url value='/dashboard'/>">
              <i class="bi bi-grid-1x2 me-1"></i>Dashboard</a>
          </li>
          <c:if test="${sessionScope.user.role != 'HR'}">
            <li class="nav-item">
              <a class="nav-link ${param.active == 'apply' ? 'active' : ''}" href="<c:url value='/leave/apply'/>">
                <i class="bi bi-calendar-plus me-1"></i>Apply for leave</a>
            </li>
          </c:if>
        </ul>
        <div class="d-flex align-items-center gap-3">
          <div class="text-end d-none d-lg-block lh-sm">
            <div class="small fw-semibold text-white"><c:out value="${sessionScope.user.fullName}"/></div>
            <div class="role-tag"><c:out value="${sessionScope.user.role}"/></div>
          </div>
          <span class="avatar"><c:out value="${sessionScope.user.initials}"/></span>
          <form method="post" action="<c:url value='/logout'/>" class="m-0">
            <button class="btn btn-sm btn-outline-light" type="submit">
              <i class="bi bi-box-arrow-right me-1"></i>Sign out</button>
          </form>
        </div>
      </div>
    </div>
  </nav>
</c:if>