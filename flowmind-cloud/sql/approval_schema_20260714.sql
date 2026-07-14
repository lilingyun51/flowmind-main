-- ------------------------------------------------------------
-- Traffic information project approval schema
-- Stage 1 database baseline for RuoYi Cloud + Flowable integration.
-- Execute against the business database used by ruoyi-approval.
-- ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS `approval_project` (
  `project_id` bigint NOT NULL AUTO_INCREMENT COMMENT '项目ID',
  `project_code` varchar(64) NOT NULL COMMENT '项目编码',
  `project_name` varchar(200) NOT NULL COMMENT '项目名称',
  `project_type` varchar(64) DEFAULT '' COMMENT '项目类型',
  `construction_unit_id` bigint DEFAULT NULL COMMENT '建设单位ID',
  `construction_unit_name` varchar(200) DEFAULT '' COMMENT '建设单位名称',
  `applicant_user_id` bigint DEFAULT NULL COMMENT '申报人ID',
  `applicant_user_name` varchar(64) DEFAULT '' COMMENT '申报人名称',
  `status` varchar(32) NOT NULL DEFAULT 'DRAFT' COMMENT '项目状态',
  `stage` varchar(32) DEFAULT '' COMMENT '当前阶段',
  `process_instance_id` varchar(64) DEFAULT '' COMMENT 'Flowable流程实例ID',
  `current_task_id` varchar(64) DEFAULT '' COMMENT '当前任务ID',
  `approval_result` varchar(32) DEFAULT '' COMMENT '最终审批结果',
  `approval_comment` varchar(1000) DEFAULT '' COMMENT '最终审批意见',
  `dept_id` bigint DEFAULT NULL COMMENT '数据权限部门ID',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  PRIMARY KEY (`project_id`),
  UNIQUE KEY `uk_approval_project_code` (`project_code`),
  KEY `idx_approval_project_status` (`status`),
  KEY `idx_approval_project_stage` (`stage`),
  KEY `idx_approval_project_dept_id` (`dept_id`),
  KEY `idx_approval_project_proc_inst` (`process_instance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目立项主表';

CREATE TABLE IF NOT EXISTS `approval_project_material` (
  `material_id` bigint NOT NULL AUTO_INCREMENT COMMENT '材料ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `material_type` varchar(64) NOT NULL COMMENT '材料类型',
  `material_name` varchar(200) NOT NULL COMMENT '材料名称',
  `file_id` varchar(64) DEFAULT '' COMMENT '文件服务ID',
  `file_name` varchar(255) DEFAULT '' COMMENT '文件名称',
  `file_url` varchar(500) DEFAULT '' COMMENT '文件访问地址',
  `file_size` bigint DEFAULT 0 COMMENT '文件大小',
  `version_no` int DEFAULT 1 COMMENT '版本号',
  `stage` varchar(32) DEFAULT '' COMMENT '所属阶段',
  `uploaded_by` varchar(64) DEFAULT '' COMMENT '上传人',
  `uploaded_time` datetime DEFAULT NULL COMMENT '上传时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  PRIMARY KEY (`material_id`),
  KEY `idx_approval_material_project_id` (`project_id`),
  KEY `idx_approval_material_type` (`material_type`),
  KEY `idx_approval_material_stage` (`stage`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目立项材料表';

CREATE TABLE IF NOT EXISTS `approval_template` (
  `template_id` bigint NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  `template_name` varchar(200) NOT NULL COMMENT '模板名称',
  `template_type` varchar(64) NOT NULL COMMENT '模板类型',
  `template_content` longtext COMMENT '模板内容',
  `version_no` int DEFAULT 1 COMMENT '版本号',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  PRIMARY KEY (`template_id`),
  KEY `idx_approval_template_type` (`template_type`),
  KEY `idx_approval_template_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目立项申报模板表';

CREATE TABLE IF NOT EXISTS `approval_review_opinion` (
  `opinion_id` bigint NOT NULL AUTO_INCREMENT COMMENT '意见ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `task_id` varchar(64) DEFAULT '' COMMENT 'Flowable任务ID',
  `process_instance_id` varchar(64) DEFAULT '' COMMENT 'Flowable流程实例ID',
  `stage` varchar(32) NOT NULL COMMENT '评审阶段',
  `expert_user_id` bigint DEFAULT NULL COMMENT '专家用户ID',
  `expert_user_name` varchar(64) DEFAULT '' COMMENT '专家姓名',
  `opinion_result` varchar(32) DEFAULT '' COMMENT '评审结论',
  `opinion_content` text COMMENT '评审意见',
  `submitted_time` datetime DEFAULT NULL COMMENT '提交时间',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`opinion_id`),
  KEY `idx_approval_opinion_project_id` (`project_id`),
  KEY `idx_approval_opinion_task_id` (`task_id`),
  KEY `idx_approval_opinion_expert_user_id` (`expert_user_id`),
  KEY `idx_approval_opinion_stage` (`stage`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目立项专家评审意见表';

CREATE TABLE IF NOT EXISTS `approval_notice` (
  `notice_id` bigint NOT NULL AUTO_INCREMENT COMMENT '提醒ID',
  `project_id` bigint DEFAULT NULL COMMENT '项目ID',
  `receiver_user_id` bigint NOT NULL COMMENT '接收人ID',
  `receiver_user_name` varchar(64) DEFAULT '' COMMENT '接收人名称',
  `notice_type` varchar(64) NOT NULL COMMENT '提醒类型',
  `notice_title` varchar(200) NOT NULL COMMENT '提醒标题',
  `notice_content` varchar(1000) DEFAULT '' COMMENT '提醒内容',
  `read_status` char(1) DEFAULT '0' COMMENT '阅读状态（0未读 1已读）',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`notice_id`),
  KEY `idx_approval_notice_receiver` (`receiver_user_id`),
  KEY `idx_approval_notice_read_status` (`read_status`),
  KEY `idx_approval_notice_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目立项业务提醒表';

CREATE TABLE IF NOT EXISTS `approval_project_milestone` (
  `milestone_id` bigint NOT NULL AUTO_INCREMENT COMMENT '里程碑ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `stage` varchar(32) NOT NULL COMMENT '阶段',
  `plan_time` datetime DEFAULT NULL COMMENT '计划时间',
  `actual_time` datetime DEFAULT NULL COMMENT '实际时间',
  `warning_level` varchar(16) DEFAULT 'GREEN' COMMENT '预警等级（GREEN/YELLOW/RED）',
  `warning_message` varchar(500) DEFAULT '' COMMENT '预警说明',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`milestone_id`),
  KEY `idx_approval_milestone_project_id` (`project_id`),
  KEY `idx_approval_milestone_stage` (`stage`),
  KEY `idx_approval_milestone_warning_level` (`warning_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目立项里程碑和预警表';
