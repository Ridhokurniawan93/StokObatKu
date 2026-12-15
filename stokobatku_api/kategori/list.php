<?php
require_once __DIR__ . '/../config/database.php';

$database = new Database();
$db = $database->getConnection();

$query = "SELECT id_kategori, nama_kategori, deskripsi FROM kategori_obat ORDER BY id_kategori ASC";
$stmt = $db->prepare($query);
$stmt->execute();

$kategoriList = [];
while ($row = $stmt->fetch()) {
    $kategoriList[] = [
        "id_kategori" => (int)$row['id_kategori'],
        "nama_kategori" => $row['nama_kategori'],
        "deskripsi" => $row['deskripsi']
    ];
}

http_response_code(200);
echo json_encode([
    "success" => true,
    "message" => "Berhasil mengambil data kategori",
    "data" => $kategoriList
]);
?>
