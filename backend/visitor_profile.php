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
        "message" => "Valid visitor ID is required."
    ]);
    exit;
}

$stmt = $conn->prepare("
    SELECT user_id, full_name, email, mobile, account_status
    FROM users
    WHERE user_id = ?
      AND role = 'visitor'
    LIMIT 1
");

$stmt->bind_param("i", $userId);
$stmt->execute();

$result = $stmt->get_result();
$visitor = $result->fetch_assoc();

$stmt->close();

if (!$visitor) {
    echo json_encode([
        "success" => false,
        "message" => "Visitor account not found."
    ]);
    exit;
}

echo json_encode([
    "success" => true,
    "visitor" => $visitor
]);

$conn->close();
?>