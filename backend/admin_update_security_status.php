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
$status = strtolower(trim($data["account_status"] ?? ""));

if ($userId <= 0 || !in_array($status, ["active", "inactive"])) {
    echo json_encode([
        "success" => false,
        "message" => "Invalid user ID or account status."
    ]);
    exit;
}

$stmt = $conn->prepare(
    "UPDATE users
     SET account_status = ?
     WHERE user_id = ? AND role = 'security'"
);

if (!$stmt) {
    echo json_encode([
        "success" => false,
        "message" => "Database query preparation failed."
    ]);
    exit;
}

$stmt->bind_param("si", $status, $userId);

if ($stmt->execute()) {

    if ($stmt->affected_rows > 0) {
        echo json_encode([
            "success" => true,
            "message" => "Security account status updated successfully."
        ]);
    } else {
        echo json_encode([
            "success" => false,
            "message" => "No security account was updated. Check the user ID or current status."
        ]);
    }

} else {
    echo json_encode([
        "success" => false,
        "message" => "Unable to update security account status."
    ]);
}

$stmt->close();
$conn->close();

?>