package vn.skillbridge.model;

/** Ket qua cua mot tieu chi. status: DONE (dat) / NOT_DONE (chua dat) / NO_DATA (chua co du lieu). */
public class CriterionScore {
    private String skillName, status; private int requiredLevel; private Integer candidateLevel;
    private double weight, score;
    public String getSkillName() { return skillName; } public void setSkillName(String v) { skillName = v; }
    public String getStatus() { return status; } public void setStatus(String v) { status = v; }
    public int getRequiredLevel() { return requiredLevel; } public void setRequiredLevel(int v) { requiredLevel = v; }
    public Integer getCandidateLevel() { return candidateLevel; } public void setCandidateLevel(Integer v) { candidateLevel = v; }
    public double getWeight() { return weight; } public void setWeight(double v) { weight = v; }
    public double getScore() { return score; } public void setScore(double v) { score = v; }
}
