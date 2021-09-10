package com.micomm.sync.app;

import com.micomm.sync.conf.SnowflakeIdWorker;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.client.indices.CreateIndexResponse;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.reindex.BulkByScrollResponse;
import org.elasticsearch.index.reindex.DeleteByQueryRequest;
import org.elasticsearch.join.query.JoinQueryBuilders;
import org.elasticsearch.join.query.ParentIdQueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.IndexQuery;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;
import java.util.Random;

@Component
@Slf4j
public  class ProposalService {

    @Autowired
    private PostMapper postMapper;

    @Resource
    private RestHighLevelClient client;

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    public void updateOrSaveProductSearch(Proposal proposal) throws IOException {

        Proposal po=postMapper.selectProposal(proposal.getProposal_id());
        IndexQuery indexQuery=new IndexQuery();
        indexQuery.setId(String.valueOf(proposal.getProposal_id()));
        indexQuery.setObject(po);

        String parent=String.valueOf(proposal.getProposal_id());
        //indexQuery.setParentId(parent);
        indexQuery.setRouting(parent);
        IndexCoordinates indexCoordinates = IndexCoordinates.of("proposals_prod");

        JoinField jf=new JoinField();
        jf.setName("proposal");
        po.setRelation_type(jf);
        log.info("-----------");
        log.info("id:"+elasticsearchRestTemplate.index(indexQuery,indexCoordinates));

        BoolQueryBuilder boolQueryBuilder=new BoolQueryBuilder();
        ParentIdQueryBuilder pa=JoinQueryBuilders.parentId("proposal_data",String.valueOf(proposal.getProposal_id()));
        boolQueryBuilder.must(pa);
        DeleteByQueryRequest deleteByQueryRequestBuilder=new DeleteByQueryRequest("proposals_prod");
        deleteByQueryRequestBuilder.setQuery(boolQueryBuilder);
        deleteByQueryRequestBuilder.setRefresh(true);
        deleteByQueryRequestBuilder.setSlices(2);
        BulkByScrollResponse response = client.deleteByQuery(deleteByQueryRequestBuilder, RequestOptions.DEFAULT);
        log.info("删除了"+response.getStatus().getDeleted()+"条数据");


        List<ProposalData> data=postMapper.selectProposalData(proposal.getProposal_id());
        Long lastnum=0L;
        int ttt=1;
        SnowflakeIdWorker idWorker = new SnowflakeIdWorker(1, 2);
        for(ProposalData pr:data){
            IndexQuery indexQuery2=new IndexQuery();
            Random rand=new Random();
            Long num=idWorker.nextId()+rand.nextInt(10);
            if(num.equals(lastnum)){
                System.out.println("-------------------------发现重复ID");
                num=num+ttt;
                ttt=ttt+1;
                if(ttt>50)ttt=1;
                lastnum=num;
            }else{
                lastnum=num;
            }
            System.out.println(num);
            indexQuery2.setId(String.valueOf(num));
            indexQuery2.setObject(pr);

            String parent2=String.valueOf(pr.getProposal_id());
            //indexQuery.setParentId(parent);
            indexQuery2.setRouting(parent2);
            IndexCoordinates indexCoordinates2 = IndexCoordinates.of("proposals_prod");

            com.micomm.sync.app.JoinField jf2=new JoinField();
            jf2.setParent(parent);
            jf2.setName("proposal_data");
            pr.setRelation_type(jf2);

            elasticsearchRestTemplate.index(indexQuery2,indexCoordinates2);
        }
        log.info("插入"+data.size()+"条数据");

    }

    public boolean initProposal(){
        int start=0;
        int size=1000;
        while(true){
            List<Proposal> po=postMapper.selectProposal2(start,size);
            if(po.size()>0) {
                for (Proposal pp : po) {
                    IndexQuery indexQuery = new IndexQuery();
                    indexQuery.setId(String.valueOf(pp.getProposal_id()));
                    indexQuery.setObject(pp);

                    String parent = String.valueOf(pp.getProposal_id());
                    //indexQuery.setParentId(parent);
                    indexQuery.setRouting(parent);
                    IndexCoordinates indexCoordinates = IndexCoordinates.of("proposals_prod");

                    JoinField jf = new JoinField();
                    jf.setName("proposal");
                    pp.setRelation_type(jf);

                    System.out.println(elasticsearchRestTemplate.index(indexQuery, indexCoordinates));
                }
                start = start + size;
            }else break;
        }
        log.info("---已完成");
        return true;
    }


    public boolean initProposalData(){
        int start=0;
        int size=1000;
        while(true){
            List<ProposalData> po=postMapper.selectProposalData1(start,size);
            if(po.size()>0) {
                for (ProposalData pp : po) {
                    SnowflakeIdWorker idWorker = new SnowflakeIdWorker(0, 0);

                    IndexQuery indexQuery=new IndexQuery();
                    indexQuery.setId(String.valueOf(idWorker.nextId()));
                    indexQuery.setObject(pp);

                    String parent=String.valueOf(pp.getProposal_id());
                    //indexQuery.setParentId(parent);
                    indexQuery.setRouting(parent);
                    IndexCoordinates indexCoordinates = IndexCoordinates.of("proposals");

                    com.micomm.sync.app.JoinField jf=new JoinField();
                    jf.setParent(parent);
                    jf.setName("proposal_data");
                    pp.setRelation_type(jf);

                    System.out.println(elasticsearchRestTemplate.index(indexQuery,indexCoordinates));
                }
                start = start + size;
            }else break;
        }
        log.info("---已完成");
        return true;
    }

    public boolean createProposalIndex(){
        Settings settings = Settings.builder()
                .put("index.number_of_shards", 3)
                .put("index.number_of_replicas", 0)
                .build();
        String mapping = "{\"properties\":{\"title\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\",\"search_analyzer\":\"ik_max_word\"},\"relation_type\":{\"type\":\"join\",\"relations\":{\"proposal\":\"proposal_data\"}}}}";
        CreateIndexRequest indexRequest = new CreateIndexRequest("proposal")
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

