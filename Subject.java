public class Subject {
    public String id, name, teacher, prereq;
    public int credits;

    public static String csvHeader() { return "subjectId,name,credits,teacher,prereq"; }
    public String toCsv() {
        return String.join(",", id, name, String.valueOf(credits), teacher, prereq==null?"":prereq);
    }
    public static Subject fromCsv(String line) {
        String[] p = Utils.splitCsv(line,5);
        Subject s = new Subject();
        s.id=p[0]; s.name=p[1]; s.credits=Integer.parseInt(p[2]); s.teacher=p[3];
        s.prereq=p[4].isEmpty()?null:p[4];
        return s;
    }
}
