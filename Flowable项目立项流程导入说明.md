# Flowable 项目立项流程导入说明

## 背景

仓库中已经包含项目立项审批 BPMN 文件：

`flowmind-cloud/ruoyi-modules/ruoyi-flowable/src/main/resources/bpmn/approval_project_init.bpmn20.xml`

但是 BPMN 文件只是源码文件，不会自动出现在后台的“流程分类”“流程模型”“部署管理”页面中。后台页面展示的数据来自本地数据库，所以每个人下载源码后，都需要先完成数据库初始化，再在 Flowable 后台导入或部署流程模型。

## 必须统一的流程信息

- 流程分类名称：项目立项管理
- 流程分类编码：approval_project
- 流程名称：项目立项审批流程
- 流程 Key：approval_project_init
- 启动表单：项目立项申报表

## 初始化步骤

### 1. 执行 Flowable 基线 SQL

在 Navicat 中选择 `flowmind_cloud` 数据库，执行：

`flowmind-cloud/sql/approval_flowable_baseline_20260716.sql`

该脚本会初始化：

- `wf_category` 中的“项目立项管理”流程分类
- `wf_form` 中的“项目立项申报表”

执行后检查：

```sql
SELECT category_id, category_name, code, del_flag
FROM wf_category
WHERE code = 'approval_project'
   OR category_name = '项目立项管理';

SELECT form_id, form_name, remark, del_flag
FROM wf_form
WHERE form_name = '项目立项申报表';
```

预期结果：

- 能看到 `项目立项管理 / approval_project`
- 能看到 `项目立项申报表`

### 2. 导入 BPMN 流程文件

登录后台管理系统，进入：

`流程管理 -> 流程模型`

新建或导入模型时，选择：

- 流程分类：项目立项管理
- 模型名称：项目立项审批流程
- BPMN 文件：`approval_project_init.bpmn20.xml`

保存后进入流程设计器，确认流程 ID 为：

`approval_project_init`

### 3. 绑定启动表单

如果保存流程时提示“请配置流程表单”，需要在流程设计器中选择开始事件或对应表单配置项，绑定：

`项目立项申报表`

绑定后再次保存流程。

### 4. 部署流程

在“流程模型”列表中找到“项目立项审批流程”，点击部署。

部署后进入：

`流程管理 -> 部署管理`

确认能看到项目立项审批流程。

## 常见问题

### 为什么源码里有 BPMN 文件，但页面里没有流程分类？

流程分类来自数据库表 `wf_category`，不是从 BPMN 文件自动读取。必须先执行 `approval_flowable_baseline_20260716.sql`。

### 为什么源码里有 BPMN 文件，但页面里没有项目立项审批流程？

流程模型和部署记录来自 Flowable 数据库表。BPMN 文件需要通过后台导入、保存、部署后，页面才会显示。

### 另外两个人是否需要自己重新设计流程图？

不需要。大家使用同一个 BPMN 文件：

`flowmind-cloud/ruoyi-modules/ruoyi-flowable/src/main/resources/bpmn/approval_project_init.bpmn20.xml`

只需要完成本地导入和部署。

## 注意事项

- 不要新建另一个流程 Key，统一使用 `approval_project_init`。
- 不要恢复 `DigitProj-admin`，厅主管统一使用 `DigitProj-Management`。
- 不要把数据库密码改回 `password`，当前本地口径是 `root / 123456`。
- 不要把 Flowable 审批逻辑写散到三个角色模块里，后续统一通过 Flowable 底座接口调用。
