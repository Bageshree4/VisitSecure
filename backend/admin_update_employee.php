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

// Receive employee details
$employeeId = (int)($data["employee_id"] ?? 0);
$organizationId = (int)($data["organization_id"] ?? 0);
$name = trim($data["employee_name"] ?? "");
$email = trim($data["email"] ?? "");
$mobile = trim($data["mobile"] ?? "");
$department = trim($data["department"] ?? "");
$designation = trim($data["designation"] ?? "");
$canApprove = (int)($data["can_approve_visits"] ?? 0);

// Validate required fields
if ($employeeId <= 0 || $organizationId <= 0 || $name === "") {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Employee ID, organization and employee name are required."
    ]);
    exit;
}

if ($email === "" && $mobile === "") {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Email or mobile number is required for employee login."
    ]);
    exit;
}

if ($email !== "" && !filter_var($email, FILTER_VALIDATE_EMAIL)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Invalid email address."
    ]);
    exit;
}

if ($mobile !== "" && !preg_match('/^[0-9]{10}$/', $mobile)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Mobile number must contain 10 digits."
    ]);
    exit;
}

if (!in_array($canApprove, [0, 1], true)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Invalid approval permission."
    ]);
    exit;
}

$conn->begin_transaction();

try {

    // Find employee and linked login account
    $stmt = $conn->prepare(
        "SELECT user_id
         FROM employees
         WHERE employee_id = ?
         LIMIT 1
         FOR UPDATE"
    );

    $stmt->bind_param("i", $employeeId);
    $stmt->execute();
    $stmt->bind_result($userId);

    if (!$stmt->fetch()) {
        $stmt->close();
        throw new Exception("Employee not found.");
    }

    $stmt->close();

    if ($userId === null || (int)$userId <= 0) {
        throw new Exception(
            "This employee does not have a linked login account."
        );
    }

    $userId = (int)$userId;

    // Verify selected organization is active
    $stmt = $conn->prepare(
        "SELECT organization_id
         FROM organizations
         WHERE organization_id = ?
           AND status = 'active'
         LIMIT 1"
    );

    $stmt->bind_param("i", $organizationId);
    $stmt->execute();
    $stmt->store_result();

    if ($stmt->num_rows === 0) {
        $stmt->close();
        throw new Exception("Selected organization is not active.");
    }

    $stmt->close();

    // Check duplicate login email/mobile
    $stmt = $conn->prepare(
        "SELECT user_id
         FROM users
         WHERE user_id <> ?
           AND (
                (email = ? AND ? <> '')
                OR
                (mobile = ? AND ? <> '')
           )
         LIMIT 1"
    );

    $stmt->bind_param(
        "issss",
        $userId,
        $email,
        $email,
        $mobile,
        $mobile
    );

    $stmt->execute();
    $stmt->store_result();

    if ($stmt->num_rows > 0) {
        $stmt->close();
        throw new Exception(
            "Email or mobile already belongs to another account."
        );
    }

    $stmt->close();

    // Check duplicate employee profile email/mobile
    $stmt = $conn->prepare(
        "SELECT employee_id
         FROM employees
         WHERE employee_id <> ?
           AND (
                (email = ? AND ? <> '')
                OR
                (mobile = ? AND ? <> '')
           )
         LIMIT 1"
    );

    $stmt->bind_param(
        "issss",
        $employeeId,
        $email,
        $email,
        $mobile,
        $mobile
    );

    $stmt->execute();
    $stmt->store_result();

    if ($stmt->num_rows > 0) {
        $stmt->close();
        throw new Exception(
            "Email or mobile already belongs to another employee."
        );
    }

    $stmt->close();

    // Update linked login account
    // Existing password and account status remain unchanged.
    $stmt = $conn->prepare(
        "UPDATE users
         SET full_name = ?,
             mobile = NULLIF(?, ''),
             email = NULLIF(?, '')
         WHERE user_id = ?
           AND role = 'employee'"
    );

    $stmt->bind_param(
        "sssi",
        $name,
        $mobile,
        $email,
        $userId
    );

    if (!$stmt->execute()) {
        $stmt->close();
        throw new Exception("Unable to update employee login account.");
    }

    $stmt->close();

    // Update employee profile
    $stmt = $conn->prepare(
        "UPDATE employees
         SET organization_id = ?,
             employee_name = ?,
             email = NULLIF(?, ''),
             mobile = NULLIF(?, ''),
             department = NULLIF(?, ''),
             designation = NULLIF(?, ''),
             can_approve_visits = ?
         WHERE employee_id = ?
           AND user_id = ?"
    );

    $stmt->bind_param(
        "isssssiii",
        $organizationId,
        $name,
        $email,
        $mobile,
        $department,
        $designation,
        $canApprove,
        $employeeId,
        $userId
    );

    if (!$stmt->execute()) {
        $stmt->close();
        throw new Exception("Unable to update employee profile.");
    }

    $stmt->close();

    $conn->commit();

    echo json_encode([
        "success" => true,
        "message" => "Employee details updated successfully.",
        "employee_id" => $employeeId,
        "user_id" => $userId,
        "can_approve_visits" => $canApprove
    ]);

} catch (Throwable $e) {

    error_log("Employee update error: " . $e->getMessage());

    $conn->rollback();

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => $e->getMessage()
    ]);
}

$conn->close();

?>