package com.micomm.sync.service.proposal;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.otter.canal.protocol.CanalEntry;
import com.micomm.sync.service.IEventHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * mysql数据新增, redis新增
 * @author maowei
 * @package_name com.vlinklink.sync.service
 * @date 2020/9/7
 * @time 15:34
 */
@Service
public class ESAddHandler_Proposal implements IEventHandler {

    @Autowired
    private ESHandler_Proposal redisHandler;

    @Override
    public void handle(String tableName,CanalEntry.RowData rowData) throws IOException {
        JSONObject dataJson = redisHandler.dataParse(rowData,true);
        redisHandler.addFromList(tableName,dataJson);
    }


}
