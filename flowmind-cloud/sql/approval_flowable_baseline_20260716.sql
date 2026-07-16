SET NAMES utf8mb4;

-- Project approval Flowable baseline.
-- Purpose:
--   1. Initialize the workflow category used by the project approval BPMN model.
--   2. Initialize the start form used by the project approval process.
--
-- Scope:
--   This script does not insert Flowable model/deployment runtime rows directly.
--   After running this script, import/deploy the BPMN file from:
--   flowmind-cloud/ruoyi-modules/ruoyi-flowable/src/main/resources/bpmn/approval_project_init.bpmn20.xml
--
-- Required process key:
--   approval_project_init

-- 1. Workflow category: 项目立项管理 / approval_project
UPDATE wf_category
SET category_name = '项目立项管理',
    code = 'approval_project',
    remark = '交通详细化项目立项审批流程分类',
    update_by = 'admin',
    update_time = NOW(),
    del_flag = '0'
WHERE code = 'approval_project'
   OR category_name = '项目立项管理';

INSERT INTO wf_category (
    category_name,
    code,
    remark,
    create_by,
    create_time,
    update_by,
    update_time,
    del_flag
)
SELECT
    '项目立项管理',
    'approval_project',
    '交通详细化项目立项审批流程分类',
    'admin',
    NOW(),
    'admin',
    NOW(),
    '0'
WHERE NOT EXISTS (
    SELECT 1
    FROM wf_category
    WHERE code = 'approval_project'
       OR category_name = '项目立项管理'
);

-- 2. Start form: 项目立项申报表
SET @approval_project_form_content = '{
  "widgetList": [
    {
      "key": 2026071501,
      "type": "input",
      "icon": "text-field",
      "formItemFlag": true,
      "options": {
        "name": "projectName",
        "label": "项目名称",
        "type": "text",
        "defaultValue": "",
        "placeholder": "请输入项目名称",
        "columnWidth": "200px",
        "labelWidth": null,
        "labelHidden": false,
        "readonly": false,
        "disabled": false,
        "hidden": false,
        "clearable": true,
        "showPassword": false,
        "required": true,
        "requiredHint": "请输入项目名称",
        "maxLength": 100,
        "showWordLimit": true
      },
      "id": "projectName"
    },
    {
      "key": 2026071502,
      "type": "input",
      "icon": "text-field",
      "formItemFlag": true,
      "options": {
        "name": "projectType",
        "label": "项目类型",
        "type": "text",
        "defaultValue": "",
        "placeholder": "请输入项目类型",
        "columnWidth": "200px",
        "labelWidth": null,
        "labelHidden": false,
        "readonly": false,
        "disabled": false,
        "hidden": false,
        "clearable": true,
        "showPassword": false,
        "required": true,
        "requiredHint": "请输入项目类型",
        "maxLength": 50,
        "showWordLimit": true
      },
      "id": "projectType"
    },
    {
      "key": 2026071503,
      "type": "input",
      "icon": "text-field",
      "formItemFlag": true,
      "options": {
        "name": "constructionUnitName",
        "label": "建设单位",
        "type": "text",
        "defaultValue": "",
        "placeholder": "请输入建设单位名称",
        "columnWidth": "200px",
        "labelWidth": null,
        "labelHidden": false,
        "readonly": false,
        "disabled": false,
        "hidden": false,
        "clearable": true,
        "showPassword": false,
        "required": true,
        "requiredHint": "请输入建设单位名称",
        "maxLength": 100,
        "showWordLimit": true
      },
      "id": "constructionUnitName"
    },
    {
      "key": 2026071504,
      "type": "input",
      "icon": "textarea-field",
      "formItemFlag": true,
      "options": {
        "name": "applicationDescription",
        "label": "申报说明",
        "type": "textarea",
        "defaultValue": "",
        "placeholder": "请输入项目申报说明",
        "columnWidth": "200px",
        "labelWidth": null,
        "labelHidden": false,
        "readonly": false,
        "disabled": false,
        "hidden": false,
        "clearable": true,
        "showPassword": false,
        "required": false,
        "maxLength": 500,
        "showWordLimit": true
      },
      "id": "applicationDescription"
    },
    {
      "key": 2026071505,
      "type": "input",
      "icon": "text-field",
      "formItemFlag": true,
      "options": {
        "name": "proposalFileName",
        "label": "建议书附件",
        "type": "text",
        "defaultValue": "",
        "placeholder": "请填写或上传后记录附件名称",
        "columnWidth": "200px",
        "labelWidth": null,
        "labelHidden": false,
        "readonly": false,
        "disabled": false,
        "hidden": false,
        "clearable": true,
        "showPassword": false,
        "required": false,
        "maxLength": 200,
        "showWordLimit": true
      },
      "id": "proposalFileName"
    }
  ],
  "formConfig": {
    "modelName": "formData",
    "refName": "vForm",
    "rulesName": "rules",
    "labelWidth": 100,
    "labelPosition": "left",
    "size": "",
    "labelAlign": "label-left-align",
    "cssCode": "",
    "customClass": "",
    "functions": "",
    "layoutType": "PC",
    "jsonVersion": 3,
    "onFormCreated": "",
    "onFormMounted": "",
    "onFormDataChange": ""
  }
}';

UPDATE wf_form
SET content = @approval_project_form_content,
    remark = '项目立项流程启动表单',
    update_by = 'admin',
    update_time = NOW(),
    del_flag = '0'
WHERE form_name = '项目立项申报表';

INSERT INTO wf_form (
    form_name,
    content,
    create_by,
    create_time,
    update_by,
    update_time,
    remark,
    del_flag
)
SELECT
    '项目立项申报表',
    @approval_project_form_content,
    'admin',
    NOW(),
    'admin',
    NOW(),
    '项目立项流程启动表单',
    '0'
WHERE NOT EXISTS (
    SELECT 1 FROM wf_form WHERE form_name = '项目立项申报表'
);

-- 3. Verification queries.
SELECT category_id, category_name, code, del_flag
FROM wf_category
WHERE code = 'approval_project'
   OR category_name = '项目立项管理';

SELECT form_id, form_name, remark, del_flag
FROM wf_form
WHERE form_name = '项目立项申报表';
