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

$user_id = isset($data["user_id"]) ? intval($data["user_id"]) : 0;

if ($user_id <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "Valid visitor ID is required."
    ]);
    exit;
}

// Verify visitor account
$check = $conn->prepare(
    "SELECT user_id FROM users
     WHERE user_id = ?
     AND role = 'visitor'
     AND account_status = 'active'"
);

$check->bind_param("i", $user_id);
$check->execute();

$result = $check->get_result();

if ($result->num_rows === 0) {
    echo json_encode([
        "success" => false,
        "message" => "Visitor account not found or inactive."
    ]);
    exit;
}

$check->close();

// Fetch visitor notifications
$stmt = $conn->prepare(
    "SELECT notification_id, title, message,
            notification_type, is_read, created_at
     FROM notifications
     WHERE user_id = ?
     ORDER BY created_at DESC"
);

$stmt->bind_param("i", $user_id);
$stmt->execute();

$result = $stmt->get_result();

$notifications = [];

while ($row = $result->fetch_assoc()) {
    $notifications[] = $row;
}

echo json_encode([
    "success" => true,
    "total" => count($notifications),
    "notifications" => $notifications
]);

$stmt->close();
$conn->close();

?>