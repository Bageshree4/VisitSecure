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

$employeeId = (int)($data["employee_id"] ?? 0);
$status = strtolower(trim($data["status"] ?? ""));

if ($employeeId <= 0 ||
    !in_array($status, ["active", "inactive"], true)) {

    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Invalid employee ID or status."
    ]);
    exit;
}

$check = $conn->prepare(
    "SELECT employee_id FROM employees
     WHERE employee_id = ? LIMIT 1"
);

if (!$check) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Unable to check employee."
    ]);
    exit;
}

$check->bind_param("i", $employeeId);
$check->execute();
$check->store_result();

if ($check->num_rows === 0) {
    $check->close();
    $conn->close();

    http_response_code(404);
    echo json_encode([
        "success" => false,
        "message" => "Employee not found."
    ]);
    exit;
}

$check->close();

$stmt = $conn->prepare(
    "UPDATE employees SET status = ?
     WHERE employee_id = ?"
);

if (!$stmt) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Unable to prepare status update."
    ]);
    exit;
}

$stmt->bind_param("si", $status, $employeeId);

if ($stmt->execute()) {

    echo json_encode([
        "success" => true,
        "message" => "Employee status updated successfully.",
        "status" => $status
    ]);

} else {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to update employee status."
    ]);
}

$stmt->close();
$conn->close();

?>