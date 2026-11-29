<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db_connect.php";

date_default_timezone_set("Asia/Kolkata");

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Invalid request method."
    ]);
    exit;
}

$data = json_decode(file_get_contents("php://input"), true);

$user_id = isset($data["user_id"]) ? intval($data["user_id"]) : 0;

if ($user_id <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "Valid user ID is required."
    ]);
    exit;
}

$sql = "SELECT
            e.employee_id,
            e.employee_name,
            e.email,
            e.mobile,
            e.department,
            e.designation,
            e.can_approve_visits,
            e.status AS employee_status,
            u.account_status,
            o.organization_name
        FROM employees e
        INNER JOIN organizations o
            ON e.organization_id = o.organization_id
        INNER JOIN users u
            ON e.user_id = u.user_id
        WHERE e.user_id = ?
          AND u.role = 'employee'
          AND u.account_status = 'active'
        LIMIT 1";

$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $user_id);
$stmt->execute();

$result = $stmt->get_result();

if ($result->num_rows === 0) {
    echo json_encode([
        "success" => false,
        "message" => "Employee details not found."
    ]);
    exit;
}

$employee = $result->fetch_assoc();

if ($employee["employee_status"] !== "active") {
    echo json_encode([
        "success" => false,
        "message" => "Employee account is inactive."
    ]);
    exit;
}

$employee_id = intval($employee["employee_id"]);
$today = date("Y-m-d");

$attendance_sql = "SELECT
                       check_in,
                       check_out,
                       attendance_status
                   FROM employee_attendance
                   WHERE employee_id = ?
                     AND attendance_date = ?
                   LIMIT 1";

$attendance_stmt = $conn->prepare($attendance_sql);
$attendance_stmt->bind_param("is", $employee_id, $today);
$attendance_stmt->execute();

$attendance_result = $attendance_stmt->get_result();

$attendance = null;

if ($attendance_result->num_rows > 0) {
    $attendance = $attendance_result->fetch_assoc();
}

echo json_encode([
    "success" => true,
    "message" => "Employee details loaded successfully.",
    "employee" => [
        "employee_id" => $employee_id,
        "employee_name" => $employee["employee_name"],
        "email" => $employee["email"],
        "mobile" => $employee["mobile"],
        "department" => $employee["department"],
        "designation" => $employee["designation"],
        "organization_name" => $employee["organization_name"],
        "can_approve_visits" => intval($employee["can_approve_visits"]),
        "employee_status" => $employee["employee_status"],
        "account_status" => $employee["account_status"]
    ],
    "attendance" => $attendance
]);

$attendance_stmt->close();
$stmt->close();
$conn->close();

?>