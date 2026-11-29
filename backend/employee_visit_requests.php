<?php

header("Content-Type: application/json; charset=UTF-8");
require_once "db_connect.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Only POST requests are allowed."
    ]);
    exit;
}

$data = json_decode(file_get_contents("php://input"), true);
$userId = intval($data["user_id"] ?? 0);

if ($userId <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "Invalid employee information."
    ]);
    exit;
}

// Verify employee approval permission
$stmt = $conn->prepare(
    "SELECT employee_id
     FROM employees
     WHERE user_id = ?
       AND status = 'active'
       AND can_approve_visits = 1
     LIMIT 1"
);

$stmt->bind_param("i", $userId);
$stmt->execute();
$stmt->bind_result($employeeId);

if (!$stmt->fetch()) {
    $stmt->close();
    echo json_encode([
        "success" => false,
        "message" => "You are not authorized to manage visitor requests."
    ]);
    $conn->close();
    exit;
}

$stmt->close();

// Fetch pending requests assigned to this employee
$stmt = $conn->prepare(
    "SELECT
        v.visit_id,
        visitor.full_name AS visitor_name,
        visitor.mobile AS visitor_mobile,
        v.visit_purpose,
        v.visit_date,
        v.visit_time,
        v.status,
        o.organization_name
     FROM visits v
     INNER JOIN users visitor
        ON visitor.user_id = v.visitor_id
     INNER JOIN organizations o
        ON o.organization_id = v.organization_id
     WHERE v.employee_id = ?
       AND v.status = 'pending'
     ORDER BY v.created_at DESC"
);

if (!$stmt) {
    echo json_encode([
        "success" => false,
        "message" => "Unable to fetch visitor requests."
    ]);
    $conn->close();
    exit;
}

$stmt->bind_param("i", $employeeId);
$stmt->execute();

$result = $stmt->get_result();
$requests = [];

while ($row = $result->fetch_assoc()) {
    $requests[] = $row;
}

echo json_encode([
    "success" => true,
    "total" => count($requests),
    "requests" => $requests
]);

$stmt->close();
$conn->close();

?>