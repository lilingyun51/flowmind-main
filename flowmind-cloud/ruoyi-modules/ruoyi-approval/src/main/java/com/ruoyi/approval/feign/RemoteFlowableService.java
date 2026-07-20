package com.ruoyi.approval.feign;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.page.TableDataInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(contextId = "approvalRemoteFlowableService", value = "ruoyi-flowable")
public interface RemoteFlowableService {

    @PostMapping("/process/startByKey/{processDefKey}")
    R<Map<String, Object>> startByKey(@PathVariable("processDefKey") String processDefKey,
                                      @RequestBody Map<String, Object> variables);

    @PostMapping("/task/complete")
    R<Void> complete(@RequestBody ApprovalFlowableTaskBo taskBo);

    @PostMapping("/task/claim")
    R<Void> claim(@RequestBody ApprovalFlowableTaskBo taskBo);

    @GetMapping("/process/todoList")
    TableDataInfo todoList(@SpringQueryMap ApprovalFlowableQuery query);

    @GetMapping("/process/claimList")
    TableDataInfo claimList(@SpringQueryMap ApprovalFlowableQuery query);

    @GetMapping("/process/finishedList")
    TableDataInfo finishedList(@SpringQueryMap ApprovalFlowableQuery query);
}
