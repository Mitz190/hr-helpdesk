<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
  <jsp:param name="title" value="Sign in"/>
</jsp:include>

<div class="login-wrap">
  <div class="login-hero d-none d-lg-flex">
    <div>
      <div class="brand-mark brand-mark-lg mb-4"><i class="bi bi-people-fill"></i></div>
      <h1 class="display-6 fw-bold mb-3">Everything people-related,<br>in one place.</h1>
      <p class="lead opacity-75 mb-4">Request leave, track approvals and get answers from HR without the email chains.</p>
      <ul class="list-unstyled hero-points">
        <li><i class="bi bi-check-circle-fill me-2"></i>Apply for leave in under a minute</li>
        <li><i class="bi bi-check-circle-fill me-2"></i>Managers approve with one click</li>
        <li><i class="bi bi-check-circle-fill me-2"></i>Live leave balance, always accurate</li>
      </ul>
    </div>
  </div>

  <div class="login-panel">
    <div class="login-card">
      <h2 class="fw-bold mb-1">Welcome back</h2>
      <p class="text-muted mb-4">Sign in to your HR Helpdesk account</p>

      <c:if test="${not empty error}">
        <div class="alert alert-danger py-2"><i class="bi bi-exclamation-circle me-1"></i><c:out value="${error}"/></div>
      </c:if>

      <form method="post" action="<c:url value='/login'/>" autocomplete="on">
        <div class="mb-3">
          <label class="form-label fw-medium" for="email">Email</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-envelope"></i></span>
            <input type="email" class="form-control" id="email" name="email" required autofocus
                   value="<c:out value='${email}'/>" placeholder="you@company.com">
          </div>
        </div>
        <div class="mb-4">
          <label class="form-label fw-medium" for="password">Password</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-lock"></i></span>
            <input type="password" class="form-control" id="password" name="password" required placeholder="••••••••">
          </div>
        </div>
        <button class="btn btn-primary w-100 py-2 fw-semibold" type="submit">Sign in</button>
      </form>

      <div class="demo-box mt-4">
        <div class="fw-semibold small mb-2"><i class="bi bi-info-circle me-1"></i>Demo accounts (password: Password@123)</div>
        <div class="small text-muted">
          <div><code>anita@company.com</code> Employee</div>
          <div><code>manager@company.com</code> Manager</div>
          <div><code>hr@company.com</code> HR</div>
        </div>
      </div>
    </div>
  </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>