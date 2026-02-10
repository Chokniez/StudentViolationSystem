import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.ArrayList;


public class StudentViolationSystem extends JFrame {

    private final Map<String, StudentRecord> studentMap = new LinkedHashMap<>();
    private static final int DISCIPLINE_LIMIT = 3;

    private JTextField tfStudentNo;
    private JTextField tfStudentName;
    private JTextField tfProgram;
    private JTextField tfSection;
    private JComboBox<String> cbViolation;
    private JTextArea taRecords;

    private JButton btnAdd;
    private JButton btnClear;

    public StudentViolationSystem() {
        super("Student Violation System");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        add(buildInputPanel(), BorderLayout.NORTH);
        add(buildRecordsPanel(), BorderLayout.CENTER);

        setVisible(true);
    }

    // panel
    private JPanel buildInputPanel() {

        JPanel panel = new JPanel(new GridLayout(2, 7, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Add Violation"));

        tfStudentNo = new JTextField();
        tfStudentName = new JTextField();
        tfProgram = new JTextField();
        tfSection = new JTextField();

        cbViolation = new JComboBox<>(new String[]{
                "No ID",
                "Improper Uniform",
                "Misconduct",
                "Possession of Prohibited Items",
                "Unauthorized Accessories"
        });

        cbViolation.setPrototypeDisplayValue("Possession of Prohibited Items");

        btnAdd = new JButton("Add");
        btnClear = new JButton("Clear");

        panel.add(new JLabel("Student No"));
        panel.add(new JLabel("Name"));
        panel.add(new JLabel("Program"));
        panel.add(new JLabel("Section"));
        panel.add(new JLabel("Violation"));
        panel.add(new JLabel(""));
        panel.add(new JLabel(""));

        panel.add(tfStudentNo);
        panel.add(tfStudentName);
        panel.add(tfProgram);
        panel.add(tfSection);
        panel.add(cbViolation);
        panel.add(btnAdd);
        panel.add(btnClear);

        btnAdd.addActionListener(e -> addViolation());
        btnClear.addActionListener(e -> clearAll());

        return panel;
    }

    private JPanel buildRecordsPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Violation Records"));

        taRecords = new JTextArea();
        taRecords.setEditable(false);
        taRecords.setFont(new Font("Monospaced", Font.PLAIN, 12));

        updateDisplay();

        panel.add(new JScrollPane(taRecords));
        return panel;
    }

    // core logic
    private void addViolation() {

        String no = tfStudentNo.getText().trim();
        String name = tfStudentName.getText().trim();
        String program = tfProgram.getText().trim();
        String section = tfSection.getText().trim();
        String violation = (String) cbViolation.getSelectedItem();

        if (no.isEmpty() || name.isEmpty() || program.isEmpty() || section.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please complete all fields.",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        StudentRecord record = studentMap.get(no);

        if (record == null) {
            record = new StudentRecord(no, name, program, section);
            studentMap.put(no, record);
        }

        record.addViolation(violation, LocalDate.now());
        updateDisplay();

        tfStudentNo.setText("");
        tfStudentName.setText("");
        tfProgram.setText("");
        tfSection.setText("");
    }

    private void updateDisplay() {

        taRecords.setText(
                "STUDENT NO  | NAME              | PROGRAM   | SEC   | COUNT | VIOLATION                     | DATE        | STATUS\n" +
                "--------------------------------------------------------------------------------------------------------------\n"
        );

        //  alphbatical name sorting
        List<StudentRecord> sorted = new ArrayList<>(studentMap.values());
        sorted.sort(Comparator.comparing(r -> r.name.toLowerCase()));

        for (StudentRecord r : sorted) {
            taRecords.append(r.formatAll());
        }
    }

    private void clearAll() {

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to clear ALL records?",
                "Confirm Clear",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            studentMap.clear();
            updateDisplay();
        }
    }

    // Inner class

    private static class Violation {
        String type;
        LocalDate date;

        Violation(String type, LocalDate date) {
            this.type = type;
            this.date = date;
        }
    }

    private static class StudentRecord {

        String no, name, program, section;
        List<Violation> violations = new ArrayList<>();

        StudentRecord(String no, String name, String program, String section) {
            this.no = no;
            this.name = name;
            this.program = program;
            this.section = section;
        }

        void addViolation(String violation, LocalDate date) {
            violations.add(new Violation(violation, date));
        }

        String formatAll() {

            StringBuilder sb = new StringBuilder();

            int runningCount = 1;

            for (Violation v : violations) {

                String status = (runningCount >= DISCIPLINE_LIMIT)
                        ? "Disciplinary"
                        : "Warning";

                sb.append(String.format(
                        "%-12s | %-18s | %-8s | %-5s | %-5d | %-30s | %-12s | %-12s\n",
                        no, name, program, section,
                        runningCount++,
                        v.type, v.date, status
                ));
            }

            return sb.toString();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentViolationSystem::new);
    }
}
