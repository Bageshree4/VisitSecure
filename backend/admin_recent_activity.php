<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "db_connect.php";

$sql = "
    SELECT *
    FROM (
        SELECT
            'Visitor Registration' AS activity_type,
            CONCAT(full_name, ' registered') AS activity_title,
            'New visitor account created' AS activity_description,
            created_at AS activity_date
        FROM users
        WHERE role = 'visitor'

        UNION ALL

        SELECT
            'Visit Request' AS activity_type,
            CONCAT(u.full_name, ' submitted a visit request') AS activity_title,
            CONCAT(
                'Organization: ', o.organization_name,
                ' | Purpose: ', v.visit_purpose
            ) AS activity_description,
            v.created_at AS activity_date
        FROM visits v
        INNER JOIN users u
            ON v.visitor_id = u.user_id
        INNER JOIN organizations o
            ON v.organization_id = o.organization_id

        UNION ALL

        SELECT
            'Organization Added' AS activity_type,
            CONCAT(organization_name, ' added') AS activity_title,
            CONCAT('Organization address: ', address) AS activity_description,
            created_at AS activity_date
        FROM organizations

        UNION ALL

        SELECT
            'Employee Added' AS activity_type,
            CONCAT(employee_name, ' added') AS activity_title,
            CONCAT('Department: ', COALESCE(department, 'Not specified')) AS activity_description,
            created_at AS activity_date
        FROM employees

        UNION ALL

        SELECT
            'Security Staff Added' AS activity_type,
            CONCAT(full_name, ' added as security staff') AS activity_title,
            'New security account created' AS activity_description,
            created_at AS activity_date
        FROM users
        WHERE role = 'security'

    ) AS activities

    ORDER BY activity_date DESC
    LIMIT 10
";

$result = $conn->query($sql);

if (!$result) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Unable to load recent activity.",
        "error" => $conn->error
    ]);

    $conn->close();
    exit;
}

$activities = [];

while ($row = $result->fetch_assoc()) {
    $activities[] = $row;
}

echo json_encode([
    "success" => true,
    "total" => count($activities),
    "activities" => $activities
]);

$conn->close();

?>