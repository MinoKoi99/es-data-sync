package com.micomm.sync.app;

import com.micomm.sync.conf.SnowflakeIdWorker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.IndexQuery;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public  class ProposalDataService {

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;
    public void updateOrSaveProductSearch(ProposalData productEntity) throws IOException {

        SnowflakeIdWorker idWorker = new SnowflakeIdWorker(0, 0);

        IndexQuery indexQuery=new IndexQuery();
        indexQuery.setId(String.valueOf(idWorker.nextId()));
        indexQuery.setObject(productEntity);

        String parent=String.valueOf(productEntity.getProposal_id());
        //indexQuery.setParentId(parent);
        indexQuery.setRouting(parent);
        IndexCoordinates indexCoordinates = IndexCoordinates.of("proposals");

        com.micomm.sync.app.JoinField jf=new JoinField();
        jf.setParent(parent);
        jf.setName("proposal_data");
        productEntity.setRelation_type(jf);

        System.out.println(elasticsearchRestTemplate.index(indexQuery,indexCoordinates));

    }

}

