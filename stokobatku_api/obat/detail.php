<?php
require_once __DIR__ . '/../config/database.php';

$database = new Database();
$db = $database->getConnection();

$id_obat = isset($_GET['id_obat']) ? (int)$_GET['id_obat'] : 0;

if ($id_obat <= 0) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "ID obat tidak valid"
    ]);
    exit();
}

$query = "SELECT o.*, k.nama_kategori
          FROM obat o
          LEFT JOIN kategori_obat k ON o.id_kategori = k.id_kategori
          WHERE o.id_obat = :id_obat LIMIT 1";

$stmt = $db->prepare($query);
$stmt->bindParam(':id_obat', $id_obat);
$stmt->execute();

if ($stmt->rowCount() > 0) {
    $row = $stmt->fetch();
    $data = [
        "id_obat" => (int)$row['id_obat'],
        "kode_obat" => $row['kode_obat'],
        "nama_obat" => $row['nama_obat'],
        "id_kategori" => (int)$row['id_kategori'],
        "nama_kategori" => $row['nama_kategori'] ?? '',
        "satuan" => $row['satuan'],
        "harga" => (float)$row['harga'],
        "stok_tersedia" => (int)$row['stok_tersedia'],
        "stok_minimum" => (int)$row['stok_minimum'],
        "foto_kemasan" => $row['foto_kemasan'],
        "tanggal_kedaluwarsa" => $row['tanggal_kedaluwarsa'],
        "keterangan" => $row['keterangan'],
        "created_at" => $row['created_at'],
        "updated_at" => $row['updated_at']
    ];

    http_response_code(200);
    echo json_encode([
        "success" => true,
        "message" => "Detail obat berhasil diambil",
        "data" => $data
    ]);
} else {
    http_response_code(404);
    echo json_encode([
        "success" => false,
        "message" => "Obat tidak ditemukan"
    ]);
}
?>
