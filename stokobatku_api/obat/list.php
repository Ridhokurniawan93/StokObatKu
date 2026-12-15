<?php
require_once __DIR__ . '/../config/database.php';

$database = new Database();
$db = $database->getConnection();

$id_kategori = isset($_GET['id_kategori']) && $_GET['id_kategori'] !== '' ? (int)$_GET['id_kategori'] : null;
$search = isset($_GET['search']) ? trim($_GET['search']) : null;

$query = "SELECT o.*, k.nama_kategori
          FROM obat o
          LEFT JOIN kategori_obat k ON o.id_kategori = k.id_kategori
          WHERE 1=1";

$params = [];

if ($id_kategori !== null && $id_kategori > 0) {
    $query .= " AND o.id_kategori = :id_kategori";
    $params[':id_kategori'] = $id_kategori;
}

if (!empty($search)) {
    $query .= " AND (o.nama_obat LIKE :search OR o.kode_obat LIKE :search)";
    $params[':search'] = '%' . $search . '%';
}

$query .= " ORDER BY o.id_obat DESC";

$stmt = $db->prepare($query);
foreach ($params as $key => $val) {
    $stmt->bindValue($key, $val);
}
$stmt->execute();

$obatList = [];
while ($row = $stmt->fetch()) {
    $obatList[] = [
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
}

http_response_code(200);
echo json_encode([
    "success" => true,
    "message" => "Berhasil mengambil data obat",
    "data" => $obatList
]);
?>
