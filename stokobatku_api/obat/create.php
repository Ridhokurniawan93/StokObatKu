<?php
require_once __DIR__ . '/../config/database.php';

$database = new Database();
$db = $database->getConnection();

$kode_obat = isset($_POST['kode_obat']) ? trim($_POST['kode_obat']) : '';
$nama_obat = isset($_POST['nama_obat']) ? trim($_POST['nama_obat']) : '';
$id_kategori = isset($_POST['id_kategori']) ? (int)$_POST['id_kategori'] : 0;
$satuan = isset($_POST['satuan']) ? trim($_POST['satuan']) : '';
$harga = isset($_POST['harga']) ? (float)$_POST['harga'] : 0.0;
$stok_tersedia = isset($_POST['stok_tersedia']) ? (int)$_POST['stok_tersedia'] : 0;
$stok_minimum = isset($_POST['stok_minimum']) ? (int)$_POST['stok_minimum'] : 0;
$tanggal_kedaluwarsa = isset($_POST['tanggal_kedaluwarsa']) ? trim($_POST['tanggal_kedaluwarsa']) : null;
$keterangan = isset($_POST['keterangan']) ? trim($_POST['keterangan']) : '';

if (empty($kode_obat) || empty($nama_obat) || $id_kategori <= 0 || empty($satuan)) {
    http_response_code(400);
    echo json_encode([
        "success" => false,
        "message" => "Mohon lengkapi semua field wajib"
    ]);
    exit();
}

$foto_path = '';
if (isset($_FILES['foto_kemasan']) && $_FILES['foto_kemasan']['error'] == UPLOAD_ERR_OK) {
    $target_dir = __DIR__ . '/../uploads/obat/';
    if (!file_exists($target_dir)) {
        mkdir($target_dir, 0777, true);
    }
    $file_extension = pathinfo($_FILES['foto_kemasan']['name'], PATHINFO_EXTENSION);
    $new_file_name = 'OBAT_' . time() . '_' . rand(100, 999) . '.' . $file_extension;
    $target_file = $target_dir . $new_file_name;

    if (move_uploaded_file($_FILES['foto_kemasan']['tmp_name'], $target_file)) {
        $foto_path = 'uploads/obat/' . $new_file_name;
    }
}

$query = "INSERT INTO obat (kode_obat, nama_obat, id_kategori, satuan, harga, stok_tersedia, stok_minimum, foto_kemasan, tanggal_kedaluwarsa, keterangan)
          VALUES (:kode_obat, :nama_obat, :id_kategori, :satuan, :harga, :stok_tersedia, :stok_minimum, :foto_kemasan, :tanggal_kedaluwarsa, :keterangan)";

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

if ($stmt->execute()) {
    $id_obat = (int)$db->lastInsertId();
    http_response_code(201);
    echo json_encode([
        "success" => true,
        "message" => "Obat berhasil ditambahkan",
        "data" => [
            "id_obat" => $id_obat,
            "kode_obat" => $kode_obat,
            "nama_obat" => $nama_obat,
            "id_kategori" => $id_kategori,
            "satuan" => $satuan,
            "harga" => $harga,
            "stok_tersedia" => $stok_tersedia,
            "stok_minimum" => $stok_minimum,
            "foto_kemasan" => $foto_path,
            "tanggal_kedaluwarsa" => $tanggal_kedaluwarsa,
            "keterangan" => $keterangan
        ]
    ]);
} else {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Gagal menambahkan data obat"
    ]);
}
?>
