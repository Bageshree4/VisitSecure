<?php
header("Content-Type: application/json; charset=UTF-8");

require_once "db_connect.php";

$today = date("Y-m-d");

$sql = "
    SELECT
        e.employee_id,
        e.employee_name,
        e.department,
        e.designation,
        o.organization_name,
        a.attendance_id,
        a.attendance_date,
        a.check_in,
        a.check_out,
        a.attendance_status
    FROM employees e
    LEFT JOIN organizations o
        ON e.organization_id = o.organization_id
    LEFT JOIN employee_attendance a
        ON e.employee_id = a.employee_id
        AND a.attendance_date = ?
    WHERE e.status = 'active'
    ORDER BY e.employee_name ASC
";

$stmt = $conn->prepare($sql);

if (!$stmt) {
    echo json_encode([
        "success" => false,
        "message" => "Database query preparation failed"
    ]);
    exit;
}

$stmt->bind_param("s", $today);
$stmt->execute();

$result = $stmt->get_result();

$records = [];
$totalEmployees = 0;
$present = 0;
$absent = 0;
$checkedIn = 0;

while ($row = $result->fetch_assoc()) {

    $totalEmployees++;

    $status = strtolower($row["attendance_status"] ?? "");

    if ($status === "present") {
        $present++;
    } else {
        $absent++;
    }

    if (
        !empty($row["check_in"]) &&
        empty($row["check_out"])
    ) {
        $checkedIn++;
    }

    $records[] = $row;
}

echo json_encode([
    "success" => true,
    "date" => $today,
    "total_employees" => $totalEmployees,
    "present" => $present,
    "absent" => $absent,
    "checked_in" => $checkedIn,
    "records" => $records
]);

$stmt->close();
$conn->close();
?>