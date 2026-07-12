/*
 Navicat MySQL Data Transfer

 Source Server         : sql
 Source Server Type    : MySQL
 Source Server Version : 90400
 Source Host           : localhost:3306
 Source Schema         : material_db

 Target Server Type    : MySQL
 Target Server Version : 90400
 File Encoding         : 65001

 Date: 27/04/2026 18:18:57
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for issue_record
-- ----------------------------
DROP TABLE IF EXISTS `issue_record`;
CREATE TABLE `issue_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '领用记录主键ID',
  `user_id` bigint NOT NULL COMMENT '申请人ID',
  `material_id` bigint NOT NULL COMMENT '物料ID',
  `count` int NOT NULL COMMENT '申请数量',
  `type` varchar(20) DEFAULT 'OUT' COMMENT '类型：IN-入库, OUT-出库',
  `status` int DEFAULT '0' COMMENT '状态：0-申请中, 1-已完成, 2-已拒绝',
  `reason` text COMMENT '申请理由',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '审批/更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='出入库申请表';

-- ----------------------------
-- Records of issue_record
-- ----------------------------
BEGIN;
INSERT INTO `issue_record` VALUES (1, 1, 1, 1, 1, '', '2026-04-27 17:56:59', '2026-04-27 17:56:59');
COMMIT;

-- ----------------------------
-- Table structure for material
-- ----------------------------
DROP TABLE IF EXISTS `material`;
CREATE TABLE `material` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '物料主键ID',
  `name` varchar(100) NOT NULL COMMENT '物料名称',
  `code` varchar(50) DEFAULT NULL COMMENT '物料编码',
  `description` text COMMENT '描述',
  `price` decimal(10,2) DEFAULT NULL COMMENT '单价',
  `stock` int DEFAULT '0' COMMENT '库存数量',
  `photo_url` varchar(255) DEFAULT NULL COMMENT '图片地址',
  `supplier_id` bigint DEFAULT NULL COMMENT '供应商ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='物料表';

-- ----------------------------
-- Records of material
-- ----------------------------
BEGIN;
INSERT INTO `material` VALUES (1, '1', '1', '1', 5.00, 0, '', NULL, '2026-04-27 17:55:29');
INSERT INTO `material` VALUES (2, '2', '2', '2', 2.00, 0, '/uploads/9ccee494-5181-48c1-989c-d824831fef26.png', NULL, '2026-04-27 17:55:54');
INSERT INTO `material` VALUES (3, '3', '3', '3', 3.00, 0, '/uploads/d257b3e5-d57a-46be-bf4e-ae60a105e784.png', NULL, '2026-04-27 18:16:34');
COMMIT;

-- ----------------------------
-- Table structure for permission
-- ----------------------------
DROP TABLE IF EXISTS `permission`;
CREATE TABLE `permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `name` varchar(50) NOT NULL COMMENT '权限名称',
  `code` varchar(50) NOT NULL COMMENT '权限标识',
  `type` varchar(20) NOT NULL COMMENT '权限类型：MENU-菜单, BUTTON-按钮',
  `parent_id` bigint DEFAULT '0' COMMENT '父级权限ID',
  `path` varchar(100) DEFAULT NULL COMMENT '路由路径',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `sort` int DEFAULT '0' COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=35 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='权限表';

-- ----------------------------
-- Records of permission
-- ----------------------------
BEGIN;
INSERT INTO `permission` VALUES (1, '首页', 'menu:home', 'MENU', 0, '/dashboard/home', 'fas fa-home', 1, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (2, '物料管理', 'menu:material', 'MENU', 0, '/dashboard/material', 'fas fa-box', 2, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (3, '供应商管理', 'menu:supplier', 'MENU', 0, '/dashboard/supplier', 'fas fa-truck', 3, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (4, '采购管理', 'menu:purchase', 'MENU', 0, '/dashboard/purchase', 'fas fa-file-invoice', 4, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (5, '库存管理', 'menu:stock', 'MENU', 0, '/dashboard/stock', 'fas fa-chart-line', 5, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (6, '领用管理', 'menu:issue', 'MENU', 0, '/dashboard/issue', 'fas fa-hand-peace', 6, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (7, '用户管理', 'menu:user', 'MENU', 0, '/dashboard/user', 'fas fa-users', 7, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (8, '角色管理', 'menu:role', 'MENU', 0, '/dashboard/role', 'fas fa-key', 8, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (9, '查看物料', 'material:view', 'BUTTON', 2, NULL, NULL, 1, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (10, '新增物料', 'material:add', 'BUTTON', 2, NULL, NULL, 2, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (11, '编辑物料', 'material:edit', 'BUTTON', 2, NULL, NULL, 3, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (12, '删除物料', 'material:delete', 'BUTTON', 2, NULL, NULL, 4, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (13, '查看供应商', 'supplier:view', 'BUTTON', 3, NULL, NULL, 1, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (14, '新增供应商', 'supplier:add', 'BUTTON', 3, NULL, NULL, 2, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (15, '编辑供应商', 'supplier:edit', 'BUTTON', 3, NULL, NULL, 3, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (16, '删除供应商', 'supplier:delete', 'BUTTON', 3, NULL, NULL, 4, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (17, '查看采购单', 'purchase:view', 'BUTTON', 4, NULL, NULL, 1, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (18, '新建采购单', 'purchase:add', 'BUTTON', 4, NULL, NULL, 2, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (19, '采购入库', 'purchase:inbound', 'BUTTON', 4, NULL, NULL, 3, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (20, '取消采购单', 'purchase:cancel', 'BUTTON', 4, NULL, NULL, 4, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (21, '查看库存', 'stock:view', 'BUTTON', 5, NULL, NULL, 1, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (22, '查看流水', 'stock:flow', 'BUTTON', 5, NULL, NULL, 2, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (23, '查看领用记录', 'issue:view', 'BUTTON', 6, NULL, NULL, 1, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (24, '创建领用', 'issue:create', 'BUTTON', 6, NULL, NULL, 2, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (25, '审批领用', 'issue:approve', 'BUTTON', 6, NULL, NULL, 3, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (26, '查看用户', 'user:view', 'BUTTON', 7, NULL, NULL, 1, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (27, '新增用户', 'user:add', 'BUTTON', 7, NULL, NULL, 2, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (28, '编辑用户', 'user:edit', 'BUTTON', 7, NULL, NULL, 3, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (29, '删除用户', 'user:delete', 'BUTTON', 7, NULL, NULL, 4, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (30, '重置密码', 'user:resetpwd', 'BUTTON', 7, NULL, NULL, 5, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (31, '查看角色', 'role:view', 'BUTTON', 8, NULL, NULL, 1, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (32, '新增角色', 'role:add', 'BUTTON', 8, NULL, NULL, 2, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (33, '编辑角色', 'role:edit', 'BUTTON', 8, NULL, NULL, 3, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (34, '删除角色', 'role:delete', 'BUTTON', 8, NULL, NULL, 4, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (35, '物料出入库申请', 'menu:apply', 'MENU', 0, '/dashboard/apply', 'fas fa-file-export', 9, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (36, '发起申请', 'apply:create', 'BUTTON', 35, NULL, NULL, 1, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (37, '查看申请', 'apply:view', 'BUTTON', 35, NULL, NULL, 2, '2026-04-27 14:36:27');
INSERT INTO `permission` VALUES (38, '审批申请', 'apply:approve', 'BUTTON', 35, NULL, NULL, 3, '2026-04-27 14:36:27');
COMMIT;

-- ----------------------------
-- Table structure for purchase_order
-- ----------------------------
DROP TABLE IF EXISTS `purchase_order`;
CREATE TABLE `purchase_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '采购单主键ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单编号',
  `supplier_id` bigint DEFAULT NULL COMMENT '供应商ID',
  `material_id` bigint DEFAULT NULL COMMENT '物料ID',
  `quantity` int DEFAULT NULL COMMENT '采购数量',
  `price` decimal(10,2) DEFAULT NULL COMMENT '采购单价',
  `status` int DEFAULT '0' COMMENT '状态：0-待审核, 1-已审核, 2-已入库, 3-已取消',
  `remark` text COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `order_no` (`order_no`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='采购单表';

-- ----------------------------
-- Records of purchase_order
-- ----------------------------
BEGIN;
INSERT INTO `purchase_order` VALUES (1, 'PO1777283777410', 1, 1, 2, 2.00, 2, '', '2026-04-27 17:56:17', '2026-04-27 17:56:17');
INSERT INTO `purchase_order` VALUES (2, 'PO1777284821653', 1, 2, 13, 2.00, 2, '', '2026-04-27 18:13:42', '2026-04-27 18:13:42');
INSERT INTO `purchase_order` VALUES (3, 'PO1777284937012', 1, 1, 4, 5.00, 0, '', '2026-04-27 18:15:37', '2026-04-27 18:15:37');
COMMIT;

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色主键ID',
  `name` varchar(50) NOT NULL COMMENT '角色名称',
  `code` varchar(50) NOT NULL COMMENT '角色标识',
  `description` text COMMENT '角色描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色表';

-- ----------------------------
-- Records of role
-- ----------------------------
BEGIN;
INSERT INTO `role` VALUES (1, '超级管理员', 'ADMIN', '拥有所有权限，管理整个系统', '2026-04-27 14:36:27');
INSERT INTO `role` VALUES (2, '仓库管理员', 'WAREHOUSE_ADMIN', '负责仓库管理，产品出入库登记、审批和库存管理', '2026-04-27 14:36:27');
INSERT INTO `role` VALUES (3, '普通用户', 'USER', '普通员工，可查询库存、发起出入库申请', '2026-04-27 14:36:27');
COMMIT;

-- ----------------------------
-- Table structure for role_permission
-- ----------------------------
DROP TABLE IF EXISTS `role_permission`;
CREATE TABLE `role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `role_permission` (`role_id`,`permission_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色权限关联表';

-- ----------------------------
-- Records of role_permission
-- ----------------------------
BEGIN;
INSERT INTO `role_permission` VALUES (8, 1, 1);
INSERT INTO `role_permission` VALUES (10, 1, 2);
INSERT INTO `role_permission` VALUES (14, 1, 3);
INSERT INTO `role_permission` VALUES (11, 1, 4);
INSERT INTO `role_permission` VALUES (13, 1, 5);
INSERT INTO `role_permission` VALUES (9, 1, 6);
INSERT INTO `role_permission` VALUES (15, 1, 7);
INSERT INTO `role_permission` VALUES (12, 1, 8);
INSERT INTO `role_permission` VALUES (7, 1, 9);
INSERT INTO `role_permission` VALUES (4, 1, 10);
INSERT INTO `role_permission` VALUES (6, 1, 11);
INSERT INTO `role_permission` VALUES (5, 1, 12);
INSERT INTO `role_permission` VALUES (29, 1, 13);
INSERT INTO `role_permission` VALUES (26, 1, 14);
INSERT INTO `role_permission` VALUES (28, 1, 15);
INSERT INTO `role_permission` VALUES (27, 1, 16);
INSERT INTO `role_permission` VALUES (19, 1, 17);
INSERT INTO `role_permission` VALUES (16, 1, 18);
INSERT INTO `role_permission` VALUES (18, 1, 19);
INSERT INTO `role_permission` VALUES (17, 1, 20);
INSERT INTO `role_permission` VALUES (25, 1, 21);
INSERT INTO `role_permission` VALUES (24, 1, 22);
INSERT INTO `role_permission` VALUES (3, 1, 23);
INSERT INTO `role_permission` VALUES (2, 1, 24);
INSERT INTO `role_permission` VALUES (1, 1, 25);
INSERT INTO `role_permission` VALUES (34, 1, 26);
INSERT INTO `role_permission` VALUES (30, 1, 27);
INSERT INTO `role_permission` VALUES (32, 1, 28);
INSERT INTO `role_permission` VALUES (31, 1, 29);
INSERT INTO `role_permission` VALUES (33, 1, 30);
INSERT INTO `role_permission` VALUES (23, 1, 31);
INSERT INTO `role_permission` VALUES (20, 1, 32);
INSERT INTO `role_permission` VALUES (22, 1, 33);
INSERT INTO `role_permission` VALUES (21, 1, 34);
-- WAREHOUSE_ADMIN 权限
INSERT INTO `role_permission` VALUES (101, 2, 1);
INSERT INTO `role_permission` VALUES (102, 2, 2);
INSERT INTO `role_permission` VALUES (103, 2, 5);
INSERT INTO `role_permission` VALUES (104, 2, 6);
INSERT INTO `role_permission` VALUES (105, 2, 9);
INSERT INTO `role_permission` VALUES (106, 2, 10);
INSERT INTO `role_permission` VALUES (107, 2, 11);
INSERT INTO `role_permission` VALUES (108, 2, 12);
INSERT INTO `role_permission` VALUES (109, 2, 21);
INSERT INTO `role_permission` VALUES (110, 2, 22);
INSERT INTO `role_permission` VALUES (111, 2, 23);
INSERT INTO `role_permission` VALUES (112, 2, 24);
INSERT INTO `role_permission` VALUES (113, 2, 25);
INSERT INTO `role_permission` VALUES (114, 2, 35);
INSERT INTO `role_permission` VALUES (115, 2, 36);
INSERT INTO `role_permission` VALUES (116, 2, 37);
INSERT INTO `role_permission` VALUES (117, 2, 38);
-- USER 权限
INSERT INTO `role_permission` VALUES (118, 3, 1);
INSERT INTO `role_permission` VALUES (119, 3, 5);
INSERT INTO `role_permission` VALUES (120, 3, 6);
INSERT INTO `role_permission` VALUES (121, 3, 9);
INSERT INTO `role_permission` VALUES (122, 3, 21);
INSERT INTO `role_permission` VALUES (123, 3, 22);
INSERT INTO `role_permission` VALUES (124, 3, 35);
INSERT INTO `role_permission` VALUES (125, 3, 36);
INSERT INTO `role_permission` VALUES (126, 3, 37);
COMMIT;

-- ----------------------------
-- Table structure for stock
-- ----------------------------
DROP TABLE IF EXISTS `stock`;
CREATE TABLE `stock` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '库存主键ID',
  `material_id` bigint NOT NULL COMMENT '物料ID',
  `quantity` int DEFAULT '0' COMMENT '当前库存数量',
  `version` int DEFAULT '0' COMMENT '乐观锁版本号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `material_id` (`material_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2048707170941378563 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='库存表';

-- ----------------------------
-- Records of stock
-- ----------------------------
BEGIN;
INSERT INTO `stock` VALUES (2048702863970000898, 1, 1, 1, '2026-04-27 17:56:40', '2026-04-27 17:56:40');
INSERT INTO `stock` VALUES (2048707170941378562, 2, 13, 0, '2026-04-27 18:13:47', '2026-04-27 18:13:47');
COMMIT;

-- ----------------------------
-- Table structure for stock_flow
-- ----------------------------
DROP TABLE IF EXISTS `stock_flow`;
CREATE TABLE `stock_flow` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '流水主键ID',
  `material_id` bigint NOT NULL COMMENT '物料ID',
  `type` varchar(20) NOT NULL COMMENT '类型：IN-入库, OUT-出库',
  `quantity` int NOT NULL COMMENT '变动数量',
  `before_quantity` int DEFAULT '0' COMMENT '变动前库存',
  `after_quantity` int DEFAULT '0' COMMENT '变动后库存',
  `operator_id` bigint DEFAULT NULL COMMENT '操作人ID',
  `operator_name` varchar(50) DEFAULT NULL COMMENT '操作人姓名',
  `order_no` varchar(50) DEFAULT NULL COMMENT '关联单据号（采购单号/领用单号）',
  `remark` text COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_material_id` (`material_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='库存流水表';

-- ----------------------------
-- Records of stock_flow
-- ----------------------------
BEGIN;
INSERT INTO `stock_flow` VALUES (1, 2, 'IN', 13, 0, 13, NULL, '系统', NULL, '采购入库', '2026-04-27 18:13:47');
COMMIT;

-- ----------------------------
-- Table structure for supplier
-- ----------------------------
DROP TABLE IF EXISTS `supplier`;
CREATE TABLE `supplier` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '供应商主键ID',
  `name` varchar(100) NOT NULL COMMENT '供应商名称',
  `contact` varchar(50) DEFAULT NULL COMMENT '联系人',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `remark` text COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='供应商表';

-- ----------------------------
-- Records of supplier
-- ----------------------------
BEGIN;
INSERT INTO `supplier` VALUES (1, '1', '1', '1', '1', '1', '2026-04-27 17:56:06');
COMMIT;

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户主键ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `name` varchar(50) DEFAULT NULL COMMENT '姓名',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `status` varchar(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-启用, DISABLED-禁用',
  `role` varchar(50) DEFAULT NULL COMMENT '角色标识',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

-- ----------------------------
-- Records of user
-- ----------------------------
BEGIN;
INSERT INTO `user` VALUES (1, 'admin', '$2a$10$SquQEotEor0j3eOOO04kSOJyO732he3g7inMWH1dYuuXZxcRSW4pq', '超级管理员', 'Admin', '13800138000', 'ACTIVE', 'ADMIN', '2026-04-27 14:36:27');
INSERT INTO `user` VALUES (2, 'warehouse', '$2a$10$SquQEotEor0j3eOOO04kSOJyO732he3g7inMWH1dYuuXZxcRSW4pq', '仓库管理员', 'Warehouse', '13800138001', 'ACTIVE', 'WAREHOUSE_ADMIN', '2026-04-27 14:36:27');
INSERT INTO `user` VALUES (3, 'user', '$2a$10$SquQEotEor0j3eOOO04kSOJyO732he3g7inMWH1dYuuXZxcRSW4pq', '普通用户', 'User', '13800138002', 'ACTIVE', 'USER', '2026-04-27 14:36:27');
COMMIT;

-- ----------------------------
-- Table structure for user_role
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_role_unique` (`user_id`,`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户角色关联表';

-- ----------------------------
-- Records of user_role
-- ----------------------------
BEGIN;
INSERT INTO `user_role` VALUES (1, 1, 1);
INSERT INTO `user_role` VALUES (2, 2, 2);
INSERT INTO `user_role` VALUES (3, 3, 3);
COMMIT;

SET FOREIGN_KEY_CHECKS = 1;