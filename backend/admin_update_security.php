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
$fullName = trim($data["full_name"] ?? "");
$mobile = trim($data["mobile"] ?? "");
$email = trim($data["email"] ?? "");

if ($userId <= 0 || $fullName === "" ||
    $mobile === "" || $email === "") {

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

// Verify that this is an existing security account
$checkUser = $conn->prepare(
    "SELECT user_id FROM users
     WHERE user_id = ? AND role = 'security'
     LIMIT 1"
);

$checkUser->bind_param("i", $userId);
$checkUser->execute();

$userResult = $checkUser->get_result();

if ($userResult->num_rows === 0) {
    echo json_encode([
        "success" => false,
        "message" => "Security account not found."
    ]);

    $checkUser->close();
    $conn->close();
    exit;
}

$checkUser->close();

// Check duplicate mobile or email belonging to another account
$checkDuplicate = $conn->prepare(
    "SELECT user_id FROM users
     WHERE (mobile = ? OR email = ?)
     AND user_id != ?
     LIMIT 1"
);

$checkDuplicate->bind_param(
    "ssi",
    $mobile,
    $email,
    $userId
);

$checkDuplicate->execute();

$duplicateResult = $checkDuplicate->get_result();

if ($duplicateResult->num_rows > 0) {
    echo json_encode([
        "success" => false,
        "message" => "Mobile number or email already exists."
    ]);

    $checkDuplicate->close();
    $conn->close();
    exit;
}

$checkDuplicate->close();

// Update security staff details
$stmt = $conn->prepare(
    "UPDATE users
     SET full_name = ?, mobile = ?, email = ?
     WHERE user_id = ? AND role = 'security'"
);

$stmt->bind_param(
    "sssi",
    $fullName,
    $mobile,
    $email,
    $userId
);

if ($stmt->execute()) {

    echo json_encode([
        "success" => true,
        "message" => "Security staff details updated successfully."
    ]);

} else {

    echo json_encode([
        "success" => false,
        "message" => "Unable to update security details."
    ]);
}

$stmt->close();
$conn->close();

?>