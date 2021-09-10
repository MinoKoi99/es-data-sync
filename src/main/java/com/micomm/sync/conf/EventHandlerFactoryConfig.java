package com.micomm.sync.conf;

import com.alibaba.otter.canal.protocol.CanalEntry;
import com.micomm.sync.event.TableInfo;
import com.micomm.sync.service.EventHandlerFactory;
import com.micomm.sync.service.post.ESAddHandler_Post;
import com.micomm.sync.service.post.ESUpdateHandler_Post;
import com.micomm.sync.service.proposal.ESAddHandler_Proposal;
import com.micomm.sync.service.proposal.ESUpdateHandler_Proposal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 事件处理 工厂
 * 配置注入
 */
@Slf4j
@Configuration
public class EventHandlerFactoryConfig {

    @Autowired
    private ESAddHandler_Proposal proposalESAddHelper;

    @Autowired
    private ESUpdateHandler_Proposal proposalESUpdateHelper;

    @Autowired
    private ESAddHandler_Post postESAddHelper;

    @Autowired
    private ESUpdateHandler_Post postESUpdateHelper;

    @Autowired
    private CanalConfig canalConfig;

    @Bean
    public EventHandlerFactory register(){
        EventHandlerFactory eventHandlerFactory = new EventHandlerFactory();
        //是否是自定义表处理
        Boolean custom = canalConfig.getCustom();
        if (custom){
            //多过滤器分隔
            String[] filterSplit = canalConfig.getFilter().split(CanalConstants.DEFAULT_FILTER_SPLIT);
            List<String> filterList = new ArrayList<>(Arrays.asList(filterSplit));
            //表信息
            List<TableInfo> tableInfos = new ArrayList<>(filterList.size());
            if (filterList != null) {
                for (String filter : filterList) {
                    String[] split = filter.split(CanalConstants.DEFAULT_TABLE_SPLIT);
                    if (split.length>1){
                        tableInfos.add(new TableInfo(split[0],split[1]));
                    }else{
                        log.error("filter格式解析发生错误");
                    }
                }
            }
            //给每个数据库的不同表添加业务处理逻辑
            for (TableInfo tableInfo : tableInfos) {
                //可以使用if判断, 不同表添加不同的逻辑
                if(tableInfo.getTableName().equals("comm_posts")){
                    eventHandlerFactory.setHandler(EventHandlerFactory.createUnionKey(tableInfo, CanalEntry.EventType.INSERT), postESAddHelper);
                    eventHandlerFactory.setHandler(EventHandlerFactory.createUnionKey(tableInfo, CanalEntry.EventType.UPDATE), postESUpdateHelper);
                }else{
                    eventHandlerFactory.setHandler(EventHandlerFactory.createUnionKey(tableInfo, CanalEntry.EventType.INSERT), proposalESAddHelper);
                    eventHandlerFactory.setHandler(EventHandlerFactory.createUnionKey(tableInfo, CanalEntry.EventType.UPDATE), proposalESUpdateHelper);
                }
            }
        }else{
            //统一处理器 TODO
            //CanalConstants.UNITY_TABLE CanalConstants.UNITY_SCHEMA
        }
        return eventHandlerFactory;
    }


}
