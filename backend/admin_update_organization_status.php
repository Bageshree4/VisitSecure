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
$status = strtolower(trim($data["status"] ?? ""));

if ($organizationId <= 0 || !in_array($status, ["active", "inactive"], true)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Valid organization ID and status are required."
    ]);
    exit;
}

$stmt = $conn->prepare(
    "UPDATE organizations
     SET status = ?
     WHERE organization_id = ?"
);

if (!$stmt) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Unable to prepare status update."
    ]);
    exit;
}

$stmt->bind_param("si", $status, $organizationId);

if ($stmt->execute()) {

    if ($stmt->affected_rows > 0) {
        echo json_encode([
            "success" => true,
            "message" => "Organization status updated successfully.",
            "status" => $status
        ]);
    } else {
        // Check whether the organization exists and already has this status.
        $check = $conn->prepare(
            "SELECT organization_id
             FROM organizations
             WHERE organization_id = ?
             LIMIT 1"
        );

        $check->bind_param("i", $organizationId);
        $check->execute();
        $check->store_result();

        if ($check->num_rows > 0) {
            echo json_encode([
                "success" => true,
                "message" => "Organization status is already updated.",
                "status" => $status
            ]);
        } else {
            http_response_code(404);
            echo json_encode([
                "success" => false,
                "message" => "Organization not found."
            ]);
        }

        $check->close();
    }

} else {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Failed to update organization status."
    ]);
}

$stmt->close();
$conn->close();

?>