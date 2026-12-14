package vn.skillbridge.dao;

import java.sql.*;
import java.util.*;
import vn.skillbridge.model.Criterion;
import vn.skillbridge.util.DBUtil;

public class CriterionDAO {
    public List<Criterion> listByJob(int jobId, int version) throws SQLException {
        List<Criterion> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT cr.skill_id, s.name, cr.required_level, cr.weight FROM CRITERION cr JOIN SKILL s ON s.skill_id=cr.skill_id " +
                "WHERE cr.job_id=? AND cr.version_no=? ORDER BY cr.weight DESC, s.name")) {
            ps.setInt(1, jobId); ps.setInt(2, version);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Criterion k = new Criterion();
                    k.setSkillId(rs.getInt(1)); k.setSkillName(rs.getString(2)); k.setRequiredLevel(rs.getInt(3)); k.setWeight(rs.getDouble(4));
                    out.add(k);
                }
            }
        }
        return out;
    }

    /** Nap toan bo tieu chi cho cac tin dang mo (theo criteria_version hien tai) trong 1 truy van. */
    public Map<Integer, List<Criterion>> mapOpenJobCriteria() throws SQLException {
        Map<Integer, List<Criterion>> out = new HashMap<>();
        String sql = "SELECT j.job_id, cr.skill_id, s.name, cr.required_level, cr.weight " +
                     "FROM JOB j " +
                     "JOIN CRITERION cr ON cr.job_id = j.job_id AND cr.version_no = j.criteria_version " +
                     "JOIN SKILL s ON s.skill_id = cr.skill_id " +
                     "WHERE j.status = 'OPEN' AND j.deadline >= CAST(GETDATE() AS DATE) " +
                     "ORDER BY j.job_id, cr.weight DESC, s.name";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int jobId = rs.getInt(1);
                Criterion k = new Criterion();
                k.setSkillId(rs.getInt(2));
                k.setSkillName(rs.getString(3));
                k.setRequiredLevel(rs.getInt(4));
                k.setWeight(rs.getDouble(5));
                out.computeIfAbsent(jobId, id -> new ArrayList<>()).add(k);
            }
        }
        return out;
    }
}
