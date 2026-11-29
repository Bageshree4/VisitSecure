<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db_connect.php";

if ($_SERVER["REQUEST_METHOD"] !== "GET") {
    http_response_code(405);

    echo json_encode([
        "success" => false,
        "message" => "Only GET requests are allowed."
    ]);

    exit;
}

$sql = "SELECT
    e.employee_id,
    e.organization_id,
    e.employee_name,
    e.email,
    e.mobile,
    e.department,
    e.designation,
    e.can_approve_visits,
    e.status,
    o.organization_name
FROM employees e
LEFT JOIN organizations o
    ON e.organization_id = o.organization_id
ORDER BY e.employee_id DESC";

$result = $conn->query($sql);

if (!$result) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to fetch employees."
    ]);

    $conn->close();
    exit;
}

$employees = [];

while ($row = $result->fetch_assoc()) {
    $employees[] = $row;
}

echo json_encode([
    "success" => true,
    "total" => count($employees),
    "employees" => $employees
]);

$conn->close();

?>