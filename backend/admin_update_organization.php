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

$organizationId = intval($data["organization_id"] ?? 0);
$name = trim($data["organization_name"] ?? "");
$address = trim($data["address"] ?? "");

if ($organizationId <= 0 || $name === "" || $address === "") {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Organization ID, name and address are required."
    ]);
    exit;
}

// Check whether another organization has the same name.
$check = $conn->prepare(
    "SELECT organization_id
     FROM organizations
     WHERE organization_name = ?
     AND organization_id != ?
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

$check->bind_param("si", $name, $organizationId);
$check->execute();
$check->store_result();

if ($check->num_rows > 0) {
    $check->close();
    $conn->close();

    http_response_code(409);
    echo json_encode([
        "success" => false,
        "message" => "Another organization already uses this name."
    ]);
    exit;
}

$check->close();

// Update organization details.
$stmt = $conn->prepare(
    "UPDATE organizations
     SET organization_name = ?, address = ?
     WHERE organization_id = ?"
);

if (!$stmt) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Unable to prepare organization update."
    ]);
    exit;
}

$stmt->bind_param("ssi", $name, $address, $organizationId);

if ($stmt->execute()) {

    if ($stmt->affected_rows >= 0) {
        echo json_encode([
            "success" => true,
            "message" => "Organization updated successfully."
        ]);
    }

} else {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Failed to update organization."
    ]);
}

$stmt->close();
$conn->close();

?>