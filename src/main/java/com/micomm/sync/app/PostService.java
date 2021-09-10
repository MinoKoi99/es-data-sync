package com.micomm.sync.app;

import com.micomm.sync.conf.SnowflakeIdWorker;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.client.indices.CreateIndexResponse;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.common.xcontent.XContentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.IndexQuery;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

@Slf4j
@Component
public  class PostService {
    @Autowired
    private PostMapper postMapper;

    @Resource
    private RestHighLevelClient client;

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    public void updateOrSaveProductSearch(Post_All productEntity) {

        Post_All post= postMapper.selectPost(productEntity.getPostId());
        IndexQuery indexQuery=new IndexQuery();
        indexQuery.setId(String.valueOf(productEntity.getPostId()));
        indexQuery.setObject(post);

        IndexCoordinates indexCoordinates = IndexCoordinates.of("comm_posts");

        System.out.println(elasticsearchRestTemplate.index(indexQuery,indexCoordinates));

    }

    public boolean initPost() {
        int start=0;
        int size=1000;
        while(true){
            List<Post_All> posts= postMapper.selectPost2(start,size);
            if(posts.size()>0) {
                for (Post_All post : posts) {
                    IndexQuery indexQuery=new IndexQuery();
                    indexQuery.setId(String.valueOf(post.getPostId()));
                    indexQuery.setObject(post);

                    IndexCoordinates indexCoordinates = IndexCoordinates.of("comm_posts");

                    System.out.println(elasticsearchRestTemplate.index(indexQuery,indexCoordinates));

                }
                start = start + size;
            }else break;
        }
        log.info("---已完成");
        return true;

    }

    public boolean createPostIndex(){
        Settings settings = Settings.builder()
                .put("index.number_of_shards", 3)
                .put("index.number_of_replicas", 0)
                .build();
        String mapping = "{\"properties\":{\"textContent\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\",\"search_analyzer\":\"ik_max_word\"}}}";
        CreateIndexRequest indexRequest = new CreateIndexRequest("comm_posts")
                .settings(settings).mapping(mapping, XContentType.JSON);
        CreateIndexResponse response = null;
        try {
            response = client.indices().create(indexRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (response!=null) {
            System.err.println(response.isAcknowledged() ? "success" : "default");
            return response.isAcknowledged();
        } else {
            return false;
        }
    }
}

