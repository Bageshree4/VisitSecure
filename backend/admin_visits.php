<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db_connect.php";

if ($_SERVER["REQUEST_METHOD"] !== "GET") {
    http_response_code(405);

    echo json_encode([
        "success" => false,
        "message" => "Invalid request method."
    ]);

    exit;
}

$sql = "
    SELECT
        v.visit_id,
        v.visitor_id,
        v.organization_id,
        v.employee_id,
        v.visit_purpose,
        v.visit_date,
        v.visit_time,
        v.status,
        v.created_at,

        u.full_name AS visitor_name,
        u.mobile AS visitor_mobile,
        u.email AS visitor_email,

        o.organization_name,

        e.employee_name AS host_name,
        e.department AS host_department

    FROM visits v

    INNER JOIN users u
        ON v.visitor_id = u.user_id

    INNER JOIN organizations o
        ON v.organization_id = o.organization_id

    INNER JOIN employees e
        ON v.employee_id = e.employee_id

    ORDER BY v.visit_id DESC
";

$result = $conn->query($sql);

if (!$result) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to retrieve visit requests."
    ]);

    $conn->close();
    exit;
}

$visits = [];
$pendingCount = 0;

while ($row = $result->fetch_assoc()) {

    if (strtolower($row["status"]) === "pending") {
        $pendingCount++;
    }

    $visits[] = $row;
}

echo json_encode([
    "success" => true,
    "total" => count($visits),
    "pending" => $pendingCount,
    "visits" => $visits
]);

$conn->close();

?>