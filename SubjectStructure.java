public class SubjectStructure {
    public String curriculumId, curriculumName, deptName, subjectId;
    public int term; // 1 or 2

    public static String csvHeader() { return "curriculumId,curriculumName,deptName,subjectId,term"; }
    public String toCsv() {
        return String.join(",", curriculumId,curriculumName,deptName,subjectId,String.valueOf(term));
    }
    public static SubjectStructure fromCsv(String line) {
        String[] p = Utils.splitCsv(line,5);
        SubjectStructure ss = new SubjectStructure();
        ss.curriculumId=p[0]; ss.curriculumName=p[1]; ss.deptName=p[2]; ss.subjectId=p[3]; ss.term=Integer.parseInt(p[4]);
        return ss;
    }
}
