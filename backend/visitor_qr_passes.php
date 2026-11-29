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

if ($userId <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "Valid visitor ID is required."
    ]);
    exit;
}

// Verify visitor account
$stmt = $conn->prepare("
    SELECT user_id
    FROM users
    WHERE user_id = ?
      AND role = 'visitor'
      AND account_status = 'active'
    LIMIT 1
");

$stmt->bind_param("i", $userId);
$stmt->execute();

$visitor = $stmt->get_result()->fetch_assoc();
$stmt->close();

if (!$visitor) {
    echo json_encode([
        "success" => false,
        "message" => "Active visitor account not found."
    ]);
    exit;
}

try {

    // Generate missing tokens for existing approved visits
    $stmt = $conn->prepare("
        SELECT visit_id
        FROM visits
        WHERE visitor_id = ?
          AND status = 'approved'
          AND qr_token IS NULL
        FOR UPDATE
    ");

    if (!$stmt) {
        throw new Exception("Unable to check approved visits.");
    }

    $stmt->bind_param("i", $userId);
    $stmt->execute();

    $result = $stmt->get_result();
    $missingVisits = [];

    while ($row = $result->fetch_assoc()) {
        $missingVisits[] = (int)$row["visit_id"];
    }

    $stmt->close();

    foreach ($missingVisits as $visitId) {

        $token = bin2hex(random_bytes(32));

        $update = $conn->prepare("
            UPDATE visits
            SET qr_token = ?
            WHERE visit_id = ?
              AND visitor_id = ?
              AND status = 'approved'
              AND qr_token IS NULL
        ");

        if (!$update) {
            throw new Exception("Unable to generate QR token.");
        }

        $update->bind_param("sii", $token, $visitId, $userId);
        $update->execute();
        $update->close();
    }

    // Fetch approved visits that have not been checked out
    $stmt = $conn->prepare("
        SELECT
            v.visit_id,
            v.qr_token,
            v.visit_purpose,
            v.visit_date,
            v.visit_time,
            v.check_in_at,
            v.check_out_at,
            o.organization_name,
            e.employee_name AS host_name
        FROM visits v
        LEFT JOIN organizations o
            ON v.organization_id = o.organization_id
        LEFT JOIN employees e
            ON v.employee_id = e.employee_id
        WHERE v.visitor_id = ?
          AND v.status = 'approved'
          AND v.qr_token IS NOT NULL
          AND v.check_out_at IS NULL
        ORDER BY v.visit_date ASC, v.visit_time ASC
    ");

    if (!$stmt) {
        throw new Exception("Unable to load QR passes.");
    }

    $stmt->bind_param("i", $userId);
    $stmt->execute();

    $result = $stmt->get_result();
    $passes = [];

    while ($row = $result->fetch_assoc()) {
        $passes[] = $row;
    }

    $stmt->close();

    echo json_encode([
        "success" => true,
        "total" => count($passes),
        "passes" => $passes
    ]);

} catch (Exception $e) {

    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => $e->getMessage()
    ]);
}

$conn->close();

?>