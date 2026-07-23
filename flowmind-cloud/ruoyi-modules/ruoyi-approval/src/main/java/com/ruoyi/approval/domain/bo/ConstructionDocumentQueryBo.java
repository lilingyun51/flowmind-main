package com.ruoyi.approval.domain.bo;

public class ConstructionDocumentQueryBo {
    private Long projectId;
    private String projectName;
    private String materialType;
    private Integer versionNo;
    private Long constructionUnitId;
    private Long deptId;

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public String getMaterialType() { return materialType; }
    public void setMaterialType(String materialType) { this.materialType = materialType; }
    public Integer getVersionNo() { return versionNo; }
    public void setVersionNo(Integer versionNo) { this.versionNo = versionNo; }
    public Long getConstructionUnitId() { return constructionUnitId; }
    public void setConstructionUnitId(Long constructionUnitId) { this.constructionUnitId = constructionUnitId; }
    public Long getDeptId() { return deptId; }
    public void setDeptId(Long deptId) { this.deptId = deptId; }
}
