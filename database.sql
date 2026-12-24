CREATE DATABASE IF NOT EXISTS society_vms;
USE society_vms;

CREATE TABLE IF NOT EXISTS users (
  user_id INT AUTO_INCREMENT PRIMARY KEY,
  role ENUM('ADMIN','RESIDENT','FAMILY','GUARD') NOT NULL,
  name VARCHAR(60) NOT NULL,
  email VARCHAR(60) NOT NULL UNIQUE,
  phone VARCHAR(10) NOT NULL UNIQUE,
  password VARCHAR(30) COLLATE utf8mb4_bin NOT NULL,
  flat_no VARCHAR(20) NOT NULL DEFAULT '',
  relation VARCHAR(30) NOT NULL DEFAULT '',
  age INT NOT NULL DEFAULT 0,
  resident_id INT NULL,
  is_demo BOOLEAN NOT NULL DEFAULT 0,
  FOREIGN KEY (resident_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS visitors (
  visitor_id INT AUTO_INCREMENT PRIMARY KEY,
  visitor_name VARCHAR(60) NOT NULL,
  visitor_phone VARCHAR(10) NOT NULL UNIQUE,
  visitor_email VARCHAR(60) NOT NULL DEFAULT '',
  id_proof VARCHAR(20) NULL,
  id_number VARCHAR(20) NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS visits (
  visit_id INT AUTO_INCREMENT PRIMARY KEY,
  visitor_id INT NOT NULL,
  resident_id INT NOT NULL,
  purpose VARCHAR(100) NOT NULL DEFAULT '',
  visit_time DATETIME NOT NULL,
  status ENUM('PENDING','APPROVED','REJECTED','CHECKED_IN','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  check_in DATETIME NULL,
  check_out DATETIME NULL,
  visitor_type VARCHAR(80) NOT NULL DEFAULT 'Guest',
  vehicle_no VARCHAR(20) NOT NULL DEFAULT '',
  vehicle_type VARCHAR(20) NOT NULL DEFAULT '',
  decided_by VARCHAR(80) NOT NULL DEFAULT '',
  registered_by VARCHAR(60) NOT NULL DEFAULT '',
  check_in_by VARCHAR(60) NOT NULL DEFAULT '',
  check_out_by VARCHAR(60) NOT NULL DEFAULT '',
  FOREIGN KEY (visitor_id) REFERENCES visitors(visitor_id),
  FOREIGN KEY (resident_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- no foreign key: the history stays even if a guard is removed
CREATE TABLE IF NOT EXISTS guard_log (
  log_id INT AUTO_INCREMENT PRIMARY KEY,
  guard_id INT NOT NULL,
  guard_name VARCHAR(60) NOT NULL,
  login_time DATETIME NOT NULL,
  logout_time DATETIME NULL
);

INSERT IGNORE INTO users(user_id,role,name,email,phone,password,flat_no,relation,age,is_demo) VALUES
 (1,'ADMIN','Admin','admin@society.com','9922589164','123456','','',0,1),
 (2,'RESIDENT','Rahul Sharma','rahul@mail.com','9000000001','1111','A-101','Owner',35,1),
 (3,'GUARD','Ramesh','ramesh@society.com','9000000002','2222','','',40,1);
