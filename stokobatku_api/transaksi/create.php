<?php
require_once __DIR__ . '/../config/database.php';

$database = new Database();
$db = $database->getConnection();

$id_obat = isset($_POST['id_obat']) ? (int)$_POST['id_obat'] : 0;
$id_user = isset($_POST['id_user']) ? (int)$_POST['id_user'] : 0;
$jenis_transaksi = isset($_POST['jenis_transaksi']) ? trim($_POST['jenis_transaksi']) : '';
$jumlah = isset($_POST['jumlah']) ? (int)$_POST['jumlah'] : 0;
$keterangan = isset($_POST['keterangan']) ? trim($_POST['keterangan']) : '';

if ($id_obat <= 0 || $id_user <= 0 || empty($jenis_transaksi) || $jumlah <= 0) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Data transaksi tidak valid"
    ]);
    exit();
}

if (!in_array(strtolower($jenis_transaksi), ['masuk', 'keluar'])) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Jenis transaksi harus 'masuk' atau 'keluar'"
    ]);
    exit();
}

// Generate kode transaksi otomatis (TRX-YYYYMMDD-XXXX)
$kode_transaksi = 'TRX-' . date('Ymd') . '-' . rand(1000, 9999);

// INSERT ke tabel transaksi_stok
// Note: Stok pada tabel `obat` akan diperbarui secara otomatis oleh TRIGGER MySQL!
$query = "INSERT INTO transaksi_stok (kode_transaksi, id_obat, id_user, jenis_transaksi, jumlah, tanggal_transaksi, keterangan)
          VALUES (:kode_transaksi, :id_obat, :id_user, :jenis_transaksi, :jumlah, NOW(), :keterangan)";

$stmt = $db->prepare($query);
$stmt->bindParam(':kode_transaksi', $kode_transaksi);
$stmt->bindParam(':id_obat', $id_obat);
$stmt->bindParam(':id_user', $id_user);
$stmt->bindParam(':jenis_transaksi', $jenis_transaksi);
$stmt->bindParam(':jumlah', $jumlah);
$stmt->bindParam(':keterangan', $keterangan);

if ($stmt->execute()) {
    $id_transaksi = (int)$db->lastInsertId();
    http_response_code(201);
    echo json_encode([
        "success" => true,
        "message" => "Transaksi stok berhasil disimpan",
        "data" => [
            "id_transaksi" => $id_transaksi,
            "kode_transaksi" => $kode_transaksi,
            "id_obat" => $id_obat,
            "id_user" => $id_user,
            "jenis_transaksi" => $jenis_transaksi,
            "jumlah" => $jumlah,
            "keterangan" => $keterangan
        ]
    ]);
} else {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Gagal menyimpan transaksi"
    ]);
}
?>
