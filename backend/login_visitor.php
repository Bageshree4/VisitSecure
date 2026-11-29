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
        "message" => "Invalid JSON data."
    ]);
    exit;
}

$identity = trim($data["identity"] ?? "");
$password = $data["password"] ?? "";
$requestedRole = strtolower(trim($data["role"] ?? ""));

$allowedRoles = ["visitor", "admin", "employee", "security"];

if ($identity === "" || $password === "" || $requestedRole === "") {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "All login fields are required."
    ]);
    exit;
}

if (!in_array($requestedRole, $allowedRoles, true)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Invalid account role."
    ]);
    exit;
}

$stmt = $conn->prepare(
    "SELECT user_id, full_name, mobile, email,
            password_hash, role, account_status
     FROM users
     WHERE mobile = ? OR email = ?
     LIMIT 1"
);

if (!$stmt) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Unable to process login."
    ]);
    exit;
}

$stmt->bind_param("ss", $identity, $identity);
$stmt->execute();

$stmt->bind_result(
    $userId,
    $fullName,
    $mobile,
    $email,
    $passwordHash,
    $role,
    $accountStatus
);

if (!$stmt->fetch()) {
    $stmt->close();
    $conn->close();

    http_response_code(401);
    echo json_encode([
        "success" => false,
        "message" => "Invalid mobile/email or password."
    ]);
    exit;
}

$stmt->close();

if ($accountStatus !== "active") {
    $conn->close();

    http_response_code(403);
    echo json_encode([
        "success" => false,
        "message" => "Your account is not active."
    ]);
    exit;
}

if (!password_verify($password, $passwordHash)) {
    $conn->close();

    http_response_code(401);
    echo json_encode([
        "success" => false,
        "message" => "Invalid mobile/email or password."
    ]);
    exit;
}

// Verify that the account matches the selected login role
if ($role !== $requestedRole) {
    $conn->close();

    http_response_code(403);
    echo json_encode([
        "success" => false,
        "message" => "This account cannot access this login."
    ]);
    exit;
}

echo json_encode([
    "success" => true,
    "message" => "Login successful.",
    "user" => [
        "user_id" => $userId,
        "full_name" => $fullName,
        "mobile" => $mobile,
        "email" => $email,
        "role" => $role
    ]
]);

$conn->close();

?>