package com.ruoyi.approval.mapper;

import java.util.List;
import com.ruoyi.approval.domain.vo.ApprovalManagementStatisticsVo.MetricRow;
import com.ruoyi.approval.domain.vo.ApprovalManagementBoardVo.RecentProject;
import org.apache.ibatis.annotations.Param;

/**
 * 厅主管项目综合看板数据层.
 */
public interface ApprovalManagementBoardMapper
{
    Long countProjects();

    Long countProjectsByStatus(@Param("status") String status);

    Long countReturnedProjects();

    Long countWarningsByLevel(@Param("warningLevel") String warningLevel);

    List<RecentProject> selectRecentProjects();

    List<MetricRow> selectProjectCountByStatus();

    List<MetricRow> selectProjectCountByStage();

    List<MetricRow> selectProjectCountByConstructionUnit();

    List<MetricRow> selectProjectCountByWarningLevel();
}
