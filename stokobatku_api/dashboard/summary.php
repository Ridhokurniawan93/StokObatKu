<?php
require_once __DIR__ . '/../config/database.php';

$database = new Database();
$db = $database->getConnection();

// Total jenis & total stok
$q1 = "SELECT COUNT(id_obat) AS total_jenis, COALESCE(SUM(stok_tersedia), 0) AS total_stok FROM obat";
$stmt1 = $db->query($q1);
$row1 = $stmt1->fetch();
$total_jenis = (int)$row1['total_jenis'];
$total_stok = (int)$row1['total_stok'];

// Jumlah stok menipis
$q2 = "SELECT COUNT(id_obat) AS menipis FROM obat WHERE stok_tersedia <= stok_minimum";
$stmt2 = $db->query($q2);
$row2 = $stmt2->fetch();
$jumlah_menipis = (int)$row2['menipis'];

// Total transaksi masuk & keluar
$q3 = "SELECT
        SUM(CASE WHEN jenis_transaksi = 'masuk' THEN 1 ELSE 0 END) AS masuk,
        SUM(CASE WHEN jenis_transaksi = 'keluar' THEN 1 ELSE 0 END) AS keluar
       FROM transaksi_stok";
$stmt3 = $db->query($q3);
$row3 = $stmt3->fetch();
$total_masuk = (int)($row3['masuk'] ?? 0);
$total_keluar = (int)($row3['keluar'] ?? 0);

// List stok menipis
$q4 = "SELECT o.*, k.nama_kategori
       FROM obat o
       LEFT JOIN kategori_obat k ON o.id_kategori = k.id_kategori
       WHERE o.stok_tersedia <= o.stok_minimum
       ORDER BY o.stok_tersedia ASC LIMIT 10";
$stmt4 = $db->query($q4);
$list_menipis = [];
while ($row = $stmt4->fetch()) {
    $list_menipis[] = [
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
        "keterangan" => $row['keterangan']
    ];
}

// List mendekati kedaluwarsa (<= 30 hari ke depan atau sudah expired)
$q5 = "SELECT o.*, k.nama_kategori
       FROM obat o
       LEFT JOIN kategori_obat k ON o.id_kategori = k.id_kategori
       WHERE o.tanggal_kedaluwarsa IS NOT NULL
         AND o.tanggal_kedaluwarsa <= DATE_ADD(CURDATE(), INTERVAL 60 DAY)
       ORDER BY o.tanggal_kedaluwarsa ASC LIMIT 10";
$stmt5 = $db->query($q5);
$list_kedaluwarsa = [];
while ($row = $stmt5->fetch()) {
    $list_kedaluwarsa[] = [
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
        "keterangan" => $row['keterangan']
    ];
}

http_response_code(200);
echo json_encode([
    "success" => true,
    "message" => "Berhasil memuat ringkasan dashboard",
    "data" => [
        "total_jenis_obat" => $total_jenis,
        "total_stok_obat" => $total_stok,
        "jumlah_stok_menipis" => $jumlah_menipis,
        "total_masuk" => $total_masuk,
        "total_keluar" => $total_keluar,
        "list_stok_menipis" => $list_menipis,
        "list_kedaluwarsa" => $list_kedaluwarsa
    ]
]);
?>
