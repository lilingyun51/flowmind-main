package com.ruoyi.approval.domain.bo;

import java.io.Serializable;

public class ApprovalDecisionBo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String taskId;
    private String decision;
    private String comment;

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
