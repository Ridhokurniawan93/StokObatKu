<?php
require_once __DIR__ . '/../config/database.php';

$database = new Database();
$db = $database->getConnection();

$id_obat = isset($_POST['id_obat']) ? (int)$_POST['id_obat'] : 0;

if ($id_obat <= 0) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "ID obat tidak valid"
    ]);
    exit();
}

$query_select = "SELECT foto_kemasan FROM obat WHERE id_obat = :id_obat LIMIT 1";
$stmt_select = $db->prepare($query_select);
$stmt_select->bindParam(':id_obat', $id_obat);
$stmt_select->execute();

if ($stmt_select->rowCount() > 0) {
    $row = $stmt_select->fetch();
    $foto_path = $row['foto_kemasan'];
    if (!empty($foto_path) && file_exists(__DIR__ . '/../' . $foto_path)) {
        unlink(__DIR__ . '/../' . $foto_path);
    }
}

$query = "DELETE FROM obat WHERE id_obat = :id_obat";
$stmt = $db->prepare($query);
$stmt->bindParam(':id_obat', $id_obat);

if ($stmt->execute()) {
    http_response_code(200);
    echo json_encode([
        "success" => true,
        "message" => "Obat berhasil dihapus"
    ]);
} else {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Gagal menghapus obat"
    ]);
}
?>
