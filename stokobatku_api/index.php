<?php
header("Content-Type: application/json; charset=UTF-8");
echo json_encode([
    "success" => true,
    "app_name" => "StokObatKu REST API",
    "version" => "1.0",
    "status" => "Server API Running"
]);
?>
