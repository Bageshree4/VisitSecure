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

$organization_id = isset($_GET["organization_id"])
    ? intval($_GET["organization_id"])
    : 0;

if ($organization_id <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "Valid organization ID is required"
    ]);
    exit;
}

$sql = "SELECT employee_id, employee_name, department, designation
        FROM employees
        WHERE organization_id = ?
        AND status = 'active'
        ORDER BY employee_name ASC";

$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $organization_id);
$stmt->execute();

$result = $stmt->get_result();

$employees = [];

while ($row = $result->fetch_assoc()) {
    $employees[] = $row;
}

echo json_encode([
    "success" => true,
    "employees" => $employees
]);

$stmt->close();
$conn->close();

?>