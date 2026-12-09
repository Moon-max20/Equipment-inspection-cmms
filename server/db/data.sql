USE zhiwei;
SET NAMES utf8mb4;

INSERT INTO equipment (code, name, category, area, owner, health_score, status, last_inspection_time) VALUES
('EQ-1024','数控车床 CK-6150','机加工','一号车间','李工',94,'运行中',DATE_SUB(NOW(), INTERVAL 1 HOUR)),
('EQ-1088','空压机 GA-75','动力设备','动力站','王工',86,'运行中',DATE_SUB(NOW(), INTERVAL 2 HOUR)),
('EQ-1132','注塑机 HT-160','成型设备','二号车间','陈工',72,'待保养',DATE_SUB(NOW(), INTERVAL 1 DAY)),
('EQ-1176','激光切割机 LF-3015','切割设备','三号车间','赵工',61,'异常',DATE_SUB(NOW(), INTERVAL 1 DAY)),
('EQ-1203','叉车 FD-30','仓储设备','仓储区','孙工',88,'运行中',DATE_SUB(NOW(), INTERVAL 2 DAY)),
('EQ-1247','数控铣床 XK-850','机加工','一号车间','周工',79,'待保养',DATE_SUB(NOW(), INTERVAL 2 DAY)),
('EQ-1290','冷却塔 CT-200','动力设备','动力站','王工',91,'运行中',DATE_SUB(NOW(), INTERVAL 3 DAY)),
('EQ-1315','折弯机 WC-100','成型设备','二号车间','陈工',83,'运行中',DATE_SUB(NOW(), INTERVAL 3 DAY));

INSERT INTO inspection_plan (name, cycle, progress, next_time, owner, task_count, done_count) VALUES
('一号车间日常巡检','每日',86,'今天 16:00','李工',24,21),
('动力站周度点检','每周',64,'明天 09:00','王工',18,12),
('二号车间月度保养','每月',42,'12-12 10:00','陈工',32,13),
('仓储设备安全巡检','每日',100,'已完成','孙工',12,12);

INSERT INTO inspection_task (code, plan_name, device_code, item, status, owner, plan_time) VALUES
('IT-2041','一号车间日常巡检','EQ-1024','主轴温度、油压','已完成','李工','09:20'),
('IT-2042','动力站周度点检','EQ-1088','排气压力、滤芯','执行中','王工','10:05'),
('IT-2043','一号车间日常巡检','EQ-1247','导轨润滑、精度','待执行','周工','14:00'),
('IT-2044','二号车间月度保养','EQ-1132','液压系统、温控','待执行','陈工','15:30'),
('IT-2045','仓储设备安全巡检','EQ-1203','电池、制动、轮胎','已完成','孙工','08:40');

INSERT INTO work_order (code, title, device_code, priority, status, owner, sla_minutes, sla_due_time, created_at) VALUES
('WO-20261206-018','激光切割机温度报警','EQ-1176','紧急','处理中','陈工',240,DATE_ADD(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 40 MINUTE)),
('WO-20261206-017','注塑机液压油更换','EQ-1132','高','待接单','待分配',240,DATE_ADD(NOW(), INTERVAL 3 HOUR),DATE_SUB(NOW(), INTERVAL 50 MINUTE)),
('WO-20261206-016','空压机异响排查','EQ-1088','中','待验收','王工',480,DATE_ADD(NOW(), INTERVAL 4 HOUR),DATE_SUB(NOW(), INTERVAL 3 HOUR)),
('WO-20261206-015','数控车床刀塔校准','EQ-1024','中','已完成','李工',480,DATE_SUB(NOW(), INTERVAL 20 MINUTE),DATE_SUB(NOW(), INTERVAL 5 HOUR)),
('WO-20261206-014','叉车电池组检测','EQ-1203','低','已取消','赵工',480,NULL,DATE_SUB(NOW(), INTERVAL 6 HOUR)),
('WO-20261205-013','冷却塔风扇异响','EQ-1290','高','处理中','王工',240,DATE_SUB(NOW(), INTERVAL 30 MINUTE),DATE_SUB(NOW(), INTERVAL 20 MINUTE)),
('WO-20261205-012','铣床主轴精度校验','EQ-1247','中','待分配','待分配',480,DATE_ADD(NOW(), INTERVAL 5 HOUR),DATE_SUB(NOW(), INTERVAL 1 DAY)),
('WO-20261205-011','折弯机模具更换','EQ-1315','低','待验收','陈工',480,DATE_ADD(NOW(), INTERVAL 6 HOUR),DATE_SUB(NOW(), INTERVAL 1 DAY)),
('WO-20261204-010','空压机滤芯更换','EQ-1088','低','已完成','王工',480,DATE_SUB(NOW(), INTERVAL 600 MINUTE),DATE_SUB(NOW(), INTERVAL 2 DAY)),
('WO-20261204-009','激光切割机镜片清洁','EQ-1176','高','驳回','赵工',240,DATE_SUB(NOW(), INTERVAL 120 MINUTE),DATE_SUB(NOW(), INTERVAL 2 DAY)),
('WO-20261203-008','叉车轮胎检查','EQ-1203','低','待分配','待分配',480,DATE_ADD(NOW(), INTERVAL 8 HOUR),DATE_SUB(NOW(), INTERVAL 3 DAY)),
('WO-20261203-007','注塑机温控模块检修','EQ-1132','紧急','处理中','陈工',240,DATE_ADD(NOW(), INTERVAL 45 MINUTE),DATE_SUB(NOW(), INTERVAL 3 DAY));

INSERT INTO spare_part (code, name, spec, stock, safety_stock, unit, price, status) VALUES
('SP-001','轴承 6204','6204-2RS',8,20,'个',32.00,'低库存'),
('SP-002','液压油 L-HM46','18L/桶',26,15,'桶',420.00,'正常'),
('SP-003','激光镜片','D30-F100',4,10,'片',680.00,'低库存'),
('SP-004','空气滤芯','GA75-01',18,12,'个',260.00,'正常'),
('SP-005','同步带','HTD-8M-1200',12,8,'条',180.00,'正常'),
('SP-006','接近开关','LJ12A3-4-Z/BX',3,10,'个',45.00,'低库存');
