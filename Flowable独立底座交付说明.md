# Flowable 独立底座交付说明

本文档用于三人并行开发前统一 Flowable 流程底座约定。建设单位端、专家端、厅主管端都必须依赖同一套流程 Key、流程变量、接口和状态规则，避免各自开发时出现变量名不一致、接口重复封装、流程状态无法对齐的问题。

## 1. 底座定位

Flowable 必须作为独立底座先完成，不拆散到三个角色功能里分别实现。

Flowable 负责人统一负责：

- 流程定义 Key
- 流程变量命名
- 启动流程接口
- 审批接口
- 退回接口
- 当前待办查询接口
- 已办查询接口
- 项目状态回写规则

三个角色负责人只调用 Flowable 底座接口，不自行新建流程定义、不自定义另一套变量名。

## 2. 统一流程定义

统一流程 Key：

```text
approval_project_init
```

流程名称：

```text
项目立项审批流程
```

当前已验证部署版本：

```text
approval_project_init:2
```

后续代码中不要写死完整流程定义 ID，例如不要固定写 `approval_project_init:2:xxxx`。业务代码应按流程 Key 查询最新可用版本，或由前端从流程列表中选择部署后的定义 ID。

## 3. 主要流程节点

| 节点 Key | 节点名称 | 办理角色 | 说明 |
|---|---|---|---|
| `submit_application` | 建设单位提交申报 | 建设单位 | 启动流程后自动完成到厅主管受理 |
| `management_accept` | 厅主管受理申报 | 厅主管 | 决定通过或退回补正 |
| `construction_supplement` | 建设单位补正材料 | 建设单位 | 厅主管退回后建设单位修改材料 |
| `start_feasibility_review` | 厅主管发起可研评审 | 厅主管 | 指定专家 |
| `expert_feasibility_review` | 专家可研评审 | 专家 | 多实例专家任务 |
| `summary_feasibility` | 厅主管汇总可研意见 | 厅主管 | 决定可研通过或退回修改 |
| `revise_feasibility` | 建设单位修改可研材料 | 建设单位 | 可研退回后修改 |
| `start_design_review` | 厅主管发起初设评审 | 厅主管 | 指定专家 |
| `expert_design_review` | 专家初设评审 | 专家 | 多实例专家任务 |
| `summary_design` | 厅主管汇总初设意见 | 厅主管 | 决定初设通过或退回修改 |
| `revise_design` | 建设单位修改初设材料 | 建设单位 | 初设退回后修改 |
| `final_decision` | 厅主管最终决策 | 厅主管 | 立项、暂停或终止 |

## 4. 流程变量命名

启动流程时建议传入以下基础变量：

| 变量名 | 含义 | 示例 |
|---|---|---|
| `projectName` | 项目名称 | `高速公路信息化平台建设项目` |
| `projectType` | 项目类型 | `信息化建设` |
| `constructionUnitName` | 建设单位名称 | `信息化项目-建设单位` |
| `applicationDescription` | 申报说明 | `项目立项申报说明` |
| `proposalFileName` | 建议书附件名称 | `proposal.docx` |

系统启动流程时会使用：

| 变量名 | 含义 |
|---|---|
| `initiator` | 流程发起人用户 ID |
| `processStatus` | 流程运行状态，运行中为 `running`，结束后为 `completed` |

厅主管受理节点使用：

| 变量名 | 取值 | 含义 |
|---|---|---|
| `acceptResult` | `PASS` | 受理通过，进入可研评审 |
| `acceptResult` | `RETURN` | 退回建设单位补正材料 |

厅主管发起专家评审时使用：

| 变量名 | 类型 | 含义 |
|---|---|---|
| `expertUserIds` | 数组 | 指定专家用户 ID 列表，例如 `["102"]` |
| `expertUserId` | 单个值 | Flowable 多实例内部变量，由 `expertUserIds` 自动展开 |

专家评审意见可使用：

| 变量名 | 建议取值 | 含义 |
|---|---|---|
| `expertFeasibilityOpinion` | `PASS` / `RETURN` | 专家可研评审意见 |
| `expertDesignOpinion` | `PASS` / `RETURN` | 专家初设评审意见 |

