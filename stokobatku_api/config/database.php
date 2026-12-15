<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");
header("Content-Type: application/json; charset=UTF-8");

class Database {
    private $host = "127.0.0.1";
    private $db_name = "stok_obatku";
    private $username = "root";
    private $password = "";
    public $conn;

    public function getConnection() {
        $this->conn = null;
        try {
            // Coba koneksi MySQL port 3306 standar
            $this->conn = new PDO(
                "mysql:host=" . $this->host . ";port=3306;dbname=" . $this->db_name . ";charset=utf8",
                $this->username,
                $this->password,
                [
                    PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
                    PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC
                ]
            );
        } catch(PDOException $exception) {
            try {
                // Fallback otomatis coba port 3307 (jika XAMPP MySQL Anda menggunakan port 3307)
                $this->conn = new PDO(
                    "mysql:host=" . $this->host . ";port=3307;dbname=" . $this->db_name . ";charset=utf8",
                    $this->username,
                    $this->password,
                    [
                        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
                        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC
                    ]
                );
            } catch(PDOException $e2) {
                http_response_code(200);
                echo json_encode([
                    "success" => false,
                    "message" => "Database MySQL Mati! Buka XAMPP Control Panel dan klik 'Start' pada MySQL."
                ]);
                exit();
            }
        }
        return $this->conn;
    }
}
?>
