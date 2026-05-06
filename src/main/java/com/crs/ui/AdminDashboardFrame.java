package com.crs.ui;

import com.crs.Bootstrap;
import com.crs.model.User;

/**
 * Course Administrator dashboard.
 *
 * <p>Tabs:
 * <ul>
 *   <li>Users — add / update / deactivate Admin & Officer accounts.</li>
 *   <li>Students — manage student records.</li>
 *   <li>Courses — course catalogue + assessment components.</li>
 *   <li>Marks — record component-level marks (drives the recovery plan view).</li>
 *   <li>Audit — read the binary login/logout audit log.</li>
 * </ul>
 */
public class AdminDashboardFrame extends DashboardFrame {

    public AdminDashboardFrame(Bootstrap services, User currentUser) {
        super(services, currentUser, "CRS — Administrator Dashboard");
        tabs.addTab("Users",    new UserManagementPanel(services, currentUser));
        tabs.addTab("Students", new StudentManagementPanel(services, currentUser));
        tabs.addTab("Courses",  new CourseManagementPanel(services, currentUser));
        tabs.addTab("Marks",    new MarksPanel(services, currentUser));
        tabs.addTab("Audit",    new AuditPanel(services));
    }
}
