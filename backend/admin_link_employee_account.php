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
$email = trim($data["email"] ?? "");
$mobile = trim($data["mobile"] ?? "");
$password = $data["password"] ?? "";
$canApprove = (int)($data["can_approve_visits"] ?? 1);

if (
    $employeeId <= 0 ||
    !filter_var($email, FILTER_VALIDATE_EMAIL) ||
    !preg_match('/^[0-9]{10}$/', $mobile) ||
    strlen($password) < 8 ||
    !in_array($canApprove, [0, 1], true)
) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Invalid employee or account details."
    ]);
    exit;
}

$conn->begin_transaction();

try {

    // Find and lock the existing employee
    $stmt = $conn->prepare(
        "SELECT employee_name, user_id
         FROM employees
         WHERE employee_id = ?
         FOR UPDATE"
    );

    $stmt->bind_param("i", $employeeId);
    $stmt->execute();

    $employee = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    if (!$employee) {
        throw new Exception("Employee not found.");
    }

    if ($employee["user_id"] !== null) {
        throw new Exception("Employee already has a login account.");
    }

    // Check duplicate email
    $stmt = $conn->prepare(
        "SELECT user_id
         FROM users
         WHERE email = ?
         LIMIT 1"
    );

    $stmt->bind_param("s", $email);
    $stmt->execute();

    $emailDuplicate = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    if ($emailDuplicate) {
        throw new Exception(
            "Email already registered to user ID: " .
            $emailDuplicate["user_id"]
        );
    }

    // Check duplicate mobile
    $stmt = $conn->prepare(
        "SELECT user_id
         FROM users
         WHERE mobile = ?
         LIMIT 1"
    );

    $stmt->bind_param("s", $mobile);
    $stmt->execute();

    $mobileDuplicate = $stmt->get_result()->fetch_assoc();
    $stmt->close();

  
if ($mobileDuplicate) {
    throw new Exception(
        "Received mobile: " . $mobile .
        " | Matched database mobile: " . $mobileDuplicate["mobile"] .
        " | User ID: " . $mobileDuplicate["user_id"]
    );
}

    // Securely hash password
    $passwordHash = password_hash($password, PASSWORD_DEFAULT);

    if ($passwordHash === false) {
        throw new Exception("Unable to secure password.");
    }

    // Create employee login account
    $name = $employee["employee_name"];

    $stmt = $conn->prepare(
        "INSERT INTO users
         (full_name, mobile, email, password_hash, role, account_status)
         VALUES (?, ?, ?, ?, 'employee', 'active')"
    );

    $stmt->bind_param(
        "ssss",
        $name,
        $mobile,
        $email,
        $passwordHash
    );

    $stmt->execute();

    $userId = $conn->insert_id;
    $stmt->close();

    // Link login account to existing employee
    $stmt = $conn->prepare(
        "UPDATE employees
         SET user_id = ?,
             email = ?,
             mobile = ?,
             can_approve_visits = ?
         WHERE employee_id = ?
           AND user_id IS NULL"
    );

    $stmt->bind_param(
        "issii",
        $userId,
        $email,
        $mobile,
        $canApprove,
        $employeeId
    );

    $stmt->execute();

    if ($stmt->affected_rows !== 1) {
        throw new Exception("Unable to link employee account.");
    }

    $stmt->close();

    $conn->commit();

    echo json_encode([
        "success" => true,
        "message" => "Employee login account created and linked successfully.",
        "employee_id" => $employeeId,
        "user_id" => $userId
    ]);

} catch (Throwable $e) {

    $conn->rollback();

    error_log("Employee account linking error: " . $e->getMessage());

    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => $e->getMessage()
    ]);
}

$conn->close();

?>