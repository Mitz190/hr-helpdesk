package com.hrhelpdesk.controller;

import com.hrhelpdesk.dao.LeaveDAO;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import com.hrhelpdesk.dao.UserDAO;
import com.hrhelpdesk.model.LeaveRequest;
import com.hrhelpdesk.model.User;
import com.hrhelpdesk.util.Flash;
import com.hrhelpdesk.util.Strings;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@WebServlet("/leave/apply")
public class LeaveApplyServlet extends HttpServlet {

	private static final Set<String> TYPES = new HashSet<>(Arrays.asList("ANNUAL", "SICK", "CASUAL"));
	private static final int MAX_DAYS = 30;

	private final LeaveDAO leaveDAO = new LeaveDAO();
	private final UserDAO userDAO = new UserDAO();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		User user = (User) req.getSession(false).getAttribute("user");
		if ("HR".equals(user.getRole())) {
			resp.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		}
		showForm(req, resp);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		HttpSession session = req.getSession(false);
		User sessionUser = (User) session.getAttribute("user");
		if ("HR".equals(sessionUser.getRole())) {
			resp.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		}

		String type = Strings.clean(req.getParameter("leaveType"));
		String reason = Strings.clean(req.getParameter("reason"));
		List<String> errors = new ArrayList<>();

		LocalDate start = null, end = null;
		try {
			start = LocalDate.parse(Strings.clean(req.getParameter("startDate")));
			end = LocalDate.parse(Strings.clean(req.getParameter("endDate")));
		} catch (DateTimeParseException e) {
			errors.add("Please choose valid start and end dates.");
		}

		if (!TYPES.contains(type))
			errors.add("Please select a valid leave type.");
		if (reason.isEmpty() || reason.length() > 255)
			errors.add("A reason is required (max 255 characters).");

		int days = 0;
		if (start != null) {
			if (start.isBefore(LocalDate.now()))
				errors.add("Start date cannot be in the past.");
			if (end.isBefore(start)) {
				errors.add("End date cannot be before the start date.");
			} else {
				days = (int) ChronoUnit.DAYS.between(start, end) + 1;
				if (days > MAX_DAYS)
					errors.add("A single request cannot exceed " + MAX_DAYS + " days.");
			}
		}

		User user = userDAO.findById(sessionUser.getId());
		if (user == null) {
			session.invalidate();
			resp.sendRedirect(req.getContextPath() + "/login");
			return;
		}

		if (errors.isEmpty() && "ANNUAL".equals(type) && days > user.getLeaveBalance()) {
			errors.add("You requested " + days + " days but only have " + user.getLeaveBalance()
					+ " days of annual leave left.");
		}

		if (!errors.isEmpty()) {
			req.setAttribute("errors", errors);
			showForm(req, resp);
			return;
		}

		LeaveRequest lr = new LeaveRequest();
		lr.setEmployeeId(user.getId());
		lr.setEmployeeName(user.getFullName());
		lr.setEmployeeManagerId(user.getManagerId());
		lr.setLeaveType(type);
		lr.setStartDate(start);
		lr.setEndDate(end);
		lr.setDays(days);
		lr.setReason(reason);
		leaveDAO.create(lr);

		Flash.success(session, "Leave request submitted (" + days + (days == 1 ? " day" : " days") + ").");
		resp.sendRedirect(req.getContextPath() + "/dashboard");
	}

	private void showForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		req.setAttribute("today", LocalDate.now().toString());
		req.getRequestDispatcher("/WEB-INF/views/leave-form.jsp").forward(req, resp);
	}
}