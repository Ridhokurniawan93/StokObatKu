<?php
require_once __DIR__ . '/../config/database.php';

$database = new Database();
$db = $database->getConnection();

$id_obat = isset($_POST['id_obat']) ? (int)$_POST['id_obat'] : 0;
$kode_obat = isset($_POST['kode_obat']) ? trim($_POST['kode_obat']) : '';
$nama_obat = isset($_POST['nama_obat']) ? trim($_POST['nama_obat']) : '';
$id_kategori = isset($_POST['id_kategori']) ? (int)$_POST['id_kategori'] : 0;
$satuan = isset($_POST['satuan']) ? trim($_POST['satuan']) : '';
$harga = isset($_POST['harga']) ? (float)$_POST['harga'] : 0.0;
$stok_tersedia = isset($_POST['stok_tersedia']) ? (int)$_POST['stok_tersedia'] : 0;
$stok_minimum = isset($_POST['stok_minimum']) ? (int)$_POST['stok_minimum'] : 0;
$tanggal_kedaluwarsa = isset($_POST['tanggal_kedaluwarsa']) ? trim($_POST['tanggal_kedaluwarsa']) : null;
$keterangan = isset($_POST['keterangan']) ? trim($_POST['keterangan']) : '';

if ($id_obat <= 0 || empty($kode_obat) || empty($nama_obat) || $id_kategori <= 0) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Mohon lengkapi data obat"
    ]);
    exit();
}

// Get existing foto_kemasan
$query_check = "SELECT foto_kemasan FROM obat WHERE id_obat = :id_obat LIMIT 1";
$stmt_check = $db->prepare($query_check);
$stmt_check->bindParam(':id_obat', $id_obat);
$stmt_check->execute();

$foto_path = '';
if ($stmt_check->rowCount() > 0) {
    $row = $stmt_check->fetch();
    $foto_path = $row['foto_kemasan'];
}

if (isset($_FILES['foto_kemasan']) && $_FILES['foto_kemasan']['error'] == UPLOAD_ERR_OK) {
    $target_dir = __DIR__ . '/../uploads/obat/';
    if (!file_exists($target_dir)) {
        mkdir($target_dir, 0777, true);
    }
    $file_extension = pathinfo($_FILES['foto_kemasan']['name'], PATHINFO_EXTENSION);
    $new_file_name = 'OBAT_' . time() . '_' . rand(100, 999) . '.' . $file_extension;
    $target_file = $target_dir . $new_file_name;

    if (move_uploaded_file($_FILES['foto_kemasan']['tmp_name'], $target_file)) {
        // Delete old file if exists
        if (!empty($foto_path) && file_exists(__DIR__ . '/../' . $foto_path)) {
            unlink(__DIR__ . '/../' . $foto_path);
        }
        $foto_path = 'uploads/obat/' . $new_file_name;
    }
}

$query = "UPDATE obat
          SET kode_obat = :kode_obat,
              nama_obat = :nama_obat,
              id_kategori = :id_kategori,
              satuan = :satuan,
              harga = :harga,
              stok_tersedia = :stok_tersedia,
              stok_minimum = :stok_minimum,
              foto_kemasan = :foto_kemasan,
              tanggal_kedaluwarsa = :tanggal_kedaluwarsa,
              keterangan = :keterangan
          WHERE id_obat = :id_obat";

$stmt = $db->prepare($query);
$stmt->bindParam(':kode_obat', $kode_obat);
$stmt->bindParam(':nama_obat', $nama_obat);
$stmt->bindParam(':id_kategori', $id_kategori);
$stmt->bindParam(':satuan', $satuan);
$stmt->bindParam(':harga', $harga);
$stmt->bindParam(':stok_tersedia', $stok_tersedia);
$stmt->bindParam(':stok_minimum', $stok_minimum);
$stmt->bindParam(':foto_kemasan', $foto_path);
$stmt->bindParam(':tanggal_kedaluwarsa', $tanggal_kedaluwarsa);
$stmt->bindParam(':keterangan', $keterangan);
$stmt->bindParam(':id_obat', $id_obat);

if ($stmt->execute()) {
    http_response_code(200);
    echo json_encode([
        "success" => true,
        "message" => "Data obat berhasil diperbarui"
    ]);
} else {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Gagal memperbarui data obat"
    ]);
}
?>
