package vn.skillbridge.service;

import com.google.gson.Gson;
import java.sql.SQLException;
import java.util.*;
import vn.skillbridge.dao.CriterionDAO;
import vn.skillbridge.dao.MatchResultDAO;
import vn.skillbridge.dao.SkillDAO;
import vn.skillbridge.model.*;

/**
 * Diem thanh phan = min(muc_ung_vien / muc_yeu_cau, 1)  (tinh diem mot phan)
 * Diem tong (%)   = SUM(trong_so * diem_thanh_phan)      (trong so tinh theo %, tong = 100)
 * DONE: muc >= yeu cau | NOT_DONE: co ky nang nhung thap hon | NO_DATA: chua khai bao (khac voi khai bao muc 0).
 */
public class MatchingService {
    private final CriterionDAO criterionDAO = new CriterionDAO();
    private final SkillDAO skillDAO = new SkillDAO();
    private final MatchResultDAO resultDAO = new MatchResultDAO();
    private static final Gson GSON = new Gson();

    public MatchResult compute(int candidateId, Job job) throws SQLException {
        return compute(candidateId, job, skillDAO.levelMap(candidateId));
    }

    public MatchResult compute(int candidateId, Job job, Map<Integer, Integer> levels) throws SQLException {
        MatchResult r = new MatchResult();
        r.setJobId(job.getId());
        r.setCriteriaVersion(job.getCriteriaVersion());
        List<Criterion> criteria = criterionDAO.listByJob(job.getId(), job.getCriteriaVersion());
        if (criteria.isEmpty()) {
            r.setMessage("Tin này chưa có tiêu chí đánh giá nên chưa thể tính độ phù hợp.");
            return r;
        }
        double sumW = 0;
        for (Criterion k : criteria) {
            sumW += k.getWeight();
        }
        if (Math.abs(sumW - 100.0) > 0.001) {
            r.setMessage("Tiêu chí của tin này chưa hợp lệ (tổng trọng số khác 100%) nên chưa tính độ phù hợp.");
            return r;
        }

        double total = 0;
        for (Criterion k : criteria) {
            CriterionScore s = new CriterionScore();
            s.setSkillName(k.getSkillName());
            s.setRequiredLevel(k.getRequiredLevel());
            s.setWeight(k.getWeight());
            Integer lv = levels.get(k.getSkillId());
            s.setCandidateLevel(lv);
            if (lv == null) {
                s.setStatus("NO_DATA");
                s.setScore(0);
            } else {
                double part = Math.min((double) lv / k.getRequiredLevel(), 1.0);
                s.setScore(k.getWeight() * part);
                s.setStatus(lv >= k.getRequiredLevel() ? "DONE" : "NOT_DONE");
            }
            total += s.getScore();
            r.getDetails().add(s);
        }
        total = Math.round(total * 100.0) / 100.0;
        r.setTotal(total);
        r.setComputed(true);
        resultDAO.upsert(candidateId, job.getId(), job.getCriteriaVersion(), total, GSON.toJson(r.getDetails()));
        return r;
    }
}