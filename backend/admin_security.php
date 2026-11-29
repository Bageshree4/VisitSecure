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
            role,
            account_status,
            created_at
        FROM users
        WHERE role = 'security'
        ORDER BY user_id DESC";

$result = $conn->query($sql);

if (!$result) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to fetch security staff."
    ]);

    $conn->close();
    exit;
}

$securityStaff = [];

while ($row = $result->fetch_assoc()) {
    $securityStaff[] = $row;
}

echo json_encode([
    "success" => true,
    "total" => count($securityStaff),
    "security_staff" => $securityStaff
]);

$conn->close();

?>