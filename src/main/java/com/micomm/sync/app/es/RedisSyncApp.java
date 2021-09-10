package com.micomm.sync.app.es;

import com.micomm.sync.event.EventInfo;
import com.micomm.sync.app.DataSyncApp;
import com.micomm.sync.service.EventHandlerFactory;
import com.micomm.sync.service.IEventHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 数据同步到redis
 * @author maowei
 * @package_name com.vlinklink.sync.app
 * @date 2020/9/7
 * @time 14:45
 */
@Slf4j
@Component
public class RedisSyncApp extends DataSyncApp {

    @Autowired
    private EventHandlerFactory factory;

    @Autowired
    private com.micomm.sync.conf.CanalConfig CanalConfig;

    @Override
    public IEventHandler createHandlerByEventType(EventInfo info) {
        Boolean custom = CanalConfig.getCustom();
        if (custom){
            //自定义的表处理 , 即不同表有不同的处理逻辑, 也有可能共用一个处理逻辑
            return factory.getHandler(info.getUnionKey());
        }else{
            //全局的处理
            return factory.getHandler(EventHandlerFactory.createUnionKey(info.getEventType()));
        }
    }

}
