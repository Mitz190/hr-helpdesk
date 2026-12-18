<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
  <jsp:param name="title" value="Dashboard"/>
  <jsp:param name="active" value="dashboard"/>
</jsp:include>

<main class="container py-4">
  <jsp:include page="/WEB-INF/views/common/flash.jsp"/>

  <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
    <div>
      <h1 class="page-title mb-1">Hello, <c:out value="${sessionScope.user.fullName}"/></h1>
      <p class="text-muted mb-0">
        <c:out value="${sessionScope.user.department}"/> &middot; <c:out value="${sessionScope.user.role}"/>
      </p>
    </div>
    <c:if test="${sessionScope.user.role != 'HR'}">
      <a class="btn btn-primary" href="<c:url value='/leave/apply'/>">
        <i class="bi bi-plus-lg me-1"></i>Apply for leave</a>
    </c:if>
  </div>

  <%-- ===== Stat cards ===== --%>
  <div class="row g-3 mb-4">
    <div class="col-6 col-lg-3">
      <div class="stat-card">
        <div class="stat-icon bg-primary-subtle text-primary"><i class="bi ${sessionScope.user.role == 'HR' ? 'bi-collection' : 'bi-calendar-heart'}"></i></div>
        <div>
          <c:choose>
            <c:when test="${sessionScope.user.role == 'HR'}">
              <div class="stat-value">${totalCount}</div><div class="stat-label">Total requests</div>
            </c:when>
            <c:otherwise>
              <div class="stat-value">${sessionScope.user.leaveBalance}</div><div class="stat-label">Annual days left</div>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </div>
    <div class="col-6 col-lg-3">
      <div class="stat-card">
        <div class="stat-icon bg-warning-subtle text-warning-emphasis"><i class="bi bi-hourglass-split"></i></div>
        <div><div class="stat-value">${pendingCount}</div><div class="stat-label">Pending</div></div>
      </div>
    </div>
    <div class="col-6 col-lg-3">
      <div class="stat-card">
        <div class="stat-icon bg-success-subtle text-success"><i class="bi bi-check2-circle"></i></div>
        <div><div class="stat-value">${approvedCount}</div><div class="stat-label">Approved</div></div>
      </div>
    </div>
    <div class="col-6 col-lg-3">
      <div class="stat-card">
        <div class="stat-icon bg-danger-subtle text-danger"><i class="bi bi-x-circle"></i></div>
        <div><div class="stat-value">${rejectedCount}</div><div class="stat-label">Rejected</div></div>
      </div>
    </div>
  </div>

  <%-- ===== Review queue (Manager + HR) ===== --%>
  <c:if test="${sessionScope.user.role == 'MANAGER' || sessionScope.user.role == 'HR'}">
    <div class="card-panel mb-4">
      <div class="card-head">
        <h2><i class="bi bi-inbox me-2 text-primary"></i>Awaiting your review</h2>
        <span class="badge text-bg-primary rounded-pill">${reviewQueue.size()}</span>
      </div>
      <div class="table-responsive">
        <table class="table table-hover mb-0 align-middle">
          <thead>
            <tr><th>Employee</th><th>Type</th><th>Dates</th><th>Days</th><th>Reason</th><th>Decision</th></tr>
          </thead>
          <tbody>
            <c:forEach var="r" items="${reviewQueue}">
              <tr>
                <td class="fw-medium"><c:out value="${r.employeeName}"/></td>
                <td>${r.leaveTypeLabel}</td>
                <td class="text-nowrap">${r.startDate} &rarr; ${r.endDate}</td>
                <td>${r.days}</td>
                <td class="reason-cell"><c:out value="${r.reason}"/></td>
                <td>
                  <form method="post" action="<c:url value='/leave/review'/>" class="review-form">
                    <input type="hidden" name="id" value="${r.id}">
                    <input type="text" name="comment" class="form-control form-control-sm"
                           maxlength="255" placeholder="Comment (required to reject)">
                    <button type="submit" name="decision" value="APPROVE" class="btn btn-sm btn-success">Approve</button>
                    <button type="submit" name="decision" value="REJECT" class="btn btn-sm btn-outline-danger">Reject</button>
                  </form>
                </td>
              </tr>
            </c:forEach>
            <c:if test="${empty reviewQueue}">
              <tr><td colspan="6" class="empty-state"><i class="bi bi-emoji-smile d-block fs-3 mb-1"></i>You're all caught up.</td></tr>
            </c:if>
          </tbody>
        </table>
      </div>
    </div>
  </c:if>

  <%-- ===== My requests (Employee + Manager) ===== --%>
  <c:if test="${sessionScope.user.role != 'HR'}">
    <div class="card-panel">
      <div class="card-head"><h2><i class="bi bi-calendar-check me-2 text-primary"></i>My leave requests</h2></div>
      <div class="table-responsive">
        <table class="table table-hover mb-0 align-middle">
          <thead>
            <tr><th>Type</th><th>Dates</th><th>Days</th><th>Reason</th><th>Status</th><th>Reviewer note</th><th>Applied</th></tr>
          </thead>
          <tbody>
            <c:forEach var="r" items="${myRequests}">
              <tr>
                <td>${r.leaveTypeLabel}</td>
                <td class="text-nowrap">${r.startDate} &rarr; ${r.endDate}</td>
                <td>${r.days}</td>
                <td class="reason-cell"><c:out value="${r.reason}"/></td>
                <td><span class="status st-${r.status.toLowerCase()}">${r.statusLabel}</span></td>
                <td class="reason-cell text-muted"><c:out value="${r.reviewerComment}" default="—"/></td>
                <td class="text-muted text-nowrap">${r.appliedOn}</td>
              </tr>
            </c:forEach>
            <c:if test="${empty myRequests}">
              <tr><td colspan="7" class="empty-state"><i class="bi bi-calendar-x d-block fs-3 mb-1"></i>No requests yet. Apply for your first leave.</td></tr>
            </c:if>
          </tbody>
        </table>
      </div>
    </div>
  </c:if>

  <%-- ===== All requests (HR) ===== --%>
  <c:if test="${sessionScope.user.role == 'HR'}">
    <div class="card-panel">
      <div class="card-head"><h2><i class="bi bi-collection me-2 text-primary"></i>All leave requests</h2></div>
      <div class="table-responsive">
        <table class="table table-hover mb-0 align-middle">
          <thead>
            <tr><th>Employee</th><th>Type</th><th>Dates</th><th>Days</th><th>Status</th><th>Reviewer note</th><th>Applied</th></tr>
          </thead>
          <tbody>
            <c:forEach var="r" items="${allRequests}">
              <tr>
                <td class="fw-medium"><c:out value="${r.employeeName}"/></td>
                <td>${r.leaveTypeLabel}</td>
                <td class="text-nowrap">${r.startDate} &rarr; ${r.endDate}</td>
                <td>${r.days}</td>
                <td><span class="status st-${r.status.toLowerCase()}">${r.statusLabel}</span></td>
                <td class="reason-cell text-muted"><c:out value="${r.reviewerComment}" default="—"/></td>
                <td class="text-muted text-nowrap">${r.appliedOn}</td>
              </tr>
            </c:forEach>
            <c:if test="${empty allRequests}">
              <tr><td colspan="7" class="empty-state">No leave requests in the system yet.</td></tr>
            </c:if>
          </tbody>
        </table>
      </div>
    </div>
  </c:if>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>