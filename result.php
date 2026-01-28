<?php
header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: POST');
header('Access-Control-Allow-Headers: Content-Type');

// Database configuration (uncomment and configure if needed)
/*
$servername = "localhost";
$username = "root";
$password = "";
$dbname = "quiz_db";

// Create connection
$conn = new mysqli($servername, $username, $password, $dbname);

// Check connection
if ($conn->connect_error) {
    die(json_encode(['success' => false, 'message' => 'Connection failed: ' . $conn->connect_error]));
}
*/

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    // Get POST data
    $score = isset($_POST['score']) ? intval($_POST['score']) : 0;
    $total = isset($_POST['total']) ? intval($_POST['total']) : 0;
    $percentage = isset($_POST['percentage']) ? floatval($_POST['percentage']) : 0;
    $answers = isset($_POST['answers']) ? $_POST['answers'] : '[]';
    
    // Get current timestamp
    $timestamp = date('Y-m-d H:i:s');
    
    // Get user IP address
    $ip_address = $_SERVER['REMOTE_ADDR'];
    
    // Prepare result data
    $result = [
        'score' => $score,
        'total' => $total,
        'percentage' => $percentage,
        'answers' => $answers,
        'timestamp' => $timestamp,
        'ip_address' => $ip_address
    ];
    
    // Save to file (if database is not configured)
    $filename = 'quiz_results.json';
    $current_data = [];
    
    if (file_exists($filename)) {
        $current_data = json_decode(file_get_contents($filename), true);
        if (!is_array($current_data)) {
            $current_data = [];
        }
    }
    
    $current_data[] = $result;
    file_put_contents($filename, json_encode($current_data, JSON_PRETTY_PRINT));
    
    /*
    // Save to database (uncomment if database is configured)
    $stmt = $conn->prepare("INSERT INTO quiz_results (score, total_questions, percentage, answers, ip_address, submitted_at) VALUES (?, ?, ?, ?, ?, ?)");
    $stmt->bind_param("iidsss", $score, $total, $percentage, $answers, $ip_address, $timestamp);
    
    if ($stmt->execute()) {
        echo json_encode([
            'success' => true,
            'message' => 'Results saved successfully',
            'id' => $conn->insert_id
        ]);
    } else {
        echo json_encode([
            'success' => false,
            'message' => 'Error saving results: ' . $stmt->error
        ]);
    }
    
    $stmt->close();
    $conn->close();
    */
    
    // Response when using file storage
    echo json_encode([
        'success' => true,
        'message' => 'Results saved successfully to file',
        'data' => $result
    ]);
    
} else {
    echo json_encode([
        'success' => false,
        'message' => 'Invalid request method'
    ]);
}
?>
