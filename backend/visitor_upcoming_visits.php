<?php

header("Content-Type: application/json; charset=UTF-8");
require_once "db_connect.php";

date_default_timezone_set("Asia/Kolkata");

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Only POST requests are allowed."
    ]);
    exit;
}

$data = json_decode(file_get_contents("php://input"), true);
$userId = isset($data["user_id"]) ? intval($data["user_id"]) : 0;

if ($userId <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "Valid visitor ID is required."
    ]);
    exit;
}

// Verify visitor account
$stmt = $conn->prepare("
    SELECT user_id
    FROM users
    WHERE user_id = ?
    AND role = 'visitor'
    AND account_status = 'active'
");

$stmt->bind_param("i", $userId);
$stmt->execute();
$visitor = $stmt->get_result()->fetch_assoc();
$stmt->close();

if (!$visitor) {
    echo json_encode([
        "success" => false,
        "message" => "Active visitor account not found."
    ]);
    exit;
}

// Fetch upcoming visits
$stmt = $conn->prepare("
    SELECT
        v.visit_id,
        o.organization_name,
        e.employee_name AS host_name,
        v.visit_purpose,
        v.visit_date,
        v.visit_time,
        v.status AS visit_status
    FROM visits v
    LEFT JOIN organizations o
        ON v.organization_id = o.organization_id
    LEFT JOIN employees e
        ON v.employee_id = e.employee_id
    WHERE v.visitor_id = ?
    AND v.visit_date >= CURDATE()
    AND v.status IN ('pending', 'approved')
    AND v.check_out_at IS NULL
    ORDER BY v.visit_date ASC, v.visit_time ASC
");

$stmt->bind_param("i", $userId);
$stmt->execute();

$result = $stmt->get_result();
$visits = [];

while ($row = $result->fetch_assoc()) {
    $visits[] = [
        "visit_id" => (int)$row["visit_id"],
        "organization_name" => $row["organization_name"] ?? "Not available",
        "host_name" => $row["host_name"] ?? "Not available",
        "visit_purpose" => $row["visit_purpose"],
        "visit_date" => $row["visit_date"],
        "visit_time" => $row["visit_time"],
        "status" => $row["visit_status"]
    ];
}

$stmt->close();

echo json_encode([
    "success" => true,
    "total" => count($visits),
    "visits" => $visits
]);

$conn->close();

?>