厅主管汇总节点使用：

| 变量名 | 取值 | 含义 |
|---|---|---|
| `feasibilityResult` | `PASS` | 可研通过，进入初设评审 |
| `feasibilityResult` | `RETURN` | 退回建设单位修改可研材料 |
| `designResult` | `PASS` | 初设通过，进入最终决策 |
| `designResult` | `RETURN` | 退回建设单位修改初设材料 |

最终决策节点使用：

| 变量名 | 取值 | 含义 |
|---|---|---|
| `decision` | `APPROVE` | 立项结束 |
| `decision` | `SUSPEND` | 暂停结束 |
| `decision` | `TERMINATE` | 终止结束 |

## 5. 统一接口

以下接口均通过网关访问，前端请求前缀按项目现有配置走 `/dev-api`，网关实际路由为 `/flowable/**`。

### 5.1 启动流程接口

```http
POST /flowable/process/start/{processDefId}
```

请求体示例：

```json
{
  "projectName": "测试项目",
  "projectType": "信息化建设",
  "constructionUnitName": "信息化项目-建设单位",
  "applicationDescription": "项目立项申报说明",
  "proposalFileName": "proposal.docx"
}
```

说明：

- `{processDefId}` 来自流程列表或部署信息。
- 不建议前端写死完整流程定义 ID。
- 建设单位端负责调用该接口发起申报。

### 5.2 审批通过接口

```http
POST /flowable/task/complete
```

请求体示例：

```json
{
  "taskId": "当前任务ID",
  "procInsId": "流程实例ID",
  "comment": "审批意见",
  "variables": {
    "acceptResult": "PASS"
  }
}
```

不同节点需要传不同变量：

| 当前节点 | 必传变量 |
|---|---|
| `management_accept` | `acceptResult` |
| `start_feasibility_review` | `expertUserIds` |
| `summary_feasibility` | `feasibilityResult` |
| `start_design_review` | `expertUserIds` |
| `summary_design` | `designResult` |
| `final_decision` | `decision` |

### 5.3 退回接口

当前流程模型中，业务退回优先通过 `/flowable/task/complete` 携带结果变量完成。

受理退回示例：

```json
{
  "taskId": "当前任务ID",
  "procInsId": "流程实例ID",
  "comment": "材料不完整，退回补正",
  "variables": {
    "acceptResult": "RETURN"
  }
}
```

可研退回示例：

```json
{
  "taskId": "当前任务ID",
  "procInsId": "流程实例ID",
  "comment": "可研材料需修改",
  "variables": {
    "feasibilityResult": "RETURN"
  }
}
```

初设退回示例：

```json
{
  "taskId": "当前任务ID",
  "procInsId": "流程实例ID",
  "comment": "初设方案需修改",
  "variables": {
    "designResult": "RETURN"
  }
}
```

若后续需要任意节点退回到指定历史节点，再使用平台已有接口：

```http
POST /flowable/task/return
```

但项目立项主流程优先采用变量分支退回，便于状态回写。

### 5.4 当前待办查询接口

```http
GET /flowable/process/todoList?pageNum=1&pageSize=10
```

返回数据中重点字段：

| 字段 | 含义 |
|---|---|
| `taskId` | 当前任务 ID |
| `taskName` | 当前任务名称 |
| `taskDefKey` | 当前节点 Key |
| `procInsId` | 流程实例 ID |
| `procDefId` | 流程定义 ID |
| `procDefName` | 流程名称 |
| `category` | 流程分类 |
| `procVars` | 当前流程变量 |
| `startUserId` | 发起人 ID |
| `startUserName` | 发起人名称 |

各角色只会查到自己可办理的任务：

- 建设单位：补正、修改材料等任务。
- 专家：专家评审任务。
- 厅主管：受理、发起评审、汇总意见、最终决策任务。

### 5.5 已办查询接口

```http
GET /flowable/process/finishedList?pageNum=1&pageSize=10
```

用于各角色查看自己已经办理过的任务记录。

