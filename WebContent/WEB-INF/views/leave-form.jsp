<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
  <jsp:param name="title" value="Apply for leave"/>
  <jsp:param name="active" value="apply"/>
</jsp:include>

<main class="container py-4">
  <div class="row justify-content-center">
    <div class="col-lg-7">
      <h1 class="page-title mb-1">Apply for leave</h1>
      <p class="text-muted mb-4">
        Annual leave balance: <strong>${sessionScope.user.leaveBalance} days</strong>
      </p>

      <c:if test="${not empty errors}">
        <div class="alert alert-danger">
          <div class="fw-semibold mb-1"><i class="bi bi-exclamation-triangle me-1"></i>Please fix the following:</div>
          <ul class="mb-0 ps-3">
            <c:forEach var="e" items="${errors}"><li><c:out value="${e}"/></li></c:forEach>
          </ul>
        </div>
      </c:if>

      <div class="card-panel p-4">
        <form method="post" action="<c:url value='/leave/apply'/>" novalidate>
          <div class="mb-3">
            <label class="form-label fw-medium" for="leaveType">Leave type</label>
            <select class="form-select" id="leaveType" name="leaveType" required>
              <option value="ANNUAL" ${param.leaveType == 'ANNUAL' ? 'selected' : ''}>Annual leave</option>
              <option value="SICK"   ${param.leaveType == 'SICK'   ? 'selected' : ''}>Sick leave</option>
              <option value="CASUAL" ${param.leaveType == 'CASUAL' ? 'selected' : ''}>Casual leave</option>
            </select>
            <div class="form-text">Only annual leave is deducted from your balance.</div>
          </div>

          <div class="row g-3 mb-3">
            <div class="col-md-6">
              <label class="form-label fw-medium" for="startDate">Start date</label>
              <input type="date" class="form-control" id="startDate" name="startDate" required
                     min="${today}" value="<c:out value='${param.startDate}'/>">
            </div>
            <div class="col-md-6">
              <label class="form-label fw-medium" for="endDate">End date</label>
              <input type="date" class="form-control" id="endDate" name="endDate" required
                     min="${today}" value="<c:out value='${param.endDate}'/>">
            </div>
          </div>

          <div class="days-preview mb-3">
            <i class="bi bi-calendar-range me-2"></i>Duration: <strong id="daysPreview">—</strong>
          </div>

          <div class="mb-4">
            <label class="form-label fw-medium" for="reason">Reason</label>
            <textarea class="form-control" id="reason" name="reason" rows="3" maxlength="255" required
                      placeholder="Briefly describe why you need this leave"><c:out value="${param.reason}"/></textarea>
          </div>

          <div class="d-flex gap-2">
            <button type="submit" class="btn btn-primary px-4">Submit request</button>
            <a class="btn btn-light" href="<c:url value='/dashboard'/>">Cancel</a>
          </div>
        </form>
      </div>
    </div>
  </div>
</main>

<script>
  const s = document.getElementById('startDate');
  const e = document.getElementById('endDate');
  const out = document.getElementById('daysPreview');
  function calc() {
    if (s.value && e.value) {
      const d = Math.round((new Date(e.value) - new Date(s.value)) / 86400000) + 1;
      out.textContent = d > 0 ? d + (d === 1 ? ' day' : ' days') : 'Check your dates';
    } else {
      out.textContent = '—';
    }
  }
  s.addEventListener('change', () => { e.min = s.value; calc(); });
  e.addEventListener('change', calc);
  calc();
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>