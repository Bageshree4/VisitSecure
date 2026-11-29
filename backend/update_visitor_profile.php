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

if (!is_array($data)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Invalid request data."
    ]);
    exit;
}

$userId = intval($data["user_id"] ?? 0);
$name = trim($data["full_name"] ?? "");
$email = trim($data["email"] ?? "");
$mobile = trim($data["mobile"] ?? "");

if ($userId <= 0 || $name === "" ||
    !filter_var($email, FILTER_VALIDATE_EMAIL) ||
    !preg_match('/^[0-9]{10}$/', $mobile)) {

    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Please enter valid name, email and 10-digit mobile number."
    ]);
    exit;
}

try {

    $stmt = $conn->prepare("
        SELECT user_id
        FROM users
        WHERE user_id = ?
          AND role = 'visitor'
          AND account_status = 'active'
        LIMIT 1
    ");

    $stmt->bind_param("i", $userId);
    $stmt->execute();
    $visitor = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    if (!$visitor) {
        throw new Exception("Active visitor account not found.");
    }

    $stmt = $conn->prepare("
        SELECT user_id
        FROM users
        WHERE (email = ? OR mobile = ?)
          AND user_id != ?
        LIMIT 1
    ");

    $stmt->bind_param("ssi", $email, $mobile, $userId);
    $stmt->execute();
    $duplicate = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    if ($duplicate) {
        throw new Exception("Email or mobile number is already registered.");
    }

    $stmt = $conn->prepare("
        UPDATE users
        SET full_name = ?, email = ?, mobile = ?
        WHERE user_id = ?
          AND role = 'visitor'
          AND account_status = 'active'
    ");

    $stmt->bind_param("sssi", $name, $email, $mobile, $userId);
    $stmt->execute();
    $stmt->close();

    echo json_encode([
        "success" => true,
        "message" => "Visitor profile updated successfully."
    ]);

} catch (Throwable $e) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => $e->getMessage()
    ]);
}

$conn->close();
?>