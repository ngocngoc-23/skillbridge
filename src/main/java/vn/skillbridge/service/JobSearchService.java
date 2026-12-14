package vn.skillbridge.service;

import java.sql.SQLException;
import java.util.*;
import vn.skillbridge.dao.CriterionDAO;
import vn.skillbridge.dao.JobDAO;
import vn.skillbridge.dao.SkillDAO;
import vn.skillbridge.model.Criterion;
import vn.skillbridge.model.Job;
import vn.skillbridge.model.MatchResult;
import vn.skillbridge.model.Skill;

public class JobSearchService {
    private final JobDAO jobDAO = new JobDAO();
    private final SkillDAO skillDAO = new SkillDAO();
    private final CriterionDAO criterionDAO = new CriterionDAO();
    private final MatchingService matching = new MatchingService();

    public JobDAO dao() { return jobDAO; }

    /** Goi y viec: tinh diem moi tin, sap giam dan (tin khong tinh duoc xep cuoi). */
    public List<Job> suggest(int candidateId, Integer industryId) throws SQLException {
        return suggest(candidateId, industryId, skillDAO.listCandidateSkills(candidateId));
    }

    /** Goi y viec su dung danh sach ky nang da nap san cua ung vien va nap tieu chi theo lo. */
    public List<Job> suggest(int candidateId, Integer industryId, List<Skill> candidateSkills) throws SQLException {
        List<Job> jobs = jobDAO.listOpen(industryId);
        Map<Integer, List<Criterion>> criteriaByJob = criterionDAO.mapOpenJobCriteria();
        for (Job j : jobs) {
            List<Criterion> criteria = criteriaByJob.getOrDefault(j.getId(), Collections.emptyList());
            j.setMatch(matching.compute(candidateId, j, criteria, candidateSkills));
        }
        jobs.sort((a, b) -> {
            MatchResult x = a.getMatch(), y = b.getMatch();
            if (x.isComputed() != y.isComputed()) return x.isComputed() ? -1 : 1;
            int cmp = Double.compare(y.getTotal(), x.getTotal());
            if (cmp != 0) return cmp;
            return Long.compare(a.getDaysLeft(), b.getDaysLeft());
        });
        return jobs;
    }
}
