import java.util.*;
import java.util.stream.Collectors;

public class Controller {
    private final Store db;
    private final View v;

    public Controller(Store db, View v) { this.db = db; this.v = v; }

    public void run() {
        v.title("Registration ");
        v.loginMenu();                        
        String id = v.readLine();             

        Optional<Student> ou = db.students.stream()
                .filter(s -> s.id.equals(id))
                .findFirst();

        if (ou.isEmpty()) {
            v.msg("ID not found");
            return;
        }

        Student user = ou.get();
        if (user.isAdmin) {
            adminHomeLoop();                  // go to admin menu directly (no password)
        } else {
            if (user.age() < 15) { v.msg("Age must be at least 15"); return; }
            studentHomeLoop(user);
        }
    }

    /* ===== Student flow ===== */
    private void studentHomeLoop(Student me){
        while (true){
            v.studentHome(me);
            String c = v.readLine();
            if ("1".equals(c)) studentProfileView(me);
            else if ("2".equals(c)) registerPage(me);
            else if ("0".equals(c)) break;
            else v.msg("Unknown command");
        }
    }

    private void studentProfileView(Student s){
        Map<String,Subject> mapSub = db.subjects.stream().collect(Collectors.toMap(x->x.id,x->x));
        List<RegisteredSubject> rs = db.regs.stream().filter(r->r.studentId.equals(s.id)).collect(Collectors.toList());
        v.studentProfile(s, rs, mapSub);
    }

    private void registerPage(Student me){
        Set<String> mySub = db.regs.stream().filter(r->r.studentId.equals(me.id)).map(r->r.subjectId).collect(Collectors.toSet());
        Map<String,Subject> mapSub = db.subjects.stream().collect(Collectors.toMap(x->x.id,x->x));
        List<SubjectStructure> curList = db.structs.stream().filter(ss->ss.curriculumId.equals(me.curriculumId)).collect(Collectors.toList());
        Set<String> inCurr = curList.stream().map(ss->ss.subjectId).collect(Collectors.toSet());
        List<Subject> available = db.subjects.stream()
            .filter(su -> inCurr.contains(su.id) && !mySub.contains(su.id))
            .collect(Collectors.toList());

        v.registrationPage(me, available);
        while (true){
            String code = v.readLine();
            if (code.equalsIgnoreCase("back")) break;
            Optional<Subject> os = available.stream().filter(s->s.id.equals(code)).findFirst();
            if (os.isEmpty()){ v.msg("Subject not found"); continue; }
            Subject chosen = os.get();
            if (!prereqPassed(me.id, chosen.prereq)) { v.msg("Prerequisite not passed yet"); continue; }
            db.regs.add(newReg(me.id, chosen.id));
            try { db.saveAll(); } catch (Exception ignored) {}
            v.msg("Registered. Returning to profile…");
            studentProfileView(me);
            break;
        }
    }

    private boolean prereqPassed(String studentId, String prereq){
        if (prereq==null || prereq.isBlank()) return true;
        for (RegisteredSubject r: db.regs){
            if (r.studentId.equals(studentId) && prereq.equals(r.subjectId)){
                if (r.grade!=null && !r.grade.isBlank() && !"F".equalsIgnoreCase(r.grade)) return true;
            }
        }
        return false;
    }

    private RegisteredSubject newReg(String sid, String sub){
        RegisteredSubject r = new RegisteredSubject();
        r.studentId=sid; r.subjectId=sub; r.grade="";
        return r;
    }

    /* ===== Admin flow ===== */
    private void adminHomeLoop(){
        while (true){
            v.adminHome();
            String c = v.readLine();
            if ("1".equals(c)) adminStudentList();
            else if ("2".equals(c)) adminGrade();
            else if ("0".equals(c)) break;
            else v.msg("Unknown command");
        }
    }

    private void adminStudentList(){
        List<Student> list = db.students.stream().filter(s->!s.isAdmin).collect(Collectors.toList());
        v.listStudents(list);
        while (true){
            String cmd = v.readLine();
            if (cmd.equalsIgnoreCase("back")) break;
            if (cmd.startsWith("search ")) {
                String q = cmd.substring(7).toLowerCase();
                list = db.students.stream().filter(s->!s.isAdmin).filter(s ->
                    s.fullName().toLowerCase().contains(q) || s.id.contains(q) || s.email.toLowerCase().contains(q)
                ).collect(Collectors.toList());
            } else if (cmd.startsWith("filter ")) {
                String sch = cmd.substring(7).trim();
                list = db.students.stream().filter(s->!s.isAdmin && s.school.equalsIgnoreCase(sch)).collect(Collectors.toList());
            } else if (cmd.startsWith("sort ")) {
                String k = cmd.substring(5).trim();
                if (k.equals("name")) list.sort(Comparator.comparing((Student s)->s.firstName).thenComparing(s->s.lastName));
                else if (k.equals("age")) list.sort(Comparator.comparingInt(Student::age));
            } else if (cmd.equals("show")) {
                for (Student s: list) v.studentRow(s);
                v.msg("Type a student id to open profile, or 'back'");
            } else if (cmd.matches("\\d+")) {
                Optional<Student> os = db.students.stream().filter(s->s.id.equals(cmd)).findFirst();
                if (os.isPresent()){
                    studentProfileView(os.get());
                    v.listStudents(list);
                } else v.msg("Not found");
            } else v.msg("Try: search/filter/sort/show/back");
        }
    }

    private void adminGrade(){
        Map<String,Student> mapStu = db.students.stream().collect(Collectors.toMap(s->s.id,s->s));
        Map<String,Subject> mapSub = db.subjects.stream().collect(Collectors.toMap(s->s.id,s->s));
        v.gradePage(db.regs, mapStu, mapSub);
        while (true){
            String line = v.readLine();
            if (line.equalsIgnoreCase("back")) break;
            String[] p = line.split("\\s+");
            if (p.length!=3){ v.msg("Format: <studentId> <subjectId> <grade>"); continue; }
            String sid=p[0], sub=p[1], g=p[2].toUpperCase();
            if (!Utils.validGrades().contains(g)){ v.msg("Invalid grade"); continue; }
            Optional<RegisteredSubject> or = db.regs.stream().filter(r->r.studentId.equals(sid)&&r.subjectId.equals(sub)).findFirst();
            if (or.isEmpty()){ v.msg("Record not found"); continue; }
            or.get().grade=g;
            try { db.saveAll(); } catch (Exception ignored) {}
            v.msg("Saved");
            v.gradePage(db.regs, mapStu, mapSub);
        }
    }
}
