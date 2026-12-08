package vn.skillbridge.service;

import java.sql.SQLException;
import java.util.*;
import vn.skillbridge.dao.JobDAO;
import vn.skillbridge.model.Job;
import vn.skillbridge.model.MatchResult;
import vn.skillbridge.dao.SkillDAO;

public class JobSearchService {
    private final JobDAO jobDAO = new JobDAO();
    private final SkillDAO skillDAO = new SkillDAO();
    private final MatchingService matching = new MatchingService();

    public JobDAO dao() { return jobDAO; }

    /** Goi y viec: tinh diem moi tin, sap giam dan (tin khong tinh duoc xep cuoi). */
    public List<Job> suggest(int candidateId, Integer industryId) throws SQLException {
        List<Job> jobs = jobDAO.listOpen(industryId);
        Map<Integer, Integer> levels = skillDAO.levelMap(candidateId);
        for (Job j : jobs) j.setMatch(matching.compute(candidateId, j, levels));
        jobs.sort((a, b) -> {
            MatchResult x = a.getMatch(), y = b.getMatch();
            if (x.isComputed() != y.isComputed()) return x.isComputed() ? -1 : 1;
            return Double.compare(y.getTotal(), x.getTotal());
        });
        return jobs;
    }
}
