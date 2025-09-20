public class RegisteredSubject {
    public String studentId, subjectId, grade; 

    public static String csvHeader() { return "studentId,subjectId,grade"; }
    public String toCsv() {
        return String.join(",", studentId, subjectId, grade==null?"":grade);
    }
    public static RegisteredSubject fromCsv(String line) {
        String[] p = Utils.splitCsv(line,3);
        RegisteredSubject r = new RegisteredSubject();
        r.studentId=p[0]; r.subjectId=p[1]; r.grade=p[2];
        return r;
    }
}
