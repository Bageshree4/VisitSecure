<?php
header("Content-Type: application/json");
require_once "db_connect.php";

date_default_timezone_set("Asia/Kolkata");

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    echo json_encode([
        "success" => false,
        "message" => "Invalid request method."
    ]);
    exit;
}

$data = json_decode(file_get_contents("php://input"), true);

$user_id = isset($data["user_id"]) ? intval($data["user_id"]) : 0;
$action = isset($data["action"]) ? $data["action"] : "";

if ($user_id <= 0 || !in_array($action, ["check_in", "check_out"])) {
    echo json_encode([
        "success" => false,
        "message" => "Invalid employee or attendance action."
    ]);
    exit;
}

// Find the active employee linked to this user.
$sql = "SELECT e.employee_id
        FROM employees e
        INNER JOIN users u ON e.user_id = u.user_id
        WHERE e.user_id = ?
        AND e.status = 'active'
        AND u.account_status = 'active'
        AND u.role = 'employee'
        LIMIT 1";

$stmt = $conn->prepare($sql);
$stmt->bind_param("i", $user_id);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows === 0) {
    echo json_encode([
        "success" => false,
        "message" => "Active employee account not found."
    ]);
    exit;
}

$employee = $result->fetch_assoc();
$employee_id = intval($employee["employee_id"]);

$today = date("Y-m-d");
$current_time = date("H:i:s");

// Check-in
if ($action === "check_in") {

    $check = $conn->prepare(
        "SELECT attendance_id FROM employee_attendance
         WHERE employee_id = ? AND attendance_date = ?"
    );
    $check->bind_param("is", $employee_id, $today);
    $check->execute();
    $existing = $check->get_result();

    if ($existing->num_rows > 0) {
        echo json_encode([
            "success" => false,
            "message" => "Attendance is already marked today."
        ]);
        exit;
    }

    $insert = $conn->prepare(
        "INSERT INTO employee_attendance
         (employee_id, attendance_date, check_in, attendance_status)
         VALUES (?, ?, ?, 'present')"
    );
    $insert->bind_param("iss", $employee_id, $today, $current_time);

    if ($insert->execute()) {
        echo json_encode([
            "success" => true,
            "message" => "Check-in successful.",
            "check_in" => $current_time,
            "check_out" => null,
            "attendance_status" => "present"
        ]);
    } else {
        echo json_encode([
            "success" => false,
            "message" => "Unable to mark check-in."
        ]);
    }

    $insert->close();
    $check->close();
}

// Check-out
if ($action === "check_out") {

    $check = $conn->prepare(
        "SELECT attendance_id, check_out
         FROM employee_attendance
         WHERE employee_id = ? AND attendance_date = ?"
    );
    $check->bind_param("is", $employee_id, $today);
    $check->execute();
    $existing = $check->get_result();

    if ($existing->num_rows === 0) {
        echo json_encode([
            "success" => false,
            "message" => "Please check in before checking out."
        ]);
        exit;
    }

    $record = $existing->fetch_assoc();

    if (!empty($record["check_out"])) {
        echo json_encode([
            "success" => false,
            "message" => "You have already checked out today."
        ]);
        exit;
    }

    $update = $conn->prepare(
        "UPDATE employee_attendance
         SET check_out = ?
         WHERE attendance_id = ?"
    );
    $update->bind_param(
        "si",
        $current_time,
        $record["attendance_id"]
    );

    if ($update->execute()) {
        echo json_encode([
            "success" => true,
            "message" => "Check-out successful.",
            "check_in" => null,
            "check_out" => $current_time,
            "attendance_status" => "present"
        ]);
    } else {
        echo json_encode([
            "success" => false,
            "message" => "Unable to mark check-out."
        ]);
    }

    $update->close();
    $check->close();
}

$stmt->close();
$conn->close();
?>