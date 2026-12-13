package vn.skillbridge.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import vn.skillbridge.util.DBUtil;

public class MatchResultDAO {

    public void upsert(int candidateId, int jobId, int version, double total, String detailJson) throws SQLException {
        String sql =
                "MERGE MATCH_RESULT AS t " +
                "USING (SELECT ? AS cid, ? AS jid) AS s " +
                "ON t.candidate_id = s.cid AND t.job_id = s.jid " +
                "WHEN MATCHED THEN UPDATE SET " +
                "    criteria_version = ?, " +
                "    total_score = ?, " +
                "    detail_json = ?, " +
                "    computed_at = SYSDATETIME() " +
                "WHEN NOT MATCHED THEN INSERT (candidate_id, job_id, criteria_version, total_score, detail_json) " +
                "VALUES (s.cid, s.jid, ?, ?, ?);";

        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            ps.setInt(2, jobId);
            ps.setInt(3, version);
            ps.setDouble(4, total);
            ps.setString(5, detailJson);
            ps.setInt(6, version);
            ps.setDouble(7, total);
            ps.setString(8, detailJson);
            ps.executeUpdate();
        }
    }

    public Double findScore(int candidateId, int jobId, int criteriaVersion) throws SQLException {
        String sql =
                "SELECT total_score FROM MATCH_RESULT " +
                "WHERE candidate_id = ? AND job_id = ? AND criteria_version = ?";

        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            ps.setInt(2, jobId);
            ps.setInt(3, criteriaVersion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total_score");
                }
                return null;
            }
        }
    }

    public Map<Integer, Double> findScoresByCandidate(int candidateId) throws SQLException {
        String sql =
                "SELECT mr.job_id, mr.total_score " +
                "FROM MATCH_RESULT mr " +
                "INNER JOIN JOB j ON j.job_id = mr.job_id " +
                "WHERE mr.candidate_id = ? AND mr.criteria_version = j.criteria_version";

        Map<Integer, Double> result = new HashMap<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getInt("job_id"), rs.getDouble("total_score"));
                }
            }
        }
        return result;
    }

    public Map<Integer, Double> recalculateForCandidate(int candidateId) throws SQLException {
        Map<Integer, Integer> candSkills = loadCandidateSkills(candidateId);
        Map<Integer, JobCriteriaSpec> openJobs = loadOpenJobCriteria();
        Map<Integer, Double> scoreMap = new LinkedHashMap<>();

        for (Map.Entry<Integer, JobCriteriaSpec> entry : openJobs.entrySet()) {
            int jobId = entry.getKey();
            JobCriteriaSpec spec = entry.getValue();

            double totalWeight = 0.0;
            double weightedSum = 0.0;
            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            for (CriterionItem item : spec.items) {
                double w = item.weight;
                totalWeight += w;
                int userLevel = candSkills.getOrDefault(item.skillId, 0);

                double ratio = item.requiredLevel <= 0
                        ? 1.0
                        : Math.min(1.0, (double) userLevel / (double) item.requiredLevel);
                double contribution = ratio * w;
                weightedSum += contribution;

                if (!first) {
                    json.append(",");
                }
                first = false;
                json.append("{\"skillId\":").append(item.skillId)
                    .append(",\"userLevel\":").append(userLevel)
                    .append(",\"requiredLevel\":").append(item.requiredLevel)
                    .append(",\"weight\":").append(w)
                    .append(",\"fitPct\":").append(round2(ratio * 100.0))
                    .append("}");
            }
            json.append("]");

            double totalScore = totalWeight > 0 ? round2((weightedSum / totalWeight) * 100.0) : 0.0;
            upsert(candidateId, jobId, spec.criteriaVersion, totalScore, json.toString());
            scoreMap.put(jobId, totalScore);
        }

        return scoreMap;
    }

    private Map<Integer, Integer> loadCandidateSkills(int candidateId) throws SQLException {
        String sql = "SELECT skill_id, skill_level FROM CAND_SKILL WHERE candidate_id = ?";
        Map<Integer, Integer> map = new HashMap<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getInt("skill_id"), rs.getInt("skill_level"));
                }
            }
        }
        return map;
    }

    private Map<Integer, JobCriteriaSpec> loadOpenJobCriteria() throws SQLException {
        String sql =
                "SELECT j.job_id, j.criteria_version, c.skill_id, c.required_level, c.weight " +
                "FROM JOB j " +
                "LEFT JOIN CRITERION c ON c.job_id = j.job_id AND c.version_no = j.criteria_version " +
                "WHERE j.status = 'OPEN' " +
                "ORDER BY j.job_id ASC, c.criterion_id ASC";

        Map<Integer, JobCriteriaSpec> map = new LinkedHashMap<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int jobId = rs.getInt("job_id");
                int version = rs.getInt("criteria_version");
                JobCriteriaSpec spec = map.computeIfAbsent(jobId, id -> new JobCriteriaSpec(id, version));

                int skillId = rs.getInt("skill_id");
                if (!rs.wasNull()) {
                    int reqLevel = rs.getInt("required_level");
                    double weight = rs.getDouble("weight");
                    spec.items.add(new CriterionItem(skillId, reqLevel, weight));
                }
            }
        }
        return map;
    }

    private static double round2(double val) {
        return Math.round(val * 100.0) / 100.0;
    }

    private static final class JobCriteriaSpec {
        final int jobId;
        final int criteriaVersion;
        final java.util.List<CriterionItem> items = new java.util.ArrayList<>();

        JobCriteriaSpec(int jobId, int criteriaVersion) {
            this.jobId = jobId;
            this.criteriaVersion = criteriaVersion;
        }
    }

    private static final class CriterionItem {
        final int skillId;
        final int requiredLevel;
        final double weight;

        CriterionItem(int skillId, int requiredLevel, double weight) {
            this.skillId = skillId;
            this.requiredLevel = requiredLevel;
            this.weight = weight;
        }
    }
}