package vn.skillbridge.model;

/** Ky nang trong danh muc; level = muc cua ung vien (null neu chua khai bao). */
public class Skill {
    private int id; private String name; private Integer level;
    public Skill() {}
    public Skill(int id, String name, Integer level) { this.id = id; this.name = name; this.level = level; }
    public int getId() { return id; } public void setId(int v) { id = v; }
    public String getName() { return name; } public void setName(String v) { name = v; }
    public Integer getLevel() { return level; } public void setLevel(Integer v) { level = v; }
}
