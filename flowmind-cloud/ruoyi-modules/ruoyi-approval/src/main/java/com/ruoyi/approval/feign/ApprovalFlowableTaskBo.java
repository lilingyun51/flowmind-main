package com.ruoyi.approval.feign;

import java.io.Serializable;
import java.util.Map;

public class ApprovalFlowableTaskBo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String taskId;
    private String comment;
    private String procInsId;
    private Map<String, Object> variables;

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getProcInsId() {
        return procInsId;
    }

    public void setProcInsId(String procInsId) {
        this.procInsId = procInsId;
    }

    public Map<String, Object> getVariables() {
        return variables;
    }

    public void setVariables(Map<String, Object> variables) {
        this.variables = variables;
    }
}
