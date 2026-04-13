package com.ruoyi.flowable.listener;

import org.flowable.engine.ProcessEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

/**
 * 强行注册机：在 Spring 容器启动完成后，把 Kafka 监听器“追加”进去
 */
@Component
public class FlowableListenerRegistrar implements ApplicationListener<ContextRefreshedEvent> {

    private static final Logger log = LoggerFactory.getLogger(FlowableListenerRegistrar.class);

    @Autowired
    private ProcessEngine processEngine;

    @Autowired
    private GlobalFlowableEventListener globalFlowableEventListener;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 使用 addEventListener 而不是 set，这样是追加模式，不会被别人覆盖
        processEngine.getProcessEngineConfiguration()
                .getEventDispatcher()
                .addEventListener(globalFlowableEventListener);

        log.info("======== 全局工作流监听器(Kafka)挂载成功！ ========");
    }
}