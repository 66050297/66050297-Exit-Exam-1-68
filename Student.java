import java.time.*;
import java.time.format.DateTimeFormatter;

public class Student {
    public String id, title, firstName, lastName, birthDate, school, email, curriculumId;
    public boolean isAdmin;

    public int age() {
        try {
            DateTimeFormatter f = DateTimeFormatter.ofPattern("d/M/yyyy");
            LocalDate dob = LocalDate.parse(birthDate, f);
            return Period.between(dob, LocalDate.now()).getYears();
        } catch (Exception e) { return 0; }
    }
    public String fullName() { return firstName + " " + lastName; }

    public static String csvHeader() {
        return "studentId,title,firstName,lastName,birthDate,school,email,curriculumId,isAdmin";
    }
    public String toCsv() {
        return String.join(",", id,title,firstName,lastName,birthDate,school,email,curriculumId,String.valueOf(isAdmin));
    }
    public static Student fromCsv(String line) {
        String[] p = Utils.splitCsv(line,9);
        Student s = new Student();
        s.id=p[0]; s.title=p[1]; s.firstName=p[2]; s.lastName=p[3];
        s.birthDate=p[4]; s.school=p[5]; s.email=p[6]; s.curriculumId=p[7];
        s.isAdmin=Boolean.parseBoolean(p[8]);
        return s;
    }
}
