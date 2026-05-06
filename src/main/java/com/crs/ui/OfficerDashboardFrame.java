package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.model.User;

/**
 * Academic Officer dashboard.
 *
 * <p>Tabs:
 * <ul>
 *   <li>Eligibility — list ineligible students, view CGPA + failed-courses report.</li>
 *   <li>Enrolment — enrol a student in a course (applies the retrieval policy).</li>
 *   <li>Recovery Plan — manage recommendations and milestones for a recovering student.</li>
 *   <li>Reports — generate per-semester academic performance PDFs.</li>
 * </ul>
 */
public class OfficerDashboardFrame extends DashboardFrame {

    public OfficerDashboardFrame(Bootstrap services, User currentUser) {
        super(services, currentUser, "CRS — Academic Officer Dashboard");
        tabs.addTab("Eligibility",    new EligibilityPanel(services));
        tabs.addTab("Enrolment",      new EnrolmentPanel(services, currentUser));
        tabs.addTab("Recovery Plan",  new RecoveryPlanPanel(services, currentUser));
        tabs.addTab("Reports",        new ReportPanel(services));
    }
}
