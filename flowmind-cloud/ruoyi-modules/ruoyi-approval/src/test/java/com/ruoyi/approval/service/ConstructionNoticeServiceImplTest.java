package com.ruoyi.approval.service;

import com.ruoyi.approval.domain.ApprovalNotice;
import com.ruoyi.approval.mapper.ApprovalNoticeMapper;
import com.ruoyi.approval.service.impl.ConstructionNoticeServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConstructionNoticeServiceImplTest {

    @Test
    void listConstructionNoticesScopesToCurrentReceiver() {
        CapturingNoticeMapper mapper = new CapturingNoticeMapper();
        ConstructionNoticeServiceImpl service = new ConstructionNoticeServiceImpl(mapper);
        ApprovalNotice query = new ApprovalNotice();
        query.setNoticeType("RETURN");

        service.selectConstructionNotices(query, 101L);

        assertEquals(101L, mapper.query.getReceiverUserId());
        assertEquals("RETURN", mapper.query.getNoticeType());
    }

    @Test
    void markNoticeReadUpdatesOnlyCurrentReceiverNotice() {
        CapturingNoticeMapper mapper = new CapturingNoticeMapper();
        mapper.updatedRows = 1;
        ConstructionNoticeServiceImpl service = new ConstructionNoticeServiceImpl(mapper);

        int updated = service.markNoticeRead(8L, 101L, "DigitProj-ConsUnit");

        assertEquals(1, updated);
        assertEquals(8L, mapper.readNoticeId);
        assertEquals(101L, mapper.readReceiverUserId);
        assertEquals("DigitProj-ConsUnit", mapper.readUsername);
    }

    @Test
    void markNoticeReadRejectsEmptyNoticeId() {
        ConstructionNoticeServiceImpl service = new ConstructionNoticeServiceImpl(new CapturingNoticeMapper());

        assertThrows(ServiceException.class, () -> service.markNoticeRead(null, 101L, "DigitProj-ConsUnit"));
    }

    private static class CapturingNoticeMapper implements ApprovalNoticeMapper {
        ApprovalNotice query;
        Long readNoticeId;
        Long readReceiverUserId;
        String readUsername;
        int updatedRows;

        @Override
        public int insertNotice(ApprovalNotice notice) {
            return 0;
        }

        @Override
        public List<ApprovalNotice> selectConstructionNotices(ApprovalNotice notice) {
            this.query = notice;
            return List.of();
        }

        @Override
        public int updateNoticeReadStatus(Long noticeId, Long receiverUserId, String username) {
            this.readNoticeId = noticeId;
            this.readReceiverUserId = receiverUserId;
            this.readUsername = username;
            return updatedRows;
        }
    }
}
