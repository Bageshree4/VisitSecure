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

$sql = "SELECT
            user_id,
            full_name,
            mobile,
            email,
            account_status,
            created_at
        FROM users
        WHERE role = 'visitor'
        ORDER BY user_id DESC";

$result = $conn->query($sql);

if (!$result) {
    echo json_encode([
        "success" => false,
        "message" => "Unable to retrieve visitors."
    ]);

    $conn->close();
    exit;
}

$visitors = [];

while ($row = $result->fetch_assoc()) {
    $visitors[] = $row;
}

echo json_encode([
    "success" => true,
    "total" => count($visitors),
    "visitors" => $visitors
]);

$conn->close();

?>