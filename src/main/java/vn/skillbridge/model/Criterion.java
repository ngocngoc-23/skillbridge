package vn.skillbridge.model;

public class Criterion {
    private int skillId, requiredLevel; private String skillName; private double weight;
    public int getSkillId() { return skillId; } public void setSkillId(int v) { skillId = v; }
    public String getSkillName() { return skillName; } public void setSkillName(String v) { skillName = v; }
    public int getRequiredLevel() { return requiredLevel; } public void setRequiredLevel(int v) { requiredLevel = v; }
    public double getWeight() { return weight; } public void setWeight(double v) { weight = v; }
}
