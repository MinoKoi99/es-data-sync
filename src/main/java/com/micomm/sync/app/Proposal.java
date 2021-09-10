package com.micomm.sync.app;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.io.Serializable;
import java.util.List;

@Data
@Document(indexName = "proposals_prod",indexStoreType = "proposal") //elasticsearch注解
@CanalMapping(database = "feedback_platform", table = "proposals") //CanalBinLog对应的实体类
public class Proposal implements Serializable {
    @Id
    private int proposal_id;
    @Field(type = FieldType.Long)
    private long createTime;
    @Field(type = FieldType.Keyword)
    private String authorName;
    @Field(type = FieldType.Long)
    private long authorId;
    @Field(type = FieldType.Integer)
    private int statusNow;
    @Field(type = FieldType.Integer)
    private int level;
    @Field(type = FieldType.Keyword)
    private String module;
    @Field(type = FieldType.Long)
    private long commUpdateTime;
    @Field(type = FieldType.Long)
    private long lastUpdateTime;
    @Field(type = FieldType.Object)
    private JoinField relation_type;
    @Field(type = FieldType.Text, searchAnalyzer = "ik_max_word", analyzer = "ik_max_word")
    private String title;
    @Field(type = FieldType.Integer)
    private int cnt;
    @Field(type = FieldType.Integer)
    private int type;
    @Field(type = FieldType.Integer)
    private int logFileCnt;
    @Field(type = FieldType.Integer)
    private int extraStatus;
    @Field(type = FieldType.Integer)
    private int hasComment;
    @Field(type = FieldType.Integer)
    private int st_critical;
    @Field(type = FieldType.Integer)
    private int st_lg;
    @Field(type = FieldType.Integer)
    private int st_lt;



}
