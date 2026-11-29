<?php

header("Content-Type: application/json");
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
        "message" => "Invalid employee information."
    ]);
    exit;
}

$sql = "
    SELECT
        ea.attendance_id,
        ea.attendance_date,
        ea.check_in,
        ea.check_out,
        ea.attendance_status
    FROM employee_attendance ea
    INNER JOIN employees e
        ON ea.employee_id = e.employee_id
    INNER JOIN users u
        ON e.user_id = u.user_id
    WHERE
        e.user_id = ?
        AND e.status = 'active'
        AND u.role = 'employee'
        AND u.account_status = 'active'
    ORDER BY ea.attendance_date DESC
";

$stmt = $conn->prepare($sql);

if (!$stmt) {
    echo json_encode([
        "success" => false,
        "message" => "Unable to prepare attendance query."
    ]);
    exit;
}

$stmt->bind_param("i", $user_id);
$stmt->execute();

$result = $stmt->get_result();

$records = [];

while ($row = $result->fetch_assoc()) {
    $records[] = $row;
}

echo json_encode([
    "success" => true,
    "total" => count($records),
    "records" => $records
]);

$stmt->close();
$conn->close();

?>