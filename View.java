import java.util.*;

public class View {
    private final Scanner sc;
    public View(Scanner sc){ this.sc = sc; }

    public void title(String t){
        System.out.println("\n==== " + t + " ====");
    }

    public void line(){
        System.out.println("--------------------------------");
    }

    public void loginMenu(){
        System.out.print("ID: ");
    }

    public void adminHome(){
        title("Admin Menu");
        System.out.println("1) Students overview");
        System.out.println("2) Enter grades");
        System.out.println("0) Exit");
        System.out.print("Select: ");
    }

    public void studentHome(Student s){
        title("Student Home: " + s.fullName());
        System.out.println("1) View profile");
        System.out.println("2) Register subjects");
        System.out.println("0) Exit");
        System.out.print("Select: ");
    }

    public void listStudents(List<Student> list){
        title("Students Overview");
        System.out.println("Commands: search <text>, filter <school>, sort name|age, show");
        System.out.println("Type 'back' to return");
    }

    public void studentRow(Student s){
        System.out.println(s.id + " | " + s.fullName() + " | " + s.school + " | age " + s.age());
    }

    public void studentProfile(Student s, List<RegisteredSubject> rs, Map<String,Subject> mapSub){
        title("Student Profile");
        System.out.println("ID: " + s.id);
        System.out.println("Name: " + s.title + s.fullName());
        System.out.println("School: " + s.school);
        System.out.println("Email: " + s.email);
        System.out.println("Age: " + s.age());
        line();
        System.out.println("Registered / Graded subjects:");
        if (rs.isEmpty()) System.out.println("- none -");
        for (RegisteredSubject r: rs){
            Subject sub = mapSub.get(r.subjectId);
            String nm = (sub==null)? r.subjectId : sub.name;
            String g  = (r.grade==null || r.grade.isBlank()) ? "-" : r.grade;
            System.out.println(r.subjectId + " - " + nm + " | grade: " + g);
        }
    }

    public void registrationPage(Student s, List<Subject> available){
        title("Registration for " + s.fullName());
        System.out.println("Type subject code to add (e.g., 05501006) or 'back' to return");
        line();
        for (Subject sub: available){
            String pre = (sub.prereq!=null && !sub.prereq.isBlank()) ? " | prereq: " + sub.prereq : "";
            System.out.println(sub.id + " | " + sub.name + " (" + sub.credits + " credits) Teacher: " + sub.teacher + pre);
        }
    }

    public void gradePage(List<RegisteredSubject> toGrade, Map<String,Student> mapStu, Map<String,Subject> mapSub){
        title("Grade Entry");
        System.out.println("Format: <studentId> <subjectId> <grade>  e.g., 69050002 05501001 B+");
        System.out.println("Valid grades: " + String.join(",", Utils.validGrades()) + " | Type 'back' to return");
        line();
        System.out.println("Total registrations: " + toGrade.size());
        for (RegisteredSubject r: toGrade){
            Student st = mapStu.get(r.studentId);
            Subject sb = mapSub.get(r.subjectId);
            String stName = (st==null? "?" : st.fullName());
            String sbName = (sb==null? "?" : sb.name);
            String g = (r.grade==null || r.grade.isBlank()) ? "-" : r.grade;
            System.out.println(r.studentId + " " + stName + " | " + r.subjectId + " " + sbName + " | grade: " + g);
        }
    }

    public void msg(String s){
        System.out.println(s);
    }

    public String readLine(){
        System.out.print("> ");
        return sc.nextLine().trim();
    }
}
