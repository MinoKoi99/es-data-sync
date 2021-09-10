package com.micomm.sync.service.proposal;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.otter.canal.protocol.CanalEntry;
import com.micomm.sync.app.*;
import com.micomm.sync.service.DataParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Configuration
@Slf4j
public class ESHandler_Proposal {

    @Autowired
    private DataParser dataParser;

    @Autowired
    private ProposalService proposalDataService;

    /**
     * 首次添加
     *
     * @param jsonObject
     * @return
     */
    private void firstAdd(String tableName,JSONObject jsonObject) throws IOException{
        proposalDataService.updateOrSaveProductSearch(JSONObject.parseObject(jsonObject.toJSONString(), Proposal.class));
        log.info("es首次插入数据成功........... {}", jsonObject);
    }


    public JSONObject dataParse(CanalEntry.RowData rowData,boolean after) {
        return dataParser.parse(rowData,after);
    }

    /**
     * 修改数据对象列表
     *
     * @param dataJson
     * @param updateColoum 根据哪一列修改
     */
    public void updateFromListByKey(String tableName,JSONObject dataJson, String updateColoum) throws IOException {
        proposalDataService.updateOrSaveProductSearch(JSONObject.parseObject(dataJson.toJSONString(), Proposal.class));
    }

    /**
     * 增加一个对象到列表
     *
     * @param dataJson
     */
    public void addFromList(String tableName,JSONObject dataJson) throws IOException {
        firstAdd(tableName,dataJson);
    }



}
