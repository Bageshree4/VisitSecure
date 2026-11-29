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
$organizationId = (int)($data["organization_id"] ?? 0);
$name = trim($data["employee_name"] ?? "");
$email = trim($data["email"] ?? "");
$mobile = trim($data["mobile"] ?? "");
$department = trim($data["department"] ?? "");
$designation = trim($data["designation"] ?? "");
$password = $data["password"] ?? "";
$canApprove = (int)($data["can_approve_visits"] ?? 0);

// Validate required fields
if ($organizationId <= 0 || $name === "") {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Organization and employee name are required."
    ]);
    exit;
}

if ($email === "" && $mobile === "") {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Email or mobile number is required."
    ]);
    exit;
}

if ($password === "" || strlen($password) < 8) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Password must contain at least 8 characters."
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

// Validate email format
if ($email !== "" && !filter_var($email, FILTER_VALIDATE_EMAIL)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Invalid email address."
    ]);
    exit;
}

// Validate mobile number
if ($mobile !== "" && !preg_match('/^[0-9]{10}$/', $mobile)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Mobile number must contain 10 digits."
    ]);
    exit;
}

// Check organization
$orgCheck = $conn->prepare(
    "SELECT organization_id
     FROM organizations
     WHERE organization_id = ?
       AND status = 'active'
     LIMIT 1"
);

$orgCheck->bind_param("i", $organizationId);
$orgCheck->execute();
$orgCheck->store_result();

if ($orgCheck->num_rows === 0) {
    $orgCheck->close();
    $conn->close();

    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Selected organization is not active."
    ]);
    exit;
}

$orgCheck->close();

// Check duplicate employee email/mobile
$employeeCheck = $conn->prepare(
    "SELECT employee_id
     FROM employees
     WHERE (email = ? AND ? <> '')
        OR (mobile = ? AND ? <> '')
     LIMIT 1"
);

$employeeCheck->bind_param(
    "ssss",
    $email,
    $email,
    $mobile,
    $mobile
);

$employeeCheck->execute();
$employeeCheck->store_result();

if ($employeeCheck->num_rows > 0) {
    $employeeCheck->close();
    $conn->close();

    http_response_code(409);
    echo json_encode([
        "success" => false,
        "message" => "Employee email or mobile already exists."
    ]);
    exit;
}

$employeeCheck->close();

// Check duplicate login identity in users table
$userCheck = $conn->prepare(
    "SELECT user_id
     FROM users
     WHERE (email = ? AND ? <> '')
        OR (mobile = ? AND ? <> '')
     LIMIT 1"
);

$userCheck->bind_param(
    "ssss",
    $email,
    $email,
    $mobile,
    $mobile
);

$userCheck->execute();
$userCheck->store_result();

if ($userCheck->num_rows > 0) {
    $userCheck->close();
    $conn->close();

    http_response_code(409);
    echo json_encode([
        "success" => false,
        "message" => "This email or mobile is already registered to an account."
    ]);
    exit;
}

$userCheck->close();

// Securely hash the password
$passwordHash = password_hash($password, PASSWORD_DEFAULT);

if ($passwordHash === false) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Unable to secure employee password."
    ]);
    $conn->close();
    exit;
}

// Create both records together
$conn->begin_transaction();

try {

    // 1. Create employee login account
    $userStmt = $conn->prepare(
        "INSERT INTO users
         (
            full_name,
            mobile,
            email,
            password_hash,
            role,
            account_status
         )
         VALUES (?, NULLIF(?, ''), NULLIF(?, ''), ?,
                 'employee', 'active')"
    );

    $userStmt->bind_param(
        "ssss",
        $name,
        $mobile,
        $email,
        $passwordHash
    );

    $userStmt->execute();

    $userId = $conn->insert_id;

    $userStmt->close();

    // 2. Create employee profile linked to login account
    $employeeStmt = $conn->prepare(
        "INSERT INTO employees
         (
            user_id,
            organization_id,
            employee_name,
            email,
            mobile,
            department,
            designation,
            can_approve_visits,
            status
         )
         VALUES (?, ?, ?, NULLIF(?, ''), NULLIF(?, ''),
                 NULLIF(?, ''), NULLIF(?, ''), ?, 'active')"
    );

    $employeeStmt->bind_param(
        "iisssssi",
        $userId,
        $organizationId,
        $name,
        $email,
        $mobile,
        $department,
        $designation,
        $canApprove
    );

    $employeeStmt->execute();

    $employeeId = $conn->insert_id;

    $employeeStmt->close();

    // Both inserts succeeded
    $conn->commit();

    echo json_encode([
        "success" => true,
        "message" => "Employee and login account created successfully.",
        "employee_id" => $employeeId,
        "user_id" => $userId
    ]);

} catch (Throwable $e) {

error_log("Employee creation error: " . $e->getMessage());

    // Undo both inserts if either one fails
    $conn->rollback();

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to create employee account. Please check the details and try again."
    ]);
}

$conn->close();

?>