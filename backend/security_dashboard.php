<?php

header("Content-Type: application/json; charset=UTF-8");
require_once "db_connect.php";

date_default_timezone_set("Asia/Kolkata");

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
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
        "message" => "Valid security user ID is required."
    ]);
    exit;
}

// Verify active security account
$stmt = $conn->prepare("
    SELECT user_id
    FROM users
    WHERE user_id = ?
    AND role = 'security'
    AND account_status = 'active'
");

$stmt->bind_param("i", $user_id);
$stmt->execute();

$security = $stmt->get_result()->fetch_assoc();
$stmt->close();

if (!$security) {
    echo json_encode([
        "success" => false,
        "message" => "Active security account not found."
    ]);
    exit;
}

// Count registered visitors
$result = $conn->query("
    SELECT COUNT(*) AS total_visitors
    FROM users
    WHERE role = 'visitor'
    AND account_status = 'active'
");

$total_visitors = (int) $result->fetch_assoc()["total_visitors"];

// Count visitors currently inside
$result = $conn->query("
    SELECT COUNT(*) AS inside_visitors
    FROM visits
    WHERE check_in_at IS NOT NULL
    AND check_out_at IS NULL
");

$inside_visitors = (int) $result->fetch_assoc()["inside_visitors"];

echo json_encode([
    "success" => true,
    "total_visitors" => $total_visitors,
    "inside_visitors" => $inside_visitors
]);

$conn->close();

?>