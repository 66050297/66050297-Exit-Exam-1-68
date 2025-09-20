import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class Store {
    static final String DATA_DIR = "data";
    static final String STUDENTS_CSV = DATA_DIR + "/students.csv";
    static final String SUBJECTS_CSV = DATA_DIR + "/subjects.csv";
    static final String STRUCT_CSV  = DATA_DIR + "/subject_structure.csv";
    static final String REG_CSV     = DATA_DIR + "/registered_subject.csv";

    public List<Student> students = new ArrayList<>();
    public List<Subject> subjects = new ArrayList<>();
    public List<SubjectStructure> structs = new ArrayList<>();
    public List<RegisteredSubject> regs = new ArrayList<>();

    public void loadAll() throws Exception {
        ensureData();
        students = Utils.readCsv(STUDENTS_CSV).stream().skip(1).filter(x->!x.isBlank()).map(Student::fromCsv).collect(Collectors.toList());
        subjects = Utils.readCsv(SUBJECTS_CSV).stream().skip(1).filter(x->!x.isBlank()).map(Subject::fromCsv).collect(Collectors.toList());
        structs  = Utils.readCsv(STRUCT_CSV ).stream().skip(1).filter(x->!x.isBlank()).map(SubjectStructure::fromCsv).collect(Collectors.toList());
        regs     = Utils.readCsv(REG_CSV    ).stream().skip(1).filter(x->!x.isBlank()).map(RegisteredSubject::fromCsv).collect(Collectors.toList());
    }
    public void saveAll() throws Exception {
        Utils.writeCsv(STUDENTS_CSV, Utils.concat(Student.csvHeader(), students, Student::toCsv));
        Utils.writeCsv(SUBJECTS_CSV, Utils.concat(Subject.csvHeader(), subjects, Subject::toCsv));
        Utils.writeCsv(STRUCT_CSV , Utils.concat(SubjectStructure.csvHeader(), structs, SubjectStructure::toCsv));
        Utils.writeCsv(REG_CSV    , Utils.concat(RegisteredSubject.csvHeader(), regs, RegisteredSubject::toCsv));
    }

    private void ensureData() throws Exception {
        Files.createDirectories(Paths.get(DATA_DIR));
        if (!Files.exists(Paths.get(STUDENTS_CSV))) {
            List<String> rows = new ArrayList<>();
            rows.add(Student.csvHeader());
            rows.add("69050001,นาย,แกล้ง,ทำดี,12/3/2007,กรุงเทพกรีฑา,a@example.com,10000001,FALSE");
            rows.add("69050002,นางสาว,บรรจง,สร้างภาพ,2/11/2007,กรุงเทพกรีฑา,b@example.com,10000001,FALSE");
            rows.add("69050003,นาย,คิด,ไม่ออก,21/5/2006,กรุงเทพกรีฑา,c@example.com,10000001,FALSE");
            rows.add("69050004,นางสาว,บอก,ไม่ถูก,15/1/2006,ราชมังครา,d@example.com,20000001,FALSE");
            rows.add("69050005,นาย,ข้าว,หอม,30/8/2007,ราชมังครา,e@example.com,20000001,FALSE");
            rows.add("69050006,นาย,หนึ่ง,เอ,1/2/2007,กรุงเทพกรีฑา,f@example.com,10000001,FALSE");
            rows.add("69050007,นางสาว,สอง,บี,3/3/2007,กรุงเทพกรีฑา,g@example.com,10000001,FALSE");
            rows.add("69050008,นาย,สาม,ซี,4/4/2007,ราชมังครา,h@example.com,20000001,FALSE");
            rows.add("69050009,นางสาว,สี่,ดี,5/5/2007,ราชมังครา,i@example.com,20000001,FALSE");
            rows.add("69050010,นาย,ห้า,อี,6/6/2007,ราชมังครา,j@example.com,20000001,FALSE");
            rows.add("00000000,คุณ,แอดมิน,ระบบ,1/1/1990,สำนักงานใหญ่,admin@example.com,00000000,TRUE");
            Utils.writeCsv(STUDENTS_CSV, rows);
        }
        if (!Files.exists(Paths.get(SUBJECTS_CSV))) {
            List<String> rows = new ArrayList<>();
            rows.add(Subject.csvHeader());
            rows.add("05501001,คณิตพื้นฐาน 1,3,อ.สมชาย,");
            rows.add("05501002,คณิตพื้นฐาน 2,3,อ.สมชาย,05501001");
            rows.add("05501003,ฟิสิกส์พื้นฐาน,3,อ.สุดา,");
            rows.add("05501004,เคมีพื้นฐาน,3,อ.ปริญญา,");
            rows.add("05501005,ชีวะพื้นฐาน,3,อ.วรรณา,");
            rows.add("90690001,ภาษาไทยเพื่อการสื่อสาร,2,อ.กชกร,");
            rows.add("90690002,ภาษาอังกฤษพื้นฐาน,2,อ.มาร์ค,");
            rows.add("05501006,เขียนโปรแกรมเบื้องต้น,3,อ.ไอที,");
            rows.add("05501007,โครงสร้างข้อมูลเบื้องต้น,3,อ.ไอที,05501006");
            rows.add("05501008,ฐานข้อมูลเบื้องต้น,3,อ.ไอที,05501006");
            Utils.writeCsv(SUBJECTS_CSV, rows);
        }
        if (!Files.exists(Paths.get(STRUCT_CSV))) {
            List<String> rows = new ArrayList<>();
            rows.add(SubjectStructure.csvHeader());
            // หลักสูตร 10000001
            rows.add("10000001,หลักสูตรวิทย์-คอม,วิทยาการคอมพิวเตอร์,05501001,1");
            rows.add("10000001,หลักสูตรวิทย์-คอม,วิทยาการคอมพิวเตอร์,05501003,1");
            rows.add("10000001,หลักสูตรวิทย์-คอม,วิทยาการคอมพิวเตอร์,90690001,1");
            rows.add("10000001,หลักสูตรวิทย์-คอม,วิทยาการคอมพิวเตอร์,05501006,2");
            rows.add("10000001,หลักสูตรวิทย์-คอม,วิทยาการคอมพิวเตอร์,05501007,2");
            rows.add("10000001,หลักสูตรวิทย์-คอม,วิทยาการคอมพิวเตอร์,90690002,2");
            // หลักสูตร 20000001
            rows.add("20000001,หลักสูตรวิทย์-ทั่วไป,วิทยาศาสตร์,05501001,1");
            rows.add("20000001,หลักสูตรวิทย์-ทั่วไป,วิทยาศาสตร์,05501004,1");
            rows.add("20000001,หลักสูตรวิทย์-ทั่วไป,วิทยาศาสตร์,90690001,1");
            rows.add("20000001,หลักสูตรวิทย์-ทั่วไป,วิทยาศาสตร์,05501005,2");
            rows.add("20000001,หลักสูตรวิทย์-ทั่วไป,วิทยาศาสตร์,05501002,2");
            rows.add("20000001,หลักสูตรวิทย์-ทั่วไป,วิทยาศาสตร์,90690002,2");
            Utils.writeCsv(STRUCT_CSV, rows);
        }
        if (!Files.exists(Paths.get(REG_CSV))) {
            List<String> rows = new ArrayList<>();
            rows.add(RegisteredSubject.csvHeader());
            rows.add("69050001,05501001,A");
            rows.add("69050001,05501003,B+");
            rows.add("69050002,05501001,");
            Utils.writeCsv(REG_CSV, rows);
        }
    }
}
