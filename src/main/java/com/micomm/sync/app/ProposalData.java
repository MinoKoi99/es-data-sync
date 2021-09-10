package com.micomm.sync.app;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.Parent;

@Data
@Document(indexName = "proposals",indexStoreType = "_doc") //elasticsearch注解
@CanalMapping(database = "feedback_platform", table = "proposal_data") //CanalBinLog对应的实体类
public class ProposalData {
    @Id
    private int d_id;
    @Field(type = FieldType.Integer)
    @Parent(type = "proposal")
    private String proposal_id;
    @Field(type = FieldType.Keyword)
    private String type;
    @Field(type = FieldType.Keyword)
    private String name;
    @Field(type = FieldType.Integer)
    private int num;
    @Field(type = FieldType.Long)
    private long updateTime;
    @Field(type = FieldType.Object)
    private JoinField relation_type;
}
