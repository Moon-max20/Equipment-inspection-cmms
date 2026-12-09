USE zhiwei;

-- 工单 SLA 升级标记（已有库执行一次）
ALTER TABLE work_order ADD COLUMN sla_escalated TINYINT NOT NULL DEFAULT 0;
ALTER TABLE work_order ADD KEY idx_wo_sla (sla_escalated, sla_due_time);

-- 通知中心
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
