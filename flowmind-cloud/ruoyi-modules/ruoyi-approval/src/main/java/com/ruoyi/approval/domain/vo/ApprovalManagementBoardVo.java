package com.ruoyi.approval.domain.vo;

import java.util.ArrayList;
import java.util.List;

/**
 * 厅主管项目综合看板数据.
 */
public class ApprovalManagementBoardVo
{
    private Long projectTotal = 0L;

    private Long pendingAccept = 0L;

    private Long feasibilityReviewing = 0L;

    private Long designReviewing = 0L;

    private Long approved = 0L;

    private Long returned = 0L;

    private Long suspended = 0L;

    private Long terminated = 0L;

    private WarningSummary warning = new WarningSummary();

    private List<RecentProject> recentProjects = new ArrayList<>();

    public Long getProjectTotal()
    {
        return projectTotal;
    }

    public void setProjectTotal(Long projectTotal)
    {
        this.projectTotal = projectTotal;
    }

    public Long getPendingAccept()
    {
        return pendingAccept;
    }

    public void setPendingAccept(Long pendingAccept)
    {
        this.pendingAccept = pendingAccept;
    }

    public Long getFeasibilityReviewing()
    {
        return feasibilityReviewing;
    }

    public void setFeasibilityReviewing(Long feasibilityReviewing)
    {
        this.feasibilityReviewing = feasibilityReviewing;
    }

    public Long getDesignReviewing()
    {
        return designReviewing;
    }

    public void setDesignReviewing(Long designReviewing)
    {
        this.designReviewing = designReviewing;
    }

    public Long getApproved()
    {
        return approved;
    }

    public void setApproved(Long approved)
    {
        this.approved = approved;
    }

    public Long getReturned()
    {
        return returned;
    }

    public void setReturned(Long returned)
    {
        this.returned = returned;
    }

    public Long getSuspended()
    {
        return suspended;
    }

    public void setSuspended(Long suspended)
    {
        this.suspended = suspended;
    }

    public Long getTerminated()
    {
        return terminated;
    }

    public void setTerminated(Long terminated)
    {
        this.terminated = terminated;
    }

    public WarningSummary getWarning()
    {
        return warning;
    }

    public void setWarning(WarningSummary warning)
    {
        this.warning = warning;
    }

    public List<RecentProject> getRecentProjects()
    {
        return recentProjects;
    }

    public void setRecentProjects(List<RecentProject> recentProjects)
    {
        this.recentProjects = recentProjects;
    }

    public static class WarningSummary
    {
        private Long green = 0L;

        private Long yellow = 0L;

        private Long red = 0L;

        public Long getGreen()
        {
            return green;
        }

        public void setGreen(Long green)
        {
            this.green = green;
        }

        public Long getYellow()
        {
            return yellow;
        }

        public void setYellow(Long yellow)
        {
            this.yellow = yellow;
        }

        public Long getRed()
        {
            return red;
        }

        public void setRed(Long red)
        {
            this.red = red;
        }
    }

    public static class RecentProject
    {
        private Long projectId;

        private String projectName;

        private String constructionUnitName;

        private String status;

        private String stage;

        private String processInstanceId;

        private String currentTaskId;

        private String createTime;

        public Long getProjectId()
        {
            return projectId;
        }

        public void setProjectId(Long projectId)
        {
            this.projectId = projectId;
        }

        public String getProjectName()
        {
            return projectName;
        }

        public void setProjectName(String projectName)
        {
            this.projectName = projectName;
        }

        public String getConstructionUnitName()
        {
            return constructionUnitName;
        }

        public void setConstructionUnitName(String constructionUnitName)
        {
            this.constructionUnitName = constructionUnitName;
        }

        public String getStatus()
        {
            return status;
        }

        public void setStatus(String status)
        {
            this.status = status;
        }

        public String getStage()
        {
            return stage;
        }

        public void setStage(String stage)
        {
            this.stage = stage;
        }

        public String getProcessInstanceId()
        {
            return processInstanceId;
        }

        public void setProcessInstanceId(String processInstanceId)
        {
            this.processInstanceId = processInstanceId;
        }

        public String getCurrentTaskId()
        {
            return currentTaskId;
        }

        public void setCurrentTaskId(String currentTaskId)
        {
            this.currentTaskId = currentTaskId;
        }

        public String getCreateTime()
        {
            return createTime;
        }

        public void setCreateTime(String createTime)
        {
            this.createTime = createTime;
        }
    }
}
