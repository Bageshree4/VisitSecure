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

$userId = intval($data["user_id"] ?? 0);
$visitId = intval($data["visit_id"] ?? 0);
$action = trim($data["action"] ?? "");

if ($userId <= 0 || $visitId <= 0 ||
    !in_array($action, ["approve", "reject"], true)) {

    echo json_encode([
        "success" => false,
        "message" => "Invalid request information."
    ]);
    exit;
}

// Verify employee account and approval permission
$stmt = $conn->prepare(
    "SELECT e.employee_id
     FROM employees e
     INNER JOIN users u ON u.user_id = e.user_id
     WHERE e.user_id = ?
       AND e.status = 'active'
       AND e.can_approve_visits = 1
       AND u.role = 'employee'
       AND u.account_status = 'active'
     LIMIT 1"
);

$stmt->bind_param("i", $userId);
$stmt->execute();
$stmt->bind_result($employeeId);

if (!$stmt->fetch()) {
    $stmt->close();

    echo json_encode([
        "success" => false,
        "message" => "You are not authorized to manage visitor requests."
    ]);

    $conn->close();
    exit;
}

$stmt->close();

$newStatus = ($action === "approve") ? "approved" : "rejected";

// Generate a unique token only for approved visits
$qrToken = ($action === "approve")
    ? bin2hex(random_bytes(32))
    : null;

$conn->begin_transaction();

try {

    // Find pending request assigned to this employee
    $stmt = $conn->prepare(
        "SELECT visitor_id
         FROM visits
         WHERE visit_id = ?
           AND employee_id = ?
           AND status = 'pending'
         LIMIT 1
         FOR UPDATE"
    );

    if (!$stmt) {
        throw new Exception("Unable to check visit request.");
    }

    $stmt->bind_param("ii", $visitId, $employeeId);
    $stmt->execute();
    $stmt->bind_result($visitorId);

    if (!$stmt->fetch()) {
        $stmt->close();
        throw new Exception(
            "Visit request not found or already processed."
        );
    }

    $stmt->close();

    // Update status and QR token
    $stmt = $conn->prepare(
        "UPDATE visits
         SET status = ?,
             qr_token = ?,
             updated_at = CURRENT_TIMESTAMP
         WHERE visit_id = ?
           AND employee_id = ?
           AND status = 'pending'"
    );

    if (!$stmt) {
        throw new Exception("Unable to update visit status.");
    }

    $stmt->bind_param(
        "ssii",
        $newStatus,
        $qrToken,
        $visitId,
        $employeeId
    );

    $stmt->execute();

    if ($stmt->affected_rows !== 1) {
        $stmt->close();
        throw new Exception("Visit request could not be updated.");
    }

    $stmt->close();

    // Notify visitor
    $title = ($action === "approve")
        ? "Visit Request Approved"
        : "Visit Request Rejected";

    $message = ($action === "approve")
        ? "Your visit request #" . $visitId .
          " has been approved. Your QR pass is available in VisitSecure."
        : "Your visit request #" . $visitId .
          " has been rejected.";

    $type = "visit_" . $newStatus;

    $stmt = $conn->prepare(
        "INSERT INTO notifications
         (user_id, title, message, notification_type)
         VALUES (?, ?, ?, ?)"
    );

    if (!$stmt) {
        throw new Exception("Unable to prepare visitor notification.");
    }

    $stmt->bind_param(
        "isss",
        $visitorId,
        $title,
        $message,
        $type
    );

    if (!$stmt->execute()) {
        $stmt->close();
        throw new Exception("Unable to create visitor notification.");
    }

    $stmt->close();

    $conn->commit();

    echo json_encode([
        "success" => true,
        "message" => "Visit request " . $newStatus . " successfully.",
        "visit_id" => $visitId,
        "status" => $newStatus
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