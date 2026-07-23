package com.ruoyi.approval.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.approval.domain.vo.ApprovalManagementBoardVo;
import com.ruoyi.approval.domain.vo.ApprovalManagementBoardVo.RecentProject;
import com.ruoyi.approval.domain.vo.ApprovalManagementBoardVo.WarningSummary;
import com.ruoyi.approval.domain.vo.ApprovalManagementStatisticsVo;
import com.ruoyi.approval.mapper.ApprovalManagementBoardMapper;
import com.ruoyi.approval.service.IApprovalManagementBoardService;

/**
 * 厅主管项目综合看板服务实现.
 */
@Service
public class ApprovalManagementBoardServiceImpl implements IApprovalManagementBoardService
{
    @Autowired
    private ApprovalManagementBoardMapper boardMapper;

    @Override
    public ApprovalManagementBoardVo getBoard()
    {
        ApprovalManagementBoardVo board = new ApprovalManagementBoardVo();
        board.setProjectTotal(valueOrZero(boardMapper.countProjects()));
        board.setPendingAccept(valueOrZero(boardMapper.countProjectsByStatus("SUBMITTED")));
        board.setFeasibilityReviewing(valueOrZero(boardMapper.countProjectsByStatus("FEASIBILITY_REVIEW")));
        board.setDesignReviewing(valueOrZero(boardMapper.countProjectsByStatus("DESIGN_REVIEW")));
        board.setApproved(valueOrZero(boardMapper.countProjectsByStatus("APPROVED")));
        board.setReturned(valueOrZero(boardMapper.countReturnedProjects()));
        board.setSuspended(valueOrZero(boardMapper.countProjectsByStatus("SUSPENDED")));
        board.setTerminated(valueOrZero(boardMapper.countProjectsByStatus("TERMINATED")));

        WarningSummary warning = new WarningSummary();
        warning.setGreen(valueOrZero(boardMapper.countWarningsByLevel("GREEN")));
        warning.setYellow(valueOrZero(boardMapper.countWarningsByLevel("YELLOW")));
        warning.setRed(valueOrZero(boardMapper.countWarningsByLevel("RED")));
        board.setWarning(warning);

        List<RecentProject> recentProjects = boardMapper.selectRecentProjects();
        board.setRecentProjects(recentProjects);
        return board;
    }

    @Override
    public ApprovalManagementStatisticsVo getStatistics()
    {
        ApprovalManagementStatisticsVo statistics = new ApprovalManagementStatisticsVo();
        statistics.setProjectTotal(valueOrZero(boardMapper.countProjects()));
        statistics.setApproved(valueOrZero(boardMapper.countProjectsByStatus("APPROVED")));
        statistics.setSuspended(valueOrZero(boardMapper.countProjectsByStatus("SUSPENDED")));
        statistics.setTerminated(valueOrZero(boardMapper.countProjectsByStatus("TERMINATED")));
        statistics.setReturned(valueOrZero(boardMapper.countReturnedProjects()));
        statistics.setStatusRows(boardMapper.selectProjectCountByStatus());
        statistics.setStageRows(boardMapper.selectProjectCountByStage());
        statistics.setConstructionUnitRows(boardMapper.selectProjectCountByConstructionUnit());
        statistics.setWarningRows(boardMapper.selectProjectCountByWarningLevel());
        return statistics;
    }

    private Long valueOrZero(Long value)
    {
        return value == null ? 0L : value;
    }
}
