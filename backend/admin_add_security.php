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

$fullName = trim($data["full_name"] ?? "");
$mobile = trim($data["mobile"] ?? "");
$email = trim($data["email"] ?? "");
$password = $data["password"] ?? "";

if (
    $fullName === "" ||
    $mobile === "" ||
    $email === "" ||
    $password === ""
) {
    echo json_encode([
        "success" => false,
        "message" => "All fields are required."
    ]);

    exit;
}

if (!preg_match("/^[0-9]{10}$/", $mobile)) {
    echo json_encode([
        "success" => false,
        "message" => "Enter a valid 10-digit mobile number."
    ]);

    exit;
}

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    echo json_encode([
        "success" => false,
        "message" => "Enter a valid email address."
    ]);

    exit;
}

if (strlen($password) < 6) {
    echo json_encode([
        "success" => false,
        "message" => "Password must contain at least 6 characters."
    ]);

    exit;
}

// Check for duplicate mobile number or email
$check = $conn->prepare(
    "SELECT user_id FROM users
     WHERE mobile = ? OR email = ?
     LIMIT 1"
);

$check->bind_param("ss", $mobile, $email);
$check->execute();

$result = $check->get_result();

if ($result->num_rows > 0) {

    echo json_encode([
        "success" => false,
        "message" => "Mobile number or email already exists."
    ]);

    $check->close();
    $conn->close();
    exit;
}

$check->close();

// Securely hash the password
$passwordHash = password_hash(
    $password,
    PASSWORD_DEFAULT
);

// Create security account
$role = "security";
$status = "active";

$stmt = $conn->prepare(
    "INSERT INTO users
    (full_name, mobile, email, password_hash, role, account_status)
    VALUES (?, ?, ?, ?, ?, ?)"
);

$stmt->bind_param(
    "ssssss",
    $fullName,
    $mobile,
    $email,
    $passwordHash,
    $role,
    $status
);

if ($stmt->execute()) {

    echo json_encode([
        "success" => true,
        "message" => "Security account created successfully.",
        "user_id" => $stmt->insert_id
    ]);

} else {

    echo json_encode([
        "success" => false,
        "message" => "Unable to create security account."
    ]);
}

$stmt->close();
$conn->close();

?>