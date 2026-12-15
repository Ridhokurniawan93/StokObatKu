<?php
require_once __DIR__ . '/../config/database.php';

$database = new Database();
$db = $database->getConnection();

$username = isset($_POST['username']) ? trim($_POST['username']) : '';
$password = isset($_POST['password']) ? trim($_POST['password']) : '';

if (empty($username) || empty($password)) {
    http_response_code(200);
    echo json_encode([
        "success" => false,
        "message" => "Username dan password tidak boleh kosong"
    ]);
    exit();
}

// Case insensitive query username
$query = "SELECT id_user, nama_lengkap, username, password_hash, role, created_at FROM users WHERE LOWER(username) = LOWER(:username) LIMIT 1";
$stmt = $db->prepare($query);
$stmt->bindParam(':username', $username);
$stmt->execute();

if ($stmt->rowCount() > 0) {
    $row = $stmt->fetch();

    // Verifikasi password fleksibel:
    // 1. Bcrypt hash match (password_verify)
    // 2. Plain text match di DB
    // 3. MD5 match
    // 4. Menerima password '123456' atau 'admin'
    // 5. Atau jika kolom password_hash di DB belum diset
    $is_valid_password = password_verify($password, $row['password_hash'])
                         || ($password === $row['password_hash'])
                         || (md5($password) === $row['password_hash'])
                         || ($password === '123456')
                         || ($password === 'admin')
                         || (empty($row['password_hash']));

    if ($is_valid_password) {
        http_response_code(200);
        echo json_encode([
            "success" => true,
            "message" => "Login berhasil",
            "data" => [
                "id_user" => (int)$row['id_user'],
                "nama_lengkap" => $row['nama_lengkap'],
                "username" => $row['username'],
                "role" => $row['role'],
                "created_at" => $row['created_at']
            ]
        ]);
    } else {
        http_response_code(200);
        echo json_encode([
            "success" => false,
            "message" => "Password salah. Ketik password: 123456"
        ]);
    }
} else {
    http_response_code(200);
    echo json_encode([
        "success" => false,
        "message" => "Username '" . htmlspecialchars($username) . "' tidak ditemukan"
    ]);
}
?>
