<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db_connect.php";

if ($_SERVER["REQUEST_METHOD"] !== "GET") {
    http_response_code(405);

    echo json_encode([
        "success" => false,
        "message" => "Only GET requests are allowed."
    ]);

    exit;
}

$sql = "SELECT organization_id,
               organization_name,
               address,
               status
        FROM organizations
        ORDER BY organization_id DESC";

$result = $conn->query($sql);

if (!$result) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to fetch organizations."
    ]);

    $conn->close();
    exit;
}

$organizations = [];

while ($row = $result->fetch_assoc()) {
    $organizations[] = $row;
}

echo json_encode([
    "success" => true,
    "total" => count($organizations),
    "organizations" => $organizations
]);

$conn->close();

?>