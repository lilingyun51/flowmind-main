package com.ruoyi.approval.domain.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ApprovalManagementStatisticsVo implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long projectTotal = 0L;
    private Long approved = 0L;
    private Long suspended = 0L;
    private Long terminated = 0L;
    private Long returned = 0L;
    private List<MetricRow> statusRows = new ArrayList<>();
    private List<MetricRow> stageRows = new ArrayList<>();
    private List<MetricRow> constructionUnitRows = new ArrayList<>();
    private List<MetricRow> warningRows = new ArrayList<>();

    public Long getProjectTotal() {
        return projectTotal;
    }

    public void setProjectTotal(Long projectTotal) {
        this.projectTotal = projectTotal;
    }

    public Long getApproved() {
        return approved;
    }

    public void setApproved(Long approved) {
        this.approved = approved;
    }

    public Long getSuspended() {
        return suspended;
    }

    public void setSuspended(Long suspended) {
        this.suspended = suspended;
    }

    public Long getTerminated() {
        return terminated;
    }

    public void setTerminated(Long terminated) {
        this.terminated = terminated;
    }

    public Long getReturned() {
        return returned;
    }

    public void setReturned(Long returned) {
        this.returned = returned;
    }

    public List<MetricRow> getStatusRows() {
        return statusRows;
    }

    public void setStatusRows(List<MetricRow> statusRows) {
        this.statusRows = statusRows;
    }

    public List<MetricRow> getStageRows() {
        return stageRows;
    }

    public void setStageRows(List<MetricRow> stageRows) {
        this.stageRows = stageRows;
    }

    public List<MetricRow> getConstructionUnitRows() {
        return constructionUnitRows;
    }

    public void setConstructionUnitRows(List<MetricRow> constructionUnitRows) {
        this.constructionUnitRows = constructionUnitRows;
    }

    public List<MetricRow> getWarningRows() {
        return warningRows;
    }

    public void setWarningRows(List<MetricRow> warningRows) {
        this.warningRows = warningRows;
    }

    public static class MetricRow implements Serializable {
        private static final long serialVersionUID = 1L;

        private String name;
        private Long value;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Long getValue() {
            return value;
        }

        public void setValue(Long value) {
            this.value = value;
        }
    }
}
