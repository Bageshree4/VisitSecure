package com.visitsecure.app;

public class ApiConfig {

    // Base URL of VisitSecure PHP backend
    public static final String BASE_URL =
            "http://192.168.1.9/visitsecure_api/";

    // Shared login API for all four roles
    public static final String LOGIN_URL =
            BASE_URL + "login_visitor.php";
    public static final String EMPLOYEE_DASHBOARD_URL =
            BASE_URL + "employee_dashboard.php";
    public static final String UPDATE_EMPLOYEE_PROFILE_URL =
            BASE_URL + "update_employee_profile.php";
    public static final String EMPLOYEE_ATTENDANCE_URL =
            BASE_URL + "employee_attendance.php";

    public static final String EMPLOYEE_ATTENDANCE_HISTORY_URL =
            BASE_URL + "employee_attendance_history.php";
    public static final String EMPLOYEE_NOTIFICATIONS_URL =
            BASE_URL + "employee_notifications.php";

    public static final String SECURITY_DASHBOARD_URL =
            BASE_URL + "security_dashboard.php";
    public static final String SECURITY_ENTRY_HISTORY_URL =
            BASE_URL + "security_entry_history.php";
    public static final String SECURITY_SCAN_VISIT_URL =
            BASE_URL + "security_scan_visit.php";

    public static final String EMPLOYEE_VISIT_REQUESTS_URL =
            BASE_URL + "employee_visit_requests.php";

    public static final String EMPLOYEE_UPDATE_VISIT_STATUS_URL =
            BASE_URL + "employee_update_visit_status.php";

    public static final String VISITOR_NOTIFICATIONS_URL =
            BASE_URL + "visitor_notifications.php";

    public static final String VISITOR_PROFILE_URL =
            BASE_URL + "visitor_profile.php";

    public static final String UPDATE_VISITOR_PROFILE_URL =
            BASE_URL + "update_visitor_profile.php";

    public static final String VISITOR_VISIT_HISTORY_URL =
            BASE_URL + "visitor_visit_history.php";

    public static final String VISITOR_UPCOMING_VISITS_URL =
            BASE_URL + "visitor_upcoming_visits.php";

    public static final String VISITOR_VISIT_OVERVIEW_URL =
            BASE_URL + "visitor_visit_overview.php";

    public static final String VISITOR_RECENT_ACTIVITY_URL =
            BASE_URL + "visitor_recent_activity.php";

    public static final String VISITOR_QR_PASSES_URL =
            BASE_URL + "visitor_qr_passes.php";


    // Visitor registration API
    public static final String REGISTER_URL =
            BASE_URL + "register_visitor.php";

    // Organization and employee APIs
    public static final String ORGANIZATION_URL =
            BASE_URL + "get_organization.php";

    public static final String EMPLOYEES_URL =
            BASE_URL + "get_employees.php";

    // Admin: Fetch all organizations
    public static final String ADMIN_ORGANIZATIONS_URL =
            BASE_URL + "admin_organizations.php";

    // Admin: Add organization
    public static final String ADMIN_ADD_ORGANIZATION_URL =
            BASE_URL + "admin_add_organization.php";

    // Admin: Update organization
    public static final String ADMIN_UPDATE_ORGANIZATION_URL =
            BASE_URL + "admin_update_organization.php";

    // Admin: Activate or deactivate organization
    public static final String ADMIN_UPDATE_ORGANIZATION_STATUS_URL =
            BASE_URL + "admin_update_organization_status.php";

    // Admin: Employee APIs
    public static final String ADMIN_EMPLOYEES_URL =
            BASE_URL + "admin_employees.php";

    public static final String ADMIN_ADD_EMPLOYEE_URL =
            BASE_URL + "admin_add_employee.php";

    public static final String ADMIN_UPDATE_EMPLOYEE_URL =
            BASE_URL + "admin_update_employee.php";

    public static final String ADMIN_UPDATE_EMPLOYEE_STATUS_URL =
            BASE_URL + "admin_update_employee_status.php";

    // Admin: Security APIs
    public static final String ADMIN_SECURITY_URL =
            BASE_URL + "admin_security.php";

    public static final String ADMIN_ADD_SECURITY_URL =
            BASE_URL + "admin_add_security.php";

    public static final String ADMIN_UPDATE_SECURITY_URL =
            BASE_URL + "admin_update_security.php";

    public static final String ADMIN_UPDATE_SECURITY_STATUS_URL =
            BASE_URL + "admin_update_security_status.php";

    // Admin: Visitor and visit APIs
    public static final String ADMIN_VISITORS_URL =
            BASE_URL + "admin_visitors.php";

    public static final String ADMIN_VISITS_URL =
            BASE_URL + "admin_visits.php";

    // Admin: Recent Activity
    public static final String ADMIN_RECENT_ACTIVITY_URL =
            BASE_URL + "admin_recent_activity.php";
    public static final String ADMIN_ATTENDANCE_URL =
            BASE_URL + "admin_attendance.php";

    // Visitor: Submit visit request
    public static final String SUBMIT_VISIT_URL =
            BASE_URL + "submit_visit.php";
}