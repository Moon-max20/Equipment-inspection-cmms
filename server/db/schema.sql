CREATE DATABASE IF NOT EXISTS zhiwei DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE zhiwei;
SET NAMES utf8mb4;

DROP TABLE IF EXISTS notification;
DROP TABLE IF EXISTS work_order_trace;
DROP TABLE IF EXISTS work_order;
DROP TABLE IF EXISTS inspection_task;
DROP TABLE IF EXISTS inspection_plan;
DROP TABLE IF EXISTS spare_part;
DROP TABLE IF EXISTS equipment;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  real_name VARCHAR(50),
  role VARCHAR(30) NOT NULL DEFAULT 'ADMIN',
  dept_name VARCHAR(50),
  status TINYINT NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE equipment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(32) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL,
  category VARCHAR(50),
  area VARCHAR(50),
  owner VARCHAR(50),
  health_score INT NOT NULL DEFAULT 100,
  status VARCHAR(20) NOT NULL DEFAULT '运行中',
  last_inspection_time DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE inspection_plan (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  cycle VARCHAR(20),
  progress INT NOT NULL DEFAULT 0,
  next_time VARCHAR(50),
  owner VARCHAR(50),
  task_count INT NOT NULL DEFAULT 0,
  done_count INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE inspection_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(32) NOT NULL UNIQUE,
  plan_name VARCHAR(100),
  device_code VARCHAR(32),
  item VARCHAR(100),
  status VARCHAR(20) NOT NULL,
  owner VARCHAR(50),
  plan_time VARCHAR(20),
  KEY idx_task_status (status, plan_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE work_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(32) NOT NULL UNIQUE,
  title VARCHAR(200) NOT NULL,
  device_code VARCHAR(32),
  priority VARCHAR(10) NOT NULL,
  status VARCHAR(20) NOT NULL,
  owner VARCHAR(50),
  sla_minutes INT NOT NULL DEFAULT 240,
  sla_due_time DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  version INT NOT NULL DEFAULT 0,
  sla_escalated TINYINT NOT NULL DEFAULT 0,
  KEY idx_wo_status_created (status, created_at),
  KEY idx_wo_sla (sla_escalated, sla_due_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE work_order_trace (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  from_status VARCHAR(20),
  to_status VARCHAR(20),
  operator VARCHAR(50),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_trace_order (order_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE spare_part (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(32) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL,
  spec VARCHAR(100),
  stock INT NOT NULL DEFAULT 0,
  safety_stock INT NOT NULL DEFAULT 0,
  unit VARCHAR(10),
  price DECIMAL(10,2) NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT '正常'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS notification (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  recipient VARCHAR(50) NOT NULL DEFAULT 'admin',
  title VARCHAR(200) NOT NULL,
  content VARCHAR(500),
  type VARCHAR(30) NOT NULL DEFAULT 'SYSTEM',
  read_flag TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_notification_recipient (recipient, read_flag, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
