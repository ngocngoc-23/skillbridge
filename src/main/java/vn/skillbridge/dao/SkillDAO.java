package vn.skillbridge.dao;

import java.sql.*;
import java.util.*;
import vn.skillbridge.model.Skill;
import vn.skillbridge.util.DBUtil;

public class SkillDAO {
    /** Toan bo danh muc ky nang, kem muc cua ung vien (null neu chua khai bao). */
    public List<Skill> listWithLevels(int candidateId) throws SQLException {
        List<Skill> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "SELECT s.skill_id, s.name, cs.skill_level FROM SKILL s " +
                "LEFT JOIN CAND_SKILL cs ON cs.skill_id=s.skill_id AND cs.candidate_id=? ORDER BY s.name")) {
            ps.setInt(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int lv = rs.getInt(3); Integer level = rs.wasNull() ? null : lv;
                    out.add(new Skill(rs.getInt(1), rs.getString(2), level));
                }
            }
        }
        return out;
    }

    /** levels: skillId -> muc (0..5); muc null = xoa khai bao (tro ve "chua co du lieu"). */
    public void saveLevels(int candidateId, Map<Integer, Integer> levels) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement del = c.prepareStatement("DELETE FROM CAND_SKILL WHERE candidate_id=? AND skill_id=?");
                 PreparedStatement mrg = c.prepareStatement(
                    "MERGE CAND_SKILL AS t USING (SELECT ? AS cid, ? AS sid) AS s ON t.candidate_id=s.cid AND t.skill_id=s.sid " +
                    "WHEN MATCHED THEN UPDATE SET skill_level=? WHEN NOT MATCHED THEN INSERT(candidate_id,skill_id,skill_level) VALUES(s.cid,s.sid,?);")) {
                for (Map.Entry<Integer, Integer> e : levels.entrySet()) {
                    if (e.getValue() == null) { del.setInt(1, candidateId); del.setInt(2, e.getKey()); del.executeUpdate(); }
                    else { mrg.setInt(1, candidateId); mrg.setInt(2, e.getKey()); mrg.setInt(3, e.getValue()); mrg.setInt(4, e.getValue()); mrg.executeUpdate(); }
                }
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }

    /** Luu muc ky nang theo ten ky nang (tu tao trong bang SKILL neu chua ton tai). */
    public void saveLevelsByNames(int candidateId, Map<String, Integer> nameLevels) throws SQLException {
        if (nameLevels == null || nameLevels.isEmpty()) return;
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                upsertNamedLevels(c, candidateId, nameLevels);
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    /** Dong bo toan bo ky nang cua ung vien theo danh sach gui len (them/cap nhat va xoa ky nang da bo). */
    public void replaceLevelsByNames(int candidateId, Map<String, Integer> nameLevels) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                List<Integer> keptSkillIds = upsertNamedLevels(c, candidateId, nameLevels);
                if (keptSkillIds.isEmpty()) {
                    try (PreparedStatement delAll = c.prepareStatement("DELETE FROM CAND_SKILL WHERE candidate_id = ?")) {
                        delAll.setInt(1, candidateId);
                        delAll.executeUpdate();
                    }
                } else {
                    StringBuilder placeholders = new StringBuilder();
                    for (int i = 0; i < keptSkillIds.size(); i++) {
                        if (i > 0) placeholders.append(',');
                        placeholders.append('?');
                    }
                    String delSql = "DELETE FROM CAND_SKILL WHERE candidate_id = ? AND skill_id NOT IN (" + placeholders + ")";
                    try (PreparedStatement del = c.prepareStatement(delSql)) {
                        del.setInt(1, candidateId);
                        for (int i = 0; i < keptSkillIds.size(); i++) {
                            del.setInt(i + 2, keptSkillIds.get(i));
                        }
                        del.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    private List<Integer> upsertNamedLevels(Connection c, int candidateId, Map<String, Integer> nameLevels) throws SQLException {
        List<Integer> keptSkillIds = new ArrayList<>();
        if (nameLevels == null || nameLevels.isEmpty()) return keptSkillIds;
        try (PreparedStatement mrg = c.prepareStatement(
                "MERGE CAND_SKILL AS t USING (SELECT ? AS cid, ? AS sid) AS s ON t.candidate_id=s.cid AND t.skill_id=s.sid " +
                "WHEN MATCHED THEN UPDATE SET skill_level=? WHEN NOT MATCHED THEN INSERT(candidate_id,skill_id,skill_level) VALUES(s.cid,s.sid,?);")) {
            for (Map.Entry<String, Integer> e : nameLevels.entrySet()) {
                String skillName = e.getKey() == null ? "" : e.getKey().trim();
                Integer lv = e.getValue();
                if (skillName.isEmpty() || lv == null) continue;

                int skillId = findOrCreateSkillId(c, skillName);
                keptSkillIds.add(skillId);
                mrg.setInt(1, candidateId);
                mrg.setInt(2, skillId);
                mrg.setInt(3, lv);
                mrg.setInt(4, lv);
                mrg.executeUpdate();
            }
        }
        return keptSkillIds;
    }

    private int findOrCreateSkillId(Connection c, String name) throws SQLException {
        String findSql = "SELECT TOP 1 skill_id FROM SKILL WHERE LOWER(LTRIM(RTRIM(name))) = LOWER(LTRIM(RTRIM(?)))";
        try (PreparedStatement ps = c.prepareStatement(findSql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("skill_id");
            }
        }
        String insSql = "INSERT INTO SKILL(name) OUTPUT INSERTED.skill_id VALUES (?)";
        try (PreparedStatement ps = c.prepareStatement(insSql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("Không thể tạo kỹ năng: " + name);
    }

    /** skillId -> level cua ung vien (chi cac ky nang da khai bao). */
    public Map<Integer, Integer> levelMap(int candidateId) throws SQLException {
        Map<Integer, Integer> m = new HashMap<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT skill_id, skill_level FROM CAND_SKILL WHERE candidate_id=?")) {
            ps.setInt(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) m.put(rs.getInt(1), rs.getInt(2)); }
        }
        return m;
    }

    /** Danh sach ky nang da khai bao cua ung vien (kem ten ky nang va muc danh gia). */
    public List<Skill> listCandidateSkills(int candidateId) throws SQLException {
        List<Skill> out = new ArrayList<>();
        String sql = "SELECT s.skill_id, s.name, cs.skill_level " +
                     "FROM CAND_SKILL cs JOIN SKILL s ON s.skill_id = cs.skill_id " +
                     "WHERE cs.candidate_id = ? ORDER BY s.name";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new Skill(rs.getInt(1), rs.getString(2), rs.getInt(3)));
                }
            }
        }
        return out;
    }
}