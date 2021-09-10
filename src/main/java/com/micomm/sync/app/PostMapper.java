package com.micomm.sync.app;

import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface PostMapper {

    @Select("select postId,author,textContent,module_id,name as moduleName,comm_posts.question_id,wt_name as questionName,device as deviceName,miuiVersion,androidVersion,appVersion,logFileUrl,createTime,comm_posts.boardId,boardName from comm_posts left join boards on comm_posts.boardId=boards.boardId left join mk_list on mk_list.id=comm_posts.module_id left join wt_list on comm_posts.question_id=wt_list.question_id where postId=#{postId}")
    public Post_All selectPost(int postId);

    @Select("select postId,author,textContent,module_id,name as moduleName,comm_posts.question_id,wt_name as questionName,device as deviceName,miuiVersion,androidVersion,appVersion,logFileUrl,createTime,comm_posts.boardId,boardName from comm_posts left join boards on comm_posts.boardId=boards.boardId left join mk_list on mk_list.id=comm_posts.module_id left join wt_list on comm_posts.question_id=wt_list.question_id order by createTime asc limit #{start},#{size}")
    public List<Post_All> selectPost2(int start,int size);

    @Select("select proposals.*,proposal_extra.title,proposal_extra.cnt,proposal_extra.type,proposal_extra.logFileCnt,proposal_extra.extraStatus,proposal_extra.st_critical,proposal_extra.st_lg,proposal_extra.st_lt,proposal_extra.updateTime,"
            +"(case when proposal_id in(select distinct proposal_id from proposal_comments) then 1 else 0 end) as hasComment"
            +" from proposals left join proposal_extra using(proposal_id) where proposals.lastUpdateTime=proposal_extra.updateTime order by proposals.proposal_id asc"
            +" limit #{start},#{size}")
    public List<Proposal> selectProposal2(int start,int size);

    /*@Select("select proposal_data.*"
            +" from proposal_data left join proposals using(proposal_id) where proposals.lastUpdateTime=proposal_data.updateTime"
            +" limit #{start},#{size}")
    public List<ProposalData> selectProposal(int id,int start,int size);*/

    @Select("select distinct proposals.*,proposal_extra.title,proposal_extra.cnt,proposal_extra.type,proposal_extra.logFileCnt,proposal_extra.extraStatus,proposal_extra.st_critical,proposal_extra.st_lg,proposal_extra.st_lt,proposal_extra.updateTime,"
            +"(case when proposal_id in(select distinct proposal_id from proposal_comments) then 1 else 0 end) as hasComment"
            +" from proposals left join proposal_extra using(proposal_id) where proposals.lastUpdateTime=proposal_extra.updateTime"
            +" and proposal_id=#{id}")
    public Proposal selectProposal(int id);

    @Select("select proposal_data.*"
            +" from proposal_data left join proposals using(proposal_id) where proposals.lastUpdateTime=proposal_data.updateTime"
            +" and proposal_id=#{id}")
    public List<ProposalData> selectProposalData(int id);

    @Select("select proposal_data.*"
            +" from proposal_data left join proposals using(proposal_id) where proposals.lastUpdateTime=proposal_data.updateTime order by d_id asc"
            +" limit #{start},#{size}")
    public List<ProposalData> selectProposalData1(int start,int size);
}
