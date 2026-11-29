<?php

header("Content-Type: application/json");

require_once "db_connect.php";

if ($_SERVER["REQUEST_METHOD"] != "GET") {
    echo json_encode([
        "success" => false,
        "message" => "Only GET requests are allowed"
    ]);
    exit;
}

$sql = "SELECT organization_id, organization_name
        FROM organizations
        WHERE status = 'active'
        ORDER BY organization_name ASC";

$result = $conn->query($sql);

$organizations = [];

if ($result) {
    while ($row = $result->fetch_assoc()) {
        $organizations[] = $row;
    }

    echo json_encode([
        "success" => true,
        "organizations" => $organizations
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Unable to fetch organizations"
    ]);
}

$conn->close();
?>