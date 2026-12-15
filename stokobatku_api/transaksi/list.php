<?php
require_once __DIR__ . '/../config/database.php';

$database = new Database();
$db = $database->getConnection();

$query = "SELECT t.*, o.nama_obat, u.nama_lengkap AS nama_petugas
          FROM transaksi_stok t
          LEFT JOIN obat o ON t.id_obat = o.id_obat
          LEFT JOIN users u ON t.id_user = u.id_user
          ORDER BY t.id_transaksi DESC";

$stmt = $db->prepare($query);
$stmt->execute();

$transaksiList = [];
while ($row = $stmt->fetch()) {
    $transaksiList[] = [
        "id_transaksi" => (int)$row['id_transaksi'],
        "kode_transaksi" => $row['kode_transaksi'],
        "id_obat" => (int)$row['id_obat'],
        "nama_obat" => $row['nama_obat'] ?? '',
        "id_user" => (int)$row['id_user'],
        "nama_petugas" => $row['nama_petugas'] ?? '',
        "jenis_transaksi" => $row['jenis_transaksi'],
        "jumlah" => (int)$row['jumlah'],
        "tanggal_transaksi" => $row['tanggal_transaksi'],
        "keterangan" => $row['keterangan']
    ];
}

http_response_code(200);
echo json_encode([
    "success" => true,
    "message" => "Berhasil mengambil riwayat transaksi",
    "data" => $transaksiList
]);
?>
