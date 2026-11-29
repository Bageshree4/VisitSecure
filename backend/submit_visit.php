<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db_connect.php";

// Accept only POST requests
if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Only POST requests are allowed."
    ]);
    exit;
}

// Read JSON data
$data = json_decode(file_get_contents("php://input"), true);

if (!is_array($data)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Invalid JSON data."
    ]);
    exit;
}

// Receive visit details
$visitorId = filter_var(
    $data["visitor_id"] ?? null,
    FILTER_VALIDATE_INT
);

$organizationId = filter_var(
    $data["organization_id"] ?? null,
    FILTER_VALIDATE_INT
);

$employeeId = filter_var(
    $data["employee_id"] ?? null,
    FILTER_VALIDATE_INT
);

$purpose = trim($data["visit_purpose"] ?? "");
$visitDate = trim($data["visit_date"] ?? "");
$visitTime = trim($data["visit_time"] ?? "");

// Validate IDs
if (
    !$visitorId || $visitorId <= 0 ||
    !$organizationId || $organizationId <= 0 ||
    !$employeeId || $employeeId <= 0
) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Invalid visitor, organization or employee ID."
    ]);
    exit;
}

// Validate purpose
if ($purpose === "" || strlen($purpose) > 500) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Purpose must contain between 1 and 500 characters."
    ]);
    exit;
}

// Convert Android date format to MySQL date format
$dateObject = DateTime::createFromFormat("!j/n/Y", $visitDate);

if (
    !$dateObject ||
    $dateObject->format("j/n/Y") !== $visitDate
) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Invalid visit date."
    ]);
    exit;
}

$mysqlDate = $dateObject->format("Y-m-d");

// Prevent past dates
if ($mysqlDate < date("Y-m-d")) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Past visit dates are not allowed."
    ]);
    exit;
}

// Validate time
$timeObject = DateTime::createFromFormat("!H:i", $visitTime);

if (
    !$timeObject ||
    $timeObject->format("H:i") !== $visitTime
) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Invalid visit time."
    ]);
    exit;
}

$mysqlTime = $timeObject->format("H:i:s");

// Verify visitor, organization and employee
$stmt = $conn->prepare(
    "SELECT u.user_id
     FROM users u
     INNER JOIN organizations o
        ON o.organization_id = ?
        AND o.status = 'active'
     INNER JOIN employees e
        ON e.employee_id = ?
        AND e.organization_id = o.organization_id
        AND e.status = 'active'
     WHERE u.user_id = ?
        AND u.role = 'visitor'
        AND u.account_status = 'active'
     LIMIT 1"
);

if (!$stmt) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Unable to validate visit details."
    ]);
    exit;
}

$stmt->bind_param(
    "iii",
    $organizationId,
    $employeeId,
    $visitorId
);

$stmt->execute();
$stmt->store_result();

$isValid = ($stmt->num_rows === 1);

$stmt->close();

if (!$isValid) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Invalid visitor, organization or employee selection."
    ]);
    $conn->close();
    exit;
}

// Get visitor name and employee login account
$visitorName = "A visitor";
$employeeUserId = 0;

$stmt = $conn->prepare(
    "SELECT
        visitor.full_name,
        employee_user.user_id
     FROM users visitor
     INNER JOIN employees e
        ON e.employee_id = ?
        AND e.organization_id = ?
     LEFT JOIN users employee_user
        ON employee_user.user_id = e.user_id
        AND employee_user.role = 'employee'
        AND employee_user.account_status = 'active'
     WHERE visitor.user_id = ?
       AND visitor.role = 'visitor'
       AND visitor.account_status = 'active'
     LIMIT 1"
);

if ($stmt) {
    $stmt->bind_param(
        "iii",
        $employeeId,
        $organizationId,
        $visitorId
    );

    if ($stmt->execute()) {
        $stmt->bind_result(
            $databaseVisitorName,
            $databaseEmployeeUserId
        );

        if ($stmt->fetch()) {
            $visitorName = $databaseVisitorName;
            $employeeUserId = intval($databaseEmployeeUserId);
        }
    }

    $stmt->close();
}

// Save visit request
$stmt = $conn->prepare(
    "INSERT INTO visits
    (
        visitor_id,
        organization_id,
        employee_id,
        visit_purpose,
        visit_date,
        visit_time
    )
    VALUES (?, ?, ?, ?, ?, ?)"
);

if (!$stmt) {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Unable to prepare visit request."
    ]);
    $conn->close();
    exit;
}

$stmt->bind_param(
    "iiisss",
    $visitorId,
    $organizationId,
    $employeeId,
    $purpose,
    $mysqlDate,
    $mysqlTime
);

// Execute visit insert
if ($stmt->execute()) {

    $visitId = $conn->insert_id;

    // Create employee notification
    // The visit remains saved even if notification insertion fails.
    $notificationCreated = false;

    if ($employeeUserId > 0) {

        $notificationTitle = "New Visitor Request";

        $notificationMessage =
            "Visitor: " . $visitorName .
            "\nPurpose: " . $purpose .
            "\nRequested date: " . $mysqlDate .
            "\nRequested time: " . $visitTime;

        $notificationType = "visit_request";

        $notificationStmt = $conn->prepare(
            "INSERT INTO notifications
            (
                user_id,
                title,
                message,
                notification_type
            )
            VALUES (?, ?, ?, ?)"
        );

        if ($notificationStmt) {

            $notificationStmt->bind_param(
                "isss",
                $employeeUserId,
                $notificationTitle,
                $notificationMessage,
                $notificationType
            );

            $notificationCreated =
                $notificationStmt->execute();

            $notificationStmt->close();
        }
    }

    echo json_encode([
        "success" => true,
        "message" => "Visit request submitted successfully.",
        "visit_id" => $visitId,
        "status" => "pending",
        "notification_created" => $notificationCreated
    ]);

} else {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to submit visit request."
    ]);
}

$stmt->close();
$conn->close();

?>