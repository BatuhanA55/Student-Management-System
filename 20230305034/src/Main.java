import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// (UI Layer) - Swing arayüzünü temsil eden sınıf
public class Main extends JFrame {

    // Business/Data layer'a erişim buradan yapılıyor.
    // (Multitier: UI -> Service -> Model)
    private final StudentService studentService = new StudentService();

    private JTextField txtName;
    private JTextField txtDepartment;
    private JTextField txtYear;
    private JTextField txtId;
    private JCheckBox chkScholarship;
    private JTextField txtScholarshipRate;
    private DefaultListModel<String> listModel;

    public Main() {
        super("Student Registration System - 20230305034");
        initComponents();

        // Program açılırken daha önce kaydedilmiş verileri yükle
        studentService.loadFromFile("students.txt");
        // Listeyi ekranda göster
        loadStudentsToList();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 450);
        setLocationRelativeTo(null);

        // Pencere kapanırken öğrencileri dosyaya kaydet
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                studentService.saveToFile("students.txt");
            }
        });

        // Çizdiğin tasarıma göre üst form alanları
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 5, 5));

        txtName = new JTextField();
        txtDepartment = new JTextField();
        txtYear = new JTextField();
        txtId = new JTextField();
        chkScholarship = new JCheckBox("Scholarship Student?");
        txtScholarshipRate = new JTextField(""); // yüzde (%)

        inputPanel.add(new JLabel("Name Surname:"));
        inputPanel.add(txtName);

        inputPanel.add(new JLabel("Department:"));
        inputPanel.add(txtDepartment);

        inputPanel.add(new JLabel("Year / Grade:"));
        inputPanel.add(txtYear);

        inputPanel.add(new JLabel("ID (6 digits):"));
        inputPanel.add(txtId);

        inputPanel.add(new JLabel("Scholarship Student?"));
        inputPanel.add(chkScholarship);

        inputPanel.add(new JLabel("Scholarship Rate (0 - 100%):"));
        inputPanel.add(txtScholarshipRate);

        // Butonlar
        JButton btnAdd = new JButton("Add Student");
        JButton btnDelete = new JButton("Delete By ID");
        JButton btnSummary = new JButton("Department Summary");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSummary);

        // Liste
        listModel = new DefaultListModel<>();
        JList<String> studentList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(studentList);

        // (6) Lambda functions: action listener'lar
        btnAdd.addActionListener(e -> onAddStudent());
        btnDelete.addActionListener(e -> onDeleteStudent());
        btnSummary.addActionListener(e -> onShowDepartmentSummary());

        // Layout
        setLayout(new BorderLayout());
        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);
    }

    // Öğrenci ekleme butonunun çalıştığı yer
    private void onAddStudent() {
        try {
            String name = txtName.getText().trim();
            String department = txtDepartment.getText().trim();
            String idText = txtId.getText().trim();
            String yearText = txtYear.getText().trim();
            String scholarshipText = txtScholarshipRate.getText().trim();

            if (idText.length() != 6) {
                JOptionPane.showMessageDialog(this,
                        "ID 6 haneli olmalıdır.");
                return;
            }

            int id = Integer.parseInt(idText);
            int year = Integer.parseInt(yearText);

            if (name.isEmpty() || department.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Name ve Department boş bırakılamaz.");
                return;
            }

            Student student;

            if (chkScholarship.isSelected()) {
                double ratePercent = Double.parseDouble(scholarshipText);
                if (ratePercent < 0 || ratePercent > 100) {
                    JOptionPane.showMessageDialog(this,
                            "Scholarship Rate 0 ile 100 arasında olmalıdır.");
                    return;
                }
                student = new ScholarshipStudent(id, name, department, year, ratePercent);
            } else {
                student = new Student(id, name, department, year);
            }

            Result<Student> result = studentService.addStudent(student);
            JOptionPane.showMessageDialog(this, result.getMessage());

            if (result.isSuccess()) {
                loadStudentsToList(); // her eklemede liste otomatik güncelleniyor
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lütfen Year ve ID için geçerli sayılar, Scholarship için de geçerli bir yüzde girin.");
        }
    }

    private void onDeleteStudent() {
        String input = JOptionPane.showInputDialog(this, "Silinecek öğrenci ID'sini girin (6 haneli):");
        if (input == null) return;

        input = input.trim();

        if (input.length() != 6) {
            JOptionPane.showMessageDialog(this,
                    "ID 6 haneli olmalıdır.");
            return;
        }

        try {
            int id = Integer.parseInt(input);
            Result<Boolean> result = studentService.deleteStudentById(id);
            JOptionPane.showMessageDialog(this, result.getMessage());
            if (result.isSuccess()) {
                loadStudentsToList();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lütfen geçerli bir sayı girin.");
        }
    }

    // Bölüm özetini gösteren dialog
    private void onShowDepartmentSummary() {
        Map<String, Long> summary = studentService.getDepartmentSummary();

        if (summary.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Henüz kayıtlı öğrenci yok.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Department Summary:\n\n");
        summary.forEach((dept, count) ->
                sb.append(dept).append(" : ").append(count).append(" student(s)\n")
        );

        JOptionPane.showMessageDialog(this,
                sb.toString(),
                "Department Summary",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Listeyi Result<List<Student>> ile dolduruyoruz.
    private void loadStudentsToList() {
        listModel.clear();
        Result<List<Student>> result = studentService.getAllStudentsSortedByName();
        if (result.isSuccess()) {
            for (Student s : result.getData()) {
                // Polymorphism: calculateTuition() tipi Student olsa da
                // Student / ScholarshipStudent'e göre farklı hesaplanıyor.
                String line = s.toString() + " | Tuition: " + s.calculateTuition();
                listModel.addElement(line);
            }
        }
    }

    public static void main(String[] args) {
        // (6) Lambda function: Swing arayüzünü başlatma
        SwingUtilities.invokeLater(() -> {
            Main frame = new Main();
            frame.setVisible(true);
        });
    }
}