### 5.6 流程详情接口

```http
GET /flowable/process/detail?procInsId={procInsId}&taskId={taskId}
```

用于办理页展示表单、流程图、审批历史和当前任务上下文。

## 6. 项目状态回写规则

业务表 `approval_project.status` 建议按以下规则回写。Flowable 负责人需要在任务完成后，或业务服务封装审批接口时统一处理，避免三个角色分别写状态。

| 流程节点/动作 | 建议状态 |
|---|---|
| 保存草稿 | `DRAFT` |
| 启动流程成功 | `SUBMITTED` |
| 厅主管受理通过，进入可研评审 | `FEASIBILITY_REVIEW` |
| 厅主管受理退回 | `FEASIBILITY_RETURNED` 或按业务显示为补正中 |
| 可研汇总退回 | `FEASIBILITY_RETURNED` |
| 可研汇总通过，进入初设评审 | `DESIGN_REVIEW` |
| 初设汇总退回 | `DESIGN_RETURNED` |
| 最终决策立项 | `APPROVED` |
| 最终决策暂停 | `SUSPENDED` |
| 最终决策终止 | `TERMINATED` |
| 后续归档 | `ARCHIVED` |

同时建议回写：

| 字段 | 回写内容 |
|---|---|
| `process_instance_id` | 流程实例 ID |
| `current_task_id` | 当前任务 ID |
| `stage` | 当前阶段，例如 `ACCEPT`、`FEASIBILITY`、`DESIGN`、`DECISION` |
| `approval_result` | 最近一次审批结果 |
| `approval_comment` | 最近一次审批意见 |
| `update_by` / `update_time` | 当前办理人和办理时间 |

## 7. 三个角色如何接入

### 建设单位端

建设单位端只需要关注：

- 项目申报表单保存。
- 调用启动流程接口。
- 查询自己的待办。
- 办理 `construction_supplement`、`revise_feasibility`、`revise_design`。
- 查看自己发起的项目状态。

不要在建设单位端直接决定专家、流程分支或最终状态。

### 专家端

专家端只需要关注：

- 查询自己的待办。
- 办理 `expert_feasibility_review`。
- 办理 `expert_design_review`。
- 填写专家评审意见。
- 查看已办评审记录。

专家端不要直接回写项目最终状态，只提交评审意见和完成任务。

### 厅主管端

厅主管端负责：

- 办理 `management_accept`。
- 发起可研评审并指定专家。
- 汇总可研意见。
- 发起初设评审并指定专家。
- 汇总初设意见。
- 最终决策。
- 看板统计和项目状态总览。

厅主管端是流程推进的主控端，但具体状态写入仍应走统一服务封装。

## 8. 已验证结果

当前底座已验证：

- `approval_project_init` 流程已部署。
- 项目立项申报表已绑定开始事件。
- 建设单位账号可启动流程。
- 厅主管账号可收到受理待办。
- 厅主管受理通过后可进入可研评审。
- 厅主管可指定专家 `102`。
- 专家账号可收到并完成可研/初设评审。
- 厅主管可汇总可研/初设意见。
- 厅主管最终决策 `APPROVE` 后流程结束。
- 厅主管受理退回后，建设单位可收到 `construction_supplement` 补正待办。

测试账号：

| 角色 | 用户名 | 密码 |
|---|---|---|
| 厅主管 | `DigitProj-Management` | `admin123` |
| 建设单位 | `DigitProj-ConsUnit` | `admin123` |
| 专家 | `DigitProj-Expert` | `admin123` |

## 9. 后续开发注意事项

- 所有角色功能必须使用同一个流程 Key：`approval_project_init`。
- 所有流程变量必须使用本文档中的统一命名。
- 页面可以封装不同按钮，但底层仍调用统一 Flowable 接口。
- 项目状态回写必须集中处理，不允许三个角色各写一套状态规则。
- 专家选择必须传 `expertUserIds` 数组。
- 待办查询必须带分页参数：`pageNum`、`pageSize`。
- 新增流程版本后，必须重新跑一遍主线和退回分支。

