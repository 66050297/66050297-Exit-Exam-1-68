import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class GuiApp extends JFrame {
    private final Store db = new Store();
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private LoginPanel loginPanel;
    private AdminPanel adminPanel;
    private StudentPanel studentPanel;

    public GuiApp() {
        setTitle("Pre-Registration System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);
        try { db.loadAll(); } catch (Exception e) { JOptionPane.showMessageDialog(this, "Load data failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
        loginPanel = new LoginPanel();
        adminPanel = new AdminPanel();
        studentPanel = new StudentPanel();
        root.add(loginPanel, "login");
        root.add(adminPanel, "admin");
        root.add(studentPanel, "student");
        setContentPane(root);
        cards.show(root, "login");
    }

    private class LoginPanel extends JPanel {
        private final JTextField idField = new JTextField(20);
        private final JButton loginBtn = new JButton("Login");
        LoginPanel() {
            setLayout(new GridBagLayout());
            var gb = new GridBagConstraints();
            gb.insets = new Insets(8,8,8,8);
            gb.gridx=0; gb.gridy=0; add(new JLabel("ID:"), gb);
            gb.gridx=1; add(idField, gb);
            gb.gridx=1; gb.gridy=1; add(loginBtn, gb);
            loginBtn.addActionListener(e -> doLogin());
            idField.addActionListener(e -> doLogin());
        }
        void doLogin() {
            String id = idField.getText().trim();
            if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "Please enter ID"); return; }
            Optional<Student> ou = db.students.stream().filter(s -> s.id.equals(id)).findFirst();
            if (ou.isEmpty()) { JOptionPane.showMessageDialog(this, "ID not found"); return; }
            Student user = ou.get();
            if (user.isAdmin) { adminPanel.refreshAll(); cards.show(root, "admin"); }
            else {
                if (user.age() < 15) { JOptionPane.showMessageDialog(this, "Age must be at least 15"); return; }
                studentPanel.setStudent(user);
                cards.show(root, "student");
            }
        }
    }

    private class AdminPanel extends JPanel {
        private final JTabbedPane tabs = new JTabbedPane();
        private final JTextField searchField = new JTextField(18);
        private final JComboBox<String> filterSchool = new JComboBox<>();
        private final JComboBox<String> sortBy = new JComboBox<>(new String[]{"name","age"});
        private final JButton btnShow = new JButton("Show");
        private final JTable tblStudents = new JTable();
        private final JTable tblGrades = new JTable();
        private final JButton btnSaveGrades = new JButton("Save Grades");

        AdminPanel() {
            setLayout(new BorderLayout());
            buildStudentsTab();
            buildGradesTab();
            tabs.addTab("Students", buildStudentsPanel());
            tabs.addTab("Grades", buildGradesPanel());
            add(tabs, BorderLayout.CENTER);
        }

        private void buildStudentsTab() {
            tblStudents.setModel(new DefaultTableModel(new Object[]{"ID","Name","School","Age"}, 0){ public boolean isCellEditable(int r,int c){ return false; } });
            tblStudents.setRowHeight(22);
            btnShow.addActionListener(e -> refreshStudents());
        }

        private JPanel buildStudentsPanel() {
            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
            top.add(new JLabel("Search:")); top.add(searchField);
            top.add(new JLabel("  School:")); top.add(filterSchool);
            top.add(new JLabel("  Sort:")); top.add(sortBy);
            top.add(btnShow);
            JButton openProfile = new JButton("Open Profile");
            openProfile.addActionListener(e -> openStudentProfile());
            JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            south.add(openProfile);
            JPanel p = new JPanel(new BorderLayout());
            p.add(top, BorderLayout.NORTH);
            p.add(new JScrollPane(tblStudents), BorderLayout.CENTER);
            p.add(south, BorderLayout.SOUTH);
            return p;
        }

        private void openStudentProfile() {
            int row = tblStudents.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a student"); return; }
            String id = String.valueOf(tblStudents.getValueAt(row,0));
            db.students.stream().filter(s->s.id.equals(id)).findFirst().ifPresent(s -> {
                Map<String,Subject> mapSub = db.subjects.stream().collect(Collectors.toMap(x->x.id,x->x));
                List<RegisteredSubject> rs = db.regs.stream().filter(r->r.studentId.equals(s.id)).collect(Collectors.toList());
                StringBuilder sb = new StringBuilder();
                sb.append("ID: ").append(s.id).append("\n");
                sb.append("Name: ").append(s.title).append(s.fullName()).append("\n");
                sb.append("School: ").append(s.school).append("\n");
                sb.append("Email: ").append(s.email).append("\n");
                sb.append("Age: ").append(s.age()).append("\n\n");
                sb.append("Subjects:\n");
                if (rs.isEmpty()) sb.append("- none -");
                for (RegisteredSubject r : rs) {
                    Subject sub = mapSub.get(r.subjectId);
                    String nm = (sub==null)?r.subjectId:sub.name;
                    sb.append(r.subjectId).append(" - ").append(nm).append(" | grade: ").append((r.grade==null||r.grade.isBlank())?"-":r.grade).append("\n");
                }
                JOptionPane.showMessageDialog(this, sb.toString(), "Profile", JOptionPane.INFORMATION_MESSAGE);
            });
        }

        private void buildGradesTab() {
            tblGrades.setModel(new DefaultTableModel(new Object[]{"Student ID","Student","Subject ID","Subject","Grade"}, 0){ public boolean isCellEditable(int r,int c){ return c==4; } });
            tblGrades.setRowHeight(22);
            JComboBox<String> gradeBox = new JComboBox<>(Utils.validGrades().toArray(new String[0]));
            tblGrades.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(gradeBox));
            btnSaveGrades.addActionListener(e -> {
                DefaultTableModel m = (DefaultTableModel) tblGrades.getModel();
                for (int i=0;i<m.getRowCount();i++){
                    String sid = String.valueOf(m.getValueAt(i,0));
                    String sub = String.valueOf(m.getValueAt(i,2));
                    String g   = String.valueOf(m.getValueAt(i,4));
                    db.regs.stream().filter(r -> r.studentId.equals(sid) && r.subjectId.equals(sub)).findFirst().ifPresent(r -> r.grade = g);
                }
                try { db.saveAll(); JOptionPane.showMessageDialog(this, "Saved"); }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
            });
        }

        private JPanel buildGradesPanel() {
            JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            south.add(btnSaveGrades);
            JPanel p = new JPanel(new BorderLayout());
            p.add(new JScrollPane(tblGrades), BorderLayout.CENTER);
            p.add(south, BorderLayout.SOUTH);
            return p;
        }

        void refreshAll() {
            filterSchool.removeAllItems();
            filterSchool.addItem("(all)");
            new TreeSet<>(db.students.stream().filter(s->!s.isAdmin).map(s->s.school).collect(Collectors.toSet())).forEach(filterSchool::addItem);
            refreshStudents();
            refreshGrades();
        }

        private void refreshStudents() {
            String q = searchField.getText().trim().toLowerCase();
            String sch = (String) filterSchool.getSelectedItem();
            String sort = (String) sortBy.getSelectedItem();
            List<Student> list = db.students.stream().filter(s->!s.isAdmin).collect(Collectors.toList());
            if (!q.isEmpty()) list = list.stream().filter(s -> s.fullName().toLowerCase().contains(q) || s.id.contains(q) || s.email.toLowerCase().contains(q)).collect(Collectors.toList());
            if (sch != null && !"(all)".equals(sch)) { String t = sch; list = list.stream().filter(s -> s.school.equalsIgnoreCase(t)).collect(Collectors.toList()); }
            if ("name".equals(sort)) list.sort(Comparator.comparing((Student s)->s.firstName).thenComparing(s->s.lastName)); else list.sort(Comparator.comparingInt(Student::age));
            DefaultTableModel m = (DefaultTableModel) tblStudents.getModel();
            m.setRowCount(0);
            for (Student s : list) m.addRow(new Object[]{s.id, s.fullName(), s.school, s.age()});
        }

        private void refreshGrades() {
            Map<String,Student> mapStu = db.students.stream().collect(Collectors.toMap(s->s.id,s->s));
            Map<String,Subject> mapSub = db.subjects.stream().collect(Collectors.toMap(s->s.id,s->s));
            DefaultTableModel m = (DefaultTableModel) tblGrades.getModel();
            m.setRowCount(0);
            for (RegisteredSubject r : db.regs){
                Student st = mapStu.get(r.studentId);
                Subject sb = mapSub.get(r.subjectId);
                m.addRow(new Object[]{r.studentId, st==null?"?":st.fullName(), r.subjectId, sb==null?"?":sb.name, (r.grade==null||r.grade.isBlank())?"-":r.grade});
            }
        }
    }

    private class StudentPanel extends JPanel {
        private Student me;
        private final JLabel lblName = new JLabel("-");
        private final JLabel lblId = new JLabel("-");
        private final JLabel lblSchool = new JLabel("-");
        private final JLabel lblEmail = new JLabel("-");
        private final JLabel lblAge = new JLabel("-");
        private final JTable tblMy = new JTable();
        private final JButton btnRegister = new JButton("Register a subject");
        private final JButton btnBack = new JButton("Log out");

        StudentPanel() {
            setLayout(new BorderLayout());
            JPanel info = new JPanel(new GridLayout(0,2,8,6));
            info.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
            info.add(new JLabel("Name:")); info.add(lblName);
            info.add(new JLabel("ID:")); info.add(lblId);
            info.add(new JLabel("School:")); info.add(lblSchool);
            info.add(new JLabel("Email:")); info.add(lblEmail);
            info.add(new JLabel("Age:")); info.add(lblAge);
            tblMy.setModel(new DefaultTableModel(new Object[]{"Subject ID","Subject","Grade"},0){ public boolean isCellEditable(int r,int c){ return false; } });
            tblMy.setRowHeight(22);
            JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            south.add(btnRegister);
            south.add(btnBack);
            add(info, BorderLayout.NORTH);
            add(new JScrollPane(tblMy), BorderLayout.CENTER);
            add(south, BorderLayout.SOUTH);
            btnRegister.addActionListener(e -> openRegisterDialog());
            btnBack.addActionListener(e -> cards.show(root, "login"));
        }

        void setStudent(Student s) {
            me = s;
            lblName.setText(s.title + s.fullName());
            lblId.setText(s.id);
            lblSchool.setText(s.school);
            lblEmail.setText(s.email);
            lblAge.setText(String.valueOf(s.age()));
            refreshMyTable();
        }

        private void refreshMyTable() {
            Map<String,Subject> mapSub = db.subjects.stream().collect(Collectors.toMap(x->x.id,x->x));
            List<RegisteredSubject> rs = db.regs.stream().filter(r->r.studentId.equals(me.id)).collect(Collectors.toList());
            DefaultTableModel m = (DefaultTableModel) tblMy.getModel();
            m.setRowCount(0);
            for (RegisteredSubject r: rs){
                Subject sub = mapSub.get(r.subjectId);
                String nm = (sub==null)?r.subjectId:sub.name;
                String g  = (r.grade==null || r.grade.isBlank()) ? "-" : r.grade;
                m.addRow(new Object[]{r.subjectId, nm, g});
            }
        }

        private void openRegisterDialog() {
            Set<String> mySub = db.regs.stream().filter(r->r.studentId.equals(me.id)).map(r->r.subjectId).collect(Collectors.toSet());
            List<SubjectStructure> curList = db.structs.stream().filter(ss->ss.curriculumId.equals(me.curriculumId)).collect(Collectors.toList());
            Set<String> inCurr = curList.stream().map(ss->ss.subjectId).collect(Collectors.toSet());
            List<Subject> available = db.subjects.stream().filter(su -> inCurr.contains(su.id) && !mySub.contains(su.id)).collect(Collectors.toList());
            if (available.isEmpty()){ JOptionPane.showMessageDialog(this, "No available subjects"); return; }
            Map<String,Subject> map = available.stream().collect(Collectors.toMap(s->s.id,s->s));
            String[] choices = available.stream().map(s-> s.id + " - " + s.name + (s.prereq!=null && !s.prereq.isBlank()? " (prereq: "+s.prereq+")": "")).toArray(String[]::new);
            String pick = (String) JOptionPane.showInputDialog(this, "Choose a subject to register:", "Register", JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
            if (pick == null) return;
            String code = pick.split("\\s-\\s")[0].trim();
            Subject chosen = map.get(code);
            if (chosen == null) { JOptionPane.showMessageDialog(this, "Subject not found"); return; }
            if (!prereqPassed(me.id, chosen.prereq)) { JOptionPane.showMessageDialog(this, "Prerequisite not passed yet"); return; }
            RegisteredSubject r = new RegisteredSubject();
            r.studentId = me.id; r.subjectId = chosen.id; r.grade = "";
            db.regs.add(r);
            try { db.saveAll(); } catch (Exception ignored) {}
            JOptionPane.showMessageDialog(this, "Registered");
            refreshMyTable();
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
    }
}
