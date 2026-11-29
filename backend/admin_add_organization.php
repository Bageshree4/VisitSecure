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

$name = trim($data["organization_name"] ?? "");
$address = trim($data["address"] ?? "");

if ($name === "" || $address === "") {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Organization name and address are required."
    ]);
    exit;
}

// Check for duplicate organization names.
$check = $conn->prepare(
    "SELECT organization_id
     FROM organizations
     WHERE organization_name = ?
     LIMIT 1"
);

if (!$check) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Unable to validate organization."
    ]);
    exit;
}

$check->bind_param("s", $name);
$check->execute();
$check->store_result();

if ($check->num_rows > 0) {
    $check->close();
    $conn->close();

    http_response_code(409);
    echo json_encode([
        "success" => false,
        "message" => "This organization already exists."
    ]);
    exit;
}

$check->close();

// Add the organization as active by default.
$stmt = $conn->prepare(
    "INSERT INTO organizations
     (organization_name, address, status)
     VALUES (?, ?, 'active')"
);

if (!$stmt) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Unable to add organization."
    ]);
    exit;
}

$stmt->bind_param("ss", $name, $address);

if ($stmt->execute()) {
    echo json_encode([
        "success" => true,
        "message" => "Organization added successfully.",
        "organization_id" => $conn->insert_id
    ]);
} else {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Failed to save organization."
    ]);
}

$stmt->close();
$conn->close();

?>