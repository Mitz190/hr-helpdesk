package com.hrhelpdesk.controller;

import com.hrhelpdesk.dao.*;
import com.hrhelpdesk.model.LeaveRequest;
import com.hrhelpdesk.model.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

	private final UserDAO userDAO = new UserDAO();
	private final LeaveDAO leaveDAO = new LeaveDAO();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		HttpSession session = req.getSession(false);
		User sessionUser = (User) session.getAttribute("user");

		// reload so the leave balance is always current
		User user = userDAO.findById(sessionUser.getId());
		if (user == null) {
			session.invalidate();
			resp.sendRedirect(req.getContextPath() + "/login");
			return;
		}
		user.setPasswordHash(null);
		session.setAttribute("user", user);

		List<LeaveRequest> scope; // the requests the stat cards count

		switch (user.getRole()) {

		case "HR":
			scope = leaveDAO.findAll();
			req.setAttribute("allRequests", scope);
			req.setAttribute("reviewQueue", leaveDAO.findAllPending());
			break;

		case "MANAGER":
			scope = leaveDAO.findByEmployee(user.getId());
			req.setAttribute("myRequests", scope);
			req.setAttribute("reviewQueue", leaveDAO.findPendingForManager(user.getId()));
			break;

		default:
			scope = leaveDAO.findByEmployee(user.getId());
			req.setAttribute("myRequests", scope);
			break;
		}

		req.setAttribute("totalCount", scope.size());
		req.setAttribute("pendingCount", scope.stream().filter(r -> "PENDING".equals(r.getStatus())).count());
		req.setAttribute("approvedCount", scope.stream().filter(r -> "APPROVED".equals(r.getStatus())).count());
		req.setAttribute("rejectedCount", scope.stream().filter(r -> "REJECTED".equals(r.getStatus())).count());

		req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
	}
}