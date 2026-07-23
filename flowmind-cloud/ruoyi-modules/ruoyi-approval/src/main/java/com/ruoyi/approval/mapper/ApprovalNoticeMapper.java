package com.ruoyi.approval.mapper;

import com.ruoyi.approval.domain.ApprovalNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ApprovalNoticeMapper {
    int insertNotice(ApprovalNotice notice);

    List<ApprovalNotice> selectConstructionNotices(ApprovalNotice notice);

    int updateNoticeReadStatus(@Param("noticeId") Long noticeId,
                               @Param("receiverUserId") Long receiverUserId,
                               @Param("username") String username);
}
