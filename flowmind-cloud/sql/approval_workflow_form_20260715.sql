SET NAMES utf8mb4;

-- 项目立项流程启动表单。
-- 用于 Flowable 开始事件 formKey 绑定，保存模型时选择“项目立项申报表”。
SET @approval_project_form_content = '{"widgetList":[{"key":2026071501,"type":"input","icon":"text-field","formItemFlag":true,"options":{"name":"projectName","label":"项目名称","labelAlign":"","type":"text","defaultValue":"","placeholder":"请输入项目名称","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"请输入项目名称","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":100,"showWordLimit":true,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"id":"projectName"},{"key":2026071502,"type":"input","icon":"text-field","formItemFlag":true,"options":{"name":"projectType","label":"项目类型","labelAlign":"","type":"text","defaultValue":"","placeholder":"请输入项目类型","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"请输入项目类型","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":50,"showWordLimit":true,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"id":"projectType"},{"key":2026071503,"type":"input","icon":"text-field","formItemFlag":true,"options":{"name":"constructionUnitName","label":"建设单位","labelAlign":"","type":"text","defaultValue":"","placeholder":"请输入建设单位名称","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"请输入建设单位名称","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":100,"showWordLimit":true,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"id":"constructionUnitName"},{"key":2026071504,"type":"input","icon":"textarea-field","formItemFlag":true,"options":{"name":"applicationDescription","label":"申报说明","labelAlign":"","type":"textarea","defaultValue":"","placeholder":"请输入项目申报说明","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":false,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":500,"showWordLimit":true,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"id":"applicationDescription"},{"key":2026071505,"type":"input","icon":"text-field","formItemFlag":true,"options":{"name":"proposalFileName","label":"建议书附件","labelAlign":"","type":"text","defaultValue":"","placeholder":"请填写或上传后记录附件名称","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":false,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":200,"showWordLimit":true,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"id":"proposalFileName"}],"formConfig":{"modelName":"formData","refName":"vForm","rulesName":"rules","labelWidth":100,"labelPosition":"left","size":"","labelAlign":"label-left-align","cssCode":"","customClass":"","functions":"","layoutType":"PC","jsonVersion":3,"onFormCreated":"","onFormMounted":"","onFormDataChange":""}}';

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

SELECT form_id, form_name, remark, del_flag
FROM wf_form
WHERE form_name = '项目立项申报表';
