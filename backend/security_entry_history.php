<?php

header("Content-Type: application/json; charset=UTF-8");
require_once "db_connect.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    echo json_encode([
        "success" => false,
        "message" => "Invalid request method."
    ]);
    exit;
}

$data = json_decode(file_get_contents("php://input"), true);

$user_id = isset($data["user_id"]) ? intval($data["user_id"]) : 0;

if ($user_id <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "Valid security user ID is required."
    ]);
    exit;
}

// Verify security account
$stmt = $conn->prepare("
    SELECT user_id
    FROM users
    WHERE user_id = ?
    AND role = 'security'
    AND account_status = 'active'
");

$stmt->bind_param("i", $user_id);
$stmt->execute();

$security = $stmt->get_result()->fetch_assoc();
$stmt->close();

if (!$security) {
    echo json_encode([
        "success" => false,
        "message" => "Active security account not found."
    ]);
    exit;
}

// Fetch visitor entry and exit history
$sql = "
    SELECT
        v.visit_id,
        visitor.full_name AS visitor_name,
        o.organization_name,
        e.employee_name AS host_name,
        v.visit_purpose,
        v.visit_date,
        v.visit_time,
        v.check_in_at,
        v.check_out_at,
        CASE
            WHEN v.check_out_at IS NULL THEN 'Currently Inside'
            ELSE 'Checked Out'
        END AS entry_status
    FROM visits v
    INNER JOIN users visitor
        ON v.visitor_id = visitor.user_id
    LEFT JOIN organizations o
        ON v.organization_id = o.organization_id
    LEFT JOIN employees e
        ON v.employee_id = e.employee_id
    WHERE v.check_in_at IS NOT NULL
    ORDER BY v.check_in_at DESC
";

$result = $conn->query($sql);

if (!$result) {
    echo json_encode([
        "success" => false,
        "message" => "Unable to load entry history."
    ]);
    exit;
}

$records = [];

while ($row = $result->fetch_assoc()) {
    $records[] = $row;
}

echo json_encode([
    "success" => true,
    "total" => count($records),
    "records" => $records
]);

$conn->close();

?>