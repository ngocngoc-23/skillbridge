package vn.skillbridge.service;

import com.google.gson.Gson;
import java.sql.SQLException;
import java.text.Normalizer;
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
    private static final Map<String, String> TOKEN_ALIASES = createAliases();

    private static Map<String, String> createAliases() {
        Map<String, String> m = new HashMap<>();
        m.put("reactjs", "react");
        m.put("vuejs", "vue");
        m.put("angularjs", "angular");
        m.put("nodejs", "node");
        m.put("nextjs", "next");
        m.put("js", "javascript");
        m.put("ts", "typescript");
        m.put("css3", "css");
        m.put("html5", "html");
        return Collections.unmodifiableMap(m);
    }

    public MatchResult compute(int candidateId, Job job) throws SQLException {
        return compute(candidateId, job, skillDAO.listCandidateSkills(candidateId));
    }

    public MatchResult compute(int candidateId, Job job, List<Skill> candidateSkills) throws SQLException {
        List<Criterion> criteria = criterionDAO.listByJob(job.getId(), job.getCriteriaVersion());
        return compute(candidateId, job, criteria, candidateSkills);
    }

    public MatchResult compute(int candidateId, Job job, Map<Integer, Integer> levels) throws SQLException {
        List<Skill> candidateSkills = new ArrayList<>();
        if (levels != null) {
            for (Map.Entry<Integer, Integer> e : levels.entrySet()) {
                if (e.getValue() != null) {
                    candidateSkills.add(new Skill(e.getKey(), null, e.getValue()));
                }
            }
        }
        List<Criterion> criteria = criterionDAO.listByJob(job.getId(), job.getCriteriaVersion());
        return compute(candidateId, job, criteria, candidateSkills);
    }

    public MatchResult compute(int candidateId, Job job, List<Criterion> criteria, List<Skill> candidateSkills) throws SQLException {
        MatchResult r = new MatchResult();
        r.setJobId(job.getId());
        r.setCriteriaVersion(job.getCriteriaVersion());
        if (criteria == null || criteria.isEmpty()) {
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

        Map<Integer, Integer> levelById = new HashMap<>();
        if (candidateSkills != null) {
            for (Skill sk : candidateSkills) {
                if (sk.getLevel() != null) {
                    levelById.put(sk.getId(), sk.getLevel());
                }
            }
        }

        double total = 0;
        for (Criterion k : criteria) {
            CriterionScore s = new CriterionScore();
            s.setSkillName(k.getSkillName());
            s.setRequiredLevel(k.getRequiredLevel());
            s.setWeight(k.getWeight());
            Integer lv = resolveCandidateLevel(k, levelById, candidateSkills);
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

    private Integer resolveCandidateLevel(Criterion k, Map<Integer, Integer> levelById, List<Skill> candidateSkills) {
        Integer exact = levelById.get(k.getSkillId());
        if (exact != null) {
            return exact;
        }
        if (candidateSkills == null || candidateSkills.isEmpty() || k.getSkillName() == null) {
            return null;
        }
        int bestRank = 0;
        Integer bestLevel = null;
        for (Skill cs : candidateSkills) {
            if (cs.getLevel() == null || cs.getName() == null) {
                continue;
            }
            int rank = matchRank(k.getSkillName(), cs.getName());
            if (rank > bestRank || (rank > 0 && rank == bestRank && cs.getLevel() > bestLevel)) {
                bestRank = rank;
                bestLevel = cs.getLevel();
            }
        }
        return bestLevel;
    }

    /** Tra ve muc do khop ten ky nang: 3 = khop tuyet doi, 2 = khop cum/phan doan, 1 = khop token/loi chinh ta, 0 = khong khop. */
    static int matchRank(String requiredName, String candidateName) {
        String rn = norm(requiredName);
        String cn = norm(candidateName);
        if (rn.isEmpty() || cn.isEmpty()) {
            return 0;
        }
        if (compact(rn).equals(compact(cn))) {
            return 3;
        }

        List<List<String>> reqSegments = splitSegments(rn);
        List<List<String>> candSegments = splitSegments(cn);
        for (List<String> rs : reqSegments) {
            for (List<String> cs : candSegments) {
                if (!rs.isEmpty() && rs.equals(cs)) {
                    return 2;
                }
            }
        }

        List<String> reqTokens = coreTokens(rn);
        List<String> candTokens = coreTokens(cn);
        if (reqTokens.isEmpty() || candTokens.isEmpty()) {
            return 0;
        }
        if (reqTokens.equals(candTokens)) {
            return 2;
        }

        Set<String> candSet = new HashSet<>(candTokens);
        if (candSet.containsAll(reqTokens)) {
            return 1;
        }

        List<String> reqWithoutPrefix = stripGenericPrefix(reqTokens);
        if (!reqWithoutPrefix.isEmpty() && reqWithoutPrefix.equals(candTokens)) {
            return 2;
        }

        if (reqTokens.size() == 1) {
            String rt = reqTokens.get(0);
            if (rt.length() >= 4) {
                for (String ct : candTokens) {
                    if (ct.length() >= 4 && ct.charAt(0) == rt.charAt(0) && levenshtein(rt, ct) <= 1) {
                        return 1;
                    }
                }
            }
        }
        return 0;
    }

    private static List<List<String>> splitSegments(String normalized) {
        String[] parts = normalized.split("[/&,()+;]+");
        List<List<String>> out = new ArrayList<>();
        for (String p : parts) {
            List<String> toks = coreTokens(p);
            if (!toks.isEmpty()) {
                out.add(toks);
            }
        }
        return out;
    }

    private static List<String> coreTokens(String normalized) {
        String cleaned = normalized
                .replaceAll("\\bco ban\\b", " ")
                .replaceAll("\\bnang cao\\b", " ")
                .replaceAll("\\bbasic\\b", " ")
                .replaceAll("\\badvanced\\b", " ");
        String[] raw = cleaned.split("[^a-z0-9]+");
        List<String> out = new ArrayList<>();
        for (String r : raw) {
            if (r.isEmpty() || "va".equals(r) || "and".equals(r) || "with".equals(r)) {
                continue;
            }
            out.add(TOKEN_ALIASES.getOrDefault(r, r));
        }
        return out;
    }

    private static List<String> stripGenericPrefix(List<String> tokens) {
        if (tokens.size() >= 3) {
            String firstTwo = tokens.get(0) + " " + tokens.get(1);
            if ("phan mem".equals(firstTwo) || "ky nang".equals(firstTwo)
                    || "thiet ke".equals(firstTwo) || "lap trinh".equals(firstTwo)
                    || "nghiep vu".equals(firstTwo)) {
                return tokens.subList(2, tokens.size());
            }
        }
        return tokens;
    }

    private static String norm(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s.trim().toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd');
    }

    private static String compact(String s) {
        return s.replaceAll("[^a-z0-9]+", "");
    }

    private static int levenshtein(String a, String b) {
        int n = a.length(), m = b.length();
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;
        for (int i = 1; i <= n; i++) {
            curr[0] = i;
            for (int j = 1; j <= m; j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                curr[j] = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[m];
    }
}