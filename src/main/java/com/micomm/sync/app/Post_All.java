package com.micomm.sync.app;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
@Document(indexName = "comm_posts",createIndex = true)
@CanalMapping(database = "feedback_platform", table = "comm_posts") //CanalBinLog对应的实体类
public class Post_All {

    @Id
    @Field(type = FieldType.Integer)
    private int postId;
    @Field(type = FieldType.Text, searchAnalyzer = "ik_max_word", analyzer = "ik_max_word")
    private String textContent;
    @Field(type = FieldType.Integer)
    private String module_id;
    @Field(type = FieldType.Keyword)
    private String moduleName;
    @Field(type = FieldType.Integer)
    private String question_id;
    @Field(type = FieldType.Keyword)
    private String questionName;
    @Field(type = FieldType.Keyword)
    private String deviceName;
    @Field(type = FieldType.Keyword)
    private String miuiVersion;
    @Field(type = FieldType.Keyword)
    private String appVersion;
    @Field(type = FieldType.Keyword)
    private String androidVersion;
    @Field(type = FieldType.Text)
    private String logFileUrl;
    @Field(type = FieldType.Long)
    private long author;
    @Field(type = FieldType.Long)
    private long createTime;
    @Field(type = FieldType.Integer)
    private String boardId;
    @Field(type = FieldType.Keyword)
    private String boardName;


}
