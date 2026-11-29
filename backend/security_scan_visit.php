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
$qr_token = isset($data["qr_token"]) ? trim($data["qr_token"]) : "";

if ($user_id <= 0 || $qr_token === "") {
    echo json_encode([
        "success" => false,
        "message" => "Security ID and QR token are required."
    ]);
    exit;
}

// Verify active security account
$stmt = $conn->prepare("
    SELECT user_id
    FROM users
    WHERE user_id = ?
    AND role = 'security'
    AND account_status = 'active'
");

$stmt->bind_param("i", $user_id);
$stmt->execute();

$security = $stmt->get_result()->fetch_assoc();
$stmt->close();

if (!$security) {
    echo json_encode([
        "success" => false,
        "message" => "Active security account not found."
    ]);
    exit;
}

// Lock the visit record while processing the scan
$conn->begin_transaction();

try {

    $stmt = $conn->prepare("
        SELECT
            v.visit_id,
            v.status,
            v.check_in_at,
            v.check_out_at,
            visitor.full_name AS visitor_name,
            o.organization_name,
            e.employee_name AS host_name,
            v.visit_purpose
        FROM visits v
        INNER JOIN users visitor
            ON v.visitor_id = visitor.user_id
        LEFT JOIN organizations o
            ON v.organization_id = o.organization_id
        LEFT JOIN employees e
            ON v.employee_id = e.employee_id
        WHERE v.qr_token = ?
        LIMIT 1
        FOR UPDATE
    ");

    $stmt->bind_param("s", $qr_token);
    $stmt->execute();

    $visit = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    if (!$visit) {
        throw new Exception("Invalid QR code. Visit not found.");
    }

    if ($visit["status"] !== "approved") {
        throw new Exception("This visitor request is not approved.");
    }

    if ($visit["check_in_at"] === null) {

        // Record visitor entry
        $stmt = $conn->prepare("
            UPDATE visits
            SET check_in_at = NOW(),
                checked_in_by = ?
            WHERE visit_id = ?
        ");

        $stmt->bind_param(
            "ii",
            $user_id,
            $visit["visit_id"]
        );

        $stmt->execute();
        $stmt->close();

        $action = "check_in";
        $message = "Visitor entry recorded successfully.";

    } elseif ($visit["check_out_at"] === null) {

        // Record visitor exit
        $stmt = $conn->prepare("
            UPDATE visits
            SET check_out_at = NOW(),
                checked_out_by = ?
            WHERE visit_id = ?
        ");

        $stmt->bind_param(
            "ii",
            $user_id,
            $visit["visit_id"]
        );

        $stmt->execute();
        $stmt->close();

        $action = "check_out";
        $message = "Visitor exit recorded successfully.";

    } else {

        throw new Exception("This visit is already completed.");
    }

    $conn->commit();

    echo json_encode([
        "success" => true,
        "action" => $action,
        "message" => $message,
        "visit" => [
            "visit_id" => (int) $visit["visit_id"],
            "visitor_name" => $visit["visitor_name"],
            "organization_name" => $visit["organization_name"],
            "host_name" => $visit["host_name"],
            "visit_purpose" => $visit["visit_purpose"]
        ]
    ]);

} catch (Exception $e) {

    $conn->rollback();

    echo json_encode([
        "success" => false,
        "message" => $e->getMessage()
    ]);
}

$conn->close();

?>