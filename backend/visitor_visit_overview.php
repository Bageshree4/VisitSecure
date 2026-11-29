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
$userId = isset($data["user_id"]) ? intval($data["user_id"]) : 0;

if ($userId <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "Valid visitor ID is required."
    ]);
    exit;
}

// Verify active visitor account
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

// Count pending visits
$stmt = $conn->prepare("
    SELECT COUNT(*) AS total
    FROM visits
    WHERE visitor_id = ?
    AND status = 'pending'
");
$stmt->bind_param("i", $userId);
$stmt->execute();
$pending = (int)$stmt->get_result()->fetch_assoc()["total"];
$stmt->close();

// Count approved visits that are not yet completed
$stmt = $conn->prepare("
    SELECT COUNT(*) AS total
    FROM visits
    WHERE visitor_id = ?
    AND status = 'approved'
    AND check_out_at IS NULL
");
$stmt->bind_param("i", $userId);
$stmt->execute();
$approved = (int)$stmt->get_result()->fetch_assoc()["total"];
$stmt->close();

// Count completed visits
$stmt = $conn->prepare("
    SELECT COUNT(*) AS total
    FROM visits
    WHERE visitor_id = ?
    AND check_out_at IS NOT NULL
");
$stmt->bind_param("i", $userId);
$stmt->execute();
$completed = (int)$stmt->get_result()->fetch_assoc()["total"];
$stmt->close();

echo json_encode([
    "success" => true,
    "overview" => [
        "pending" => $pending,
        "approved" => $approved,
        "completed" => $completed
    ]
]);

$conn->close();

?>