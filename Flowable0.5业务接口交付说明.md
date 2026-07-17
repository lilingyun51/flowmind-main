# Flowable 0.5 业务接口交付说明

## 1. 交付目标

本阶段把 Flowable 通用流程能力封装到 `ruoyi-approval`，三端页面后续统一调用业务接口，不直接调用 Flowable 通用接口。

统一流程 Key：

```text
approval_project_init
```

统一网关前缀：

```text
/approval-api/**
```

## 2. SQL 执行顺序

新环境至少按顺序执行：

1. `flowmind-cloud/sql/approval_schema_20260714.sql`
2. `flowmind-cloud/sql/approval_menu_role_20260714.sql`
3. `flowmind-cloud/sql/approval_flowable_baseline_20260716.sql`
4. `flowmind-cloud/sql/approval_workflow_api_permission_20260717.sql`

说明：

- `approval_menu_role_20260714.sql` 已修复旧版中文字符串损坏和 `perms` 过长问题。
- `approval_workflow_api_permission_20260717.sql` 只新增按钮级接口权限，可重复执行。
- 已有用户密码不会被脚本重置。

## 3. 流程变量

| 变量名 | 含义 |
| --- | --- |
| `projectId` | 项目 ID |
| `projectCode` | 项目编号 |
| `projectName` | 项目名称 |
| `initiator` | 流程发起人用户 ID |
| `acceptResult` | 主管受理结果：`PASS` / `RETURN` |
| `expertUserIds` | 专家用户 ID 列表，例如 `[102]` |
| `reviewStage` | 专家评审阶段：`FEASIBILITY` / `DESIGN` |
| `feasibilityResult` | 可研汇总结果：`PASS` / `RETURN` |
| `designResult` | 初设汇总结果：`PASS` / `RETURN` |
| `decision` | 最终决策：`APPROVE` / `SUSPEND` / `TERMINATE` |

## 4. 业务接口

### 建设单位提交项目

```http
POST /approval-api/projects/{projectId}/submit
```

权限：

```text
DigitProj-ConsUnit:project:submit
```

请求体：

```json
{
  "comment": "提交项目申报"
}
```

返回：

```json
{
  "processInstanceId": "Flowable流程实例ID"
}
```

### 建设单位补正材料

```http
POST /approval-api/projects/{projectId}/correction
```

权限：

```text
DigitProj-ConsUnit:project:correction
```

请求体：

```json
{
  "taskId": "Flowable任务ID",
  "stage": "ACCEPT",
  "comment": "已补正材料"
}
```

`stage` 可用值：`ACCEPT`、`FEASIBILITY`、`DESIGN`。

### 厅主管受理申报

```http
POST /approval-api/management/projects/{projectId}/accept
```

权限：

```text
DigitProj-Management:project:accept
```

请求体：

```json
{
  "taskId": "Flowable任务ID",
  "acceptResult": "PASS",
  "comment": "同意受理"
}
```

`acceptResult` 可用值：`PASS`、`RETURN`。

### 厅主管发起专家评审

```http
POST /approval-api/management/projects/{projectId}/expert-review/start
```

权限：

```text
DigitProj-Management:expert-review:start
```

请求体：

```json
{
  "taskId": "Flowable任务ID",
  "stage": "FEASIBILITY",
  "expertUserIds": [102],
  "comment": "发起可研评审"
}
```

`stage` 可用值：`FEASIBILITY`、`DESIGN`。

### 专家提交评审意见

```http
POST /approval-api/expert/review-tasks/{taskId}/submit
```

权限：

```text
DigitProj-Expert:review:submit
```

请求体：

```json
{
  "projectId": 1,
  "stage": "FEASIBILITY",
  "opinionResult": "PASS",
  "opinionContent": "同意"
}
```

### 厅主管汇总评审意见

```http
POST /approval-api/management/projects/{projectId}/review-summary
```

权限：

```text
DigitProj-Management:review-summary:submit
```

请求体：

```json
{
  "taskId": "Flowable任务ID",
  "stage": "FEASIBILITY",
  "result": "PASS",
  "comment": "可研评审通过"
}
```

`stage` 可用值：`FEASIBILITY`、`DESIGN`。

`result` 可用值：`PASS`、`RETURN`。

### 厅主管最终决策

```http
POST /approval-api/management/projects/{projectId}/decision
```

权限：

```text
DigitProj-Management:decision:submit
```

请求体：

```json
{
  "taskId": "Flowable任务ID",
  "decision": "APPROVE",
  "comment": "同意立项"
}
```

`decision` 可用值：`APPROVE`、`SUSPEND`、`TERMINATE`。

### 统一任务查询

```http
GET /approval-api/workflow/todo
GET /approval-api/workflow/claim
GET /approval-api/workflow/done
```

查询参数：

```text
pageNum
pageSize
processName
category
```

不传 `category` 时默认查询 `approval_project`。

### 统一签收

```http
POST /approval-api/workflow/tasks/{taskId}/claim
```

## 5. 状态回写规则

| 动作 | status | stage |
| --- | --- | --- |
| 建设单位提交 | `SUBMITTED` | `SUBMITTED` |
| 厅主管受理通过 | `SUBMITTED` | `ACCEPT_PASSED` |
| 厅主管受理退回 | `FEASIBILITY_RETURNED` | `ACCEPT_RETURNED` |
| 发起可研评审 | `FEASIBILITY_REVIEW` | `FEASIBILITY_REVIEW` |
| 可研退回 | `FEASIBILITY_RETURNED` | `FEASIBILITY_SUMMARY_RETURN` |
| 发起初设评审 | `DESIGN_REVIEW` | `DESIGN_REVIEW` |
| 初设退回 | `DESIGN_RETURNED` | `DESIGN_SUMMARY_RETURN` |
| 最终立项 | `APPROVED` | `FINAL_DECISION` |
| 最终暂停 | `SUSPENDED` | `FINAL_DECISION` |
| 最终终止 | `TERMINATED` | `FINAL_DECISION` |

## 6. 后端实现边界

- Flowable 统一由 `ApprovalWorkflowServiceImpl` 封装。
- 三个角色 Controller 后续不要直接写 Flowable 逻辑。
- 任务是否属于当前项目会通过 `process_instance_id` 校验。
- 专家意见写入 `approval_review_opinion`。
- 当前任务 ID 回写到 `approval_project.current_task_id`。

## 7. 已完成验证

本地已验证：

- `ruoyi-flowable` 与 `ruoyi-approval` 编译通过。
- `ruoyi-flowable` 可启动，`/actuator/health` 返回 200。
- `ruoyi-approval` 可启动，`/actuator/health` 返回 200。
- `ruoyi-flowable` 已注册 `/process/startByKey/{processDefKey}`。
- `ruoyi-approval` 已注册 0.5 核心业务接口。
- `approval_menu_role_20260714.sql` 可连续执行两次。
- `approval_workflow_api_permission_20260717.sql` 可连续执行两次。

仍需三端页面配合的真实账号验收：

- 建设单位从页面提交项目后，主管收到 `management_accept`。
- 主管发起专家评审后，专家账号收到评审待办。
- 专家提交意见后，主管收到汇总任务。
- 主管最终 `APPROVE / SUSPEND / TERMINATE` 后，流程实例结束。

## 8. 分支建议

建议先合并：

```text
feature/approval-flowable
```

再从该基线继续并行：

```text
feature/approval-construction
feature/approval-expert
feature/approval-management
```
