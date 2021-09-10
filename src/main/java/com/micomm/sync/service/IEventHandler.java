package com.micomm.sync.service;

import com.alibaba.otter.canal.protocol.CanalEntry;

import java.io.IOException;

/**
 * 事件处理抽象类
 **/
public interface IEventHandler {

    void handle(String tableName,CanalEntry.RowData rowData) throws IOException;

}
