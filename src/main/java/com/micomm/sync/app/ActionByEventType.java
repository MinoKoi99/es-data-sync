package com.micomm.sync.app;

import com.micomm.sync.event.EventInfo;
import com.micomm.sync.service.IEventHandler;

/**
 * 根据数据库+表名+事件类型 产生handler 抽象接口层
 * @author maowei
 * @package_name com.vlinklink.sync.app
 * @date 2020/9/7
 * @time 15:14
 */
public interface ActionByEventType {

    IEventHandler createHandlerByEventType(EventInfo info);

}
