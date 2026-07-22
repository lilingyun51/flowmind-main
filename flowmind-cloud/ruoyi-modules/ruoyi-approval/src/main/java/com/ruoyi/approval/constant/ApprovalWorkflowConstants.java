package com.ruoyi.approval.constant;

/**
 * Constants shared by project approval workflow APIs.
 */
public final class ApprovalWorkflowConstants {
    private ApprovalWorkflowConstants() {
    }

    public static final String PROCESS_KEY = "approval_project_init";
    public static final String ROLE_EXPERT = "DigitProj-Expert";

    public static final String VAR_PROJECT_ID = "projectId";
    public static final String VAR_PROJECT_CODE = "projectCode";
    public static final String VAR_PROJECT_NAME = "projectName";
    public static final String VAR_INITIATOR = "initiator";
    public static final String VAR_ACCEPT_RESULT = "acceptResult";
    public static final String VAR_EXPERT_USER_IDS = "expertUserIds";
    public static final String VAR_REVIEW_STAGE = "reviewStage";
    public static final String VAR_FEASIBILITY_RESULT = "feasibilityResult";
    public static final String VAR_DESIGN_RESULT = "designResult";
    public static final String VAR_DECISION = "decision";

    public static final String RESULT_PASS = "PASS";
    public static final String RESULT_RETURN = "RETURN";

    public static final String STAGE_ACCEPT = "ACCEPT";
    public static final String STAGE_FEASIBILITY = "FEASIBILITY";
    public static final String STAGE_DESIGN = "DESIGN";
    public static final String STAGE_FINAL_DECISION = "FINAL_DECISION";

    public static final String STATUS_DRAFT = "DRAFT";
    public static final String STATUS_SUBMITTED = "SUBMITTED";
    public static final String STATUS_FEASIBILITY_REVIEW = "FEASIBILITY_REVIEW";
    public static final String STATUS_FEASIBILITY_RETURNED = "FEASIBILITY_RETURNED";
    public static final String STATUS_DESIGN_REVIEW = "DESIGN_REVIEW";
    public static final String STATUS_DESIGN_RETURNED = "DESIGN_RETURNED";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_SUSPENDED = "SUSPENDED";
    public static final String STATUS_TERMINATED = "TERMINATED";

    public static final String DECISION_APPROVE = "APPROVE";
    public static final String DECISION_SUSPEND = "SUSPEND";
    public static final String DECISION_TERMINATE = "TERMINATE";
}
