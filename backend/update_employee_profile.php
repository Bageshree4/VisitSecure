<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db_connect.php";

date_default_timezone_set("Asia/Kolkata");

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Invalid request method."
    ]);
    exit;
}

$data = json_decode(file_get_contents("php://input"), true);

$user_id = isset($data["user_id"]) ? intval($data["user_id"]) : 0;
$employee_name = trim($data["employee_name"] ?? "");
$email = strtolower(trim($data["email"] ?? ""));
$mobile = trim($data["mobile"] ?? "");

if ($user_id <= 0 || $employee_name === "" || $email === "" || $mobile === "") {
    echo json_encode([
        "success" => false,
        "message" => "All fields are required."
    ]);
    exit;
}

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    echo json_encode([
        "success" => false,
        "message" => "Please enter a valid email address."
    ]);
    exit;
}

if (!preg_match("/^[0-9]{10}$/", $mobile)) {
    echo json_encode([
        "success" => false,
        "message" => "Mobile number must contain exactly 10 digits."
    ]);
    exit;
}

try {

    $conn->begin_transaction();

    // Verify active employee account
    $stmt = $conn->prepare("
        SELECT e.employee_id
        FROM employees e
        INNER JOIN users u ON e.user_id = u.user_id
        WHERE u.user_id = ?
          AND u.role = 'employee'
          AND u.account_status = 'active'
          AND e.status = 'active'
        LIMIT 1
    ");

    $stmt->bind_param("i", $user_id);
    $stmt->execute();

    $result = $stmt->get_result();

    if ($result->num_rows === 0) {
        $stmt->close();
        $conn->rollback();

        echo json_encode([
            "success" => false,
            "message" => "Active employee account not found."
        ]);
        exit;
    }

    $employee = $result->fetch_assoc();
    $employee_id = intval($employee["employee_id"]);
    $stmt->close();

    // Check duplicate email or mobile in users table
    $stmt = $conn->prepare("
        SELECT user_id
        FROM users
        WHERE (email = ? OR mobile = ?)
          AND user_id != ?
        LIMIT 1
    ");

    $stmt->bind_param("ssi", $email, $mobile, $user_id);
    $stmt->execute();

    if ($stmt->get_result()->num_rows > 0) {
        $stmt->close();
        $conn->rollback();

        echo json_encode([
            "success" => false,
            "message" => "Email or mobile number is already registered."
        ]);
        exit;
    }

    $stmt->close();

    // Check duplicate employee email or mobile
    $stmt = $conn->prepare("
        SELECT employee_id
        FROM employees
        WHERE (email = ? OR mobile = ?)
          AND employee_id != ?
        LIMIT 1
    ");

    $stmt->bind_param("ssi", $email, $mobile, $employee_id);
    $stmt->execute();

    if ($stmt->get_result()->num_rows > 0) {
        $stmt->close();
        $conn->rollback();

        echo json_encode([
            "success" => false,
            "message" => "Email or mobile number is already assigned to another employee."
        ]);
        exit;
    }

    $stmt->close();

    // Update users table
    $stmt = $conn->prepare("
        UPDATE users
        SET full_name = ?, email = ?, mobile = ?
        WHERE user_id = ?
    ");

    $stmt->bind_param(
        "sssi",
        $employee_name,
        $email,
        $mobile,
        $user_id
    );

    $stmt->execute();
    $stmt->close();

    // Update employees table
    $stmt = $conn->prepare("
        UPDATE employees
        SET employee_name = ?, email = ?, mobile = ?
        WHERE employee_id = ?
    ");

    $stmt->bind_param(
        "sssi",
        $employee_name,
        $email,
        $mobile,
        $employee_id
    );

    $stmt->execute();
    $stmt->close();

    $conn->commit();

    echo json_encode([
        "success" => true,
        "message" => "Employee profile updated successfully."
    ]);

} catch (Exception $e) {

    $conn->rollback();

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to update employee profile."
    ]);
}

$conn->close();

?>