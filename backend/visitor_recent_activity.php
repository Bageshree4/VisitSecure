<?php

header("Content-Type: application/json; charset=UTF-8");
require_once "db_connect.php";

date_default_timezone_set("Asia/Kolkata");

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

// Verify active visitor account
$stmt = $conn->prepare("
    SELECT user_id
    FROM users
    WHERE user_id = ?
      AND role = 'visitor'
      AND account_status = 'active'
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

// Fetch recent visitor activities
$sql = "
    SELECT *
    FROM (
        SELECT
            'Visit Request Submitted' AS title,
            CONCAT(
                'Your visit request for ',
                COALESCE(o.organization_name, 'an organization'),
                ' was submitted.'
            ) AS message,
            v.created_at AS activity_date,
            'visit' AS activity_type
        FROM visits v
        LEFT JOIN organizations o
            ON v.organization_id = o.organization_id
        WHERE v.visitor_id = ?

        UNION ALL

        SELECT
            n.title,
            n.message,
            n.created_at AS activity_date,
            'notification' AS activity_type
        FROM notifications n
        WHERE n.user_id = ?

        UNION ALL

        SELECT
            'Visitor Checked In' AS title,
            'Your entry was recorded successfully.' AS message,
            v.check_in_at AS activity_date,
            'check_in' AS activity_type
        FROM visits v
        WHERE v.visitor_id = ?
          AND v.check_in_at IS NOT NULL

        UNION ALL

        SELECT
            'Visitor Checked Out' AS title,
            'Your exit was recorded successfully.' AS message,
            v.check_out_at AS activity_date,
            'check_out' AS activity_type
        FROM visits v
        WHERE v.visitor_id = ?
          AND v.check_out_at IS NOT NULL

    ) AS activities
    ORDER BY activity_date DESC
    LIMIT 5
";

$stmt = $conn->prepare($sql);
$stmt->bind_param("iiii", $userId, $userId, $userId, $userId);
$stmt->execute();

$result = $stmt->get_result();

$activities = [];

while ($row = $result->fetch_assoc()) {
    $activities[] = [
        "title" => $row["title"],
        "message" => $row["message"],
        "activity_date" => $row["activity_date"],
        "activity_type" => $row["activity_type"]
    ];
}

$stmt->close();

echo json_encode([
    "success" => true,
    "total" => count($activities),
    "activities" => $activities
]);

$conn->close();

?>