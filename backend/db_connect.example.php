<?php

$host = "localhost";
$username = "your_mysql_username";
$password = "your_mysql_password";
$database = "visitsecure_db";

$conn = new mysqli(
    $host,
    $username,
    $password,
    $database
);

if ($conn->connect_error) {
    die("Database connection failed.");
}

$conn->set_charset("utf8mb4");

?>