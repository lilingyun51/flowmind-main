package com.ruoyi.approval.mapper;

import com.ruoyi.approval.domain.ApprovalProjectMaterial;
import com.ruoyi.approval.domain.bo.ConstructionDocumentQueryBo;
import com.ruoyi.approval.domain.vo.ConstructionDocumentVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ApprovalProjectMaterialMapper {
    List<ApprovalProjectMaterial> selectMaterialsByProjectId(@Param("projectId") Long projectId);

    int insertProjectMaterial(ApprovalProjectMaterial material);

    List<ConstructionDocumentVo> selectConstructionDocuments(ConstructionDocumentQueryBo queryBo);
}
