<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db_connect.php";

// Accept only POST requests
if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);

    echo json_encode([
        "success" => false,
        "message" => "Only POST requests are allowed."
    ]);
    exit;
}

// Read JSON data sent by Android
$data = json_decode(file_get_contents("php://input"), true);

if (!is_array($data)) {
    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid JSON data."
    ]);
    exit;
}

// Receive registration details
$name = trim($data["full_name"] ?? "");
$mobile = trim($data["mobile"] ?? "");
$email = trim($data["email"] ?? "");
$password = $data["password"] ?? "";

// Validate empty fields
if ($name === "" || $mobile === "" ||
    $email === "" || $password === "") {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "All fields are required."
    ]);
    exit;
}

// Validate mobile number
if (!preg_match("/^[6-9][0-9]{9}$/", $mobile)) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Enter a valid 10-digit mobile number."
    ]);
    exit;
}

// Validate email
if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Enter a valid email address."
    ]);
    exit;
}

// Validate password
if (strlen($password) < 8) {

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Password must contain at least 8 characters."
    ]);
    exit;
}

// Hash password before database storage
$passwordHash = password_hash($password, PASSWORD_DEFAULT);

// Check whether mobile or email already exists
$check = $conn->prepare(
    "SELECT user_id FROM users WHERE mobile = ? OR email = ?"
);

$check->bind_param("ss", $mobile, $email);
$check->execute();
$check->store_result();

if ($check->num_rows > 0) {

    $check->close();

    http_response_code(409);

    echo json_encode([
        "success" => false,
        "message" => "Mobile number or email already registered."
    ]);
    exit;
}

$check->close();

// Insert visitor account
$stmt = $conn->prepare(
    "INSERT INTO users
    (full_name, mobile, email, password_hash, role)
    VALUES (?, ?, ?, ?, 'visitor')"
);

$stmt->bind_param(
    "ssss",
    $name,
    $mobile,
    $email,
    $passwordHash
);

if ($stmt->execute()) {

    http_response_code(201);

    echo json_encode([
        "success" => true,
        "message" => "Visitor account created successfully.",
        "user_id" => $stmt->insert_id
    ]);

} else {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to create visitor account."
    ]);
}

$stmt->close();
$conn->close();

?>