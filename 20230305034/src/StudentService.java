import java.util.*;
import java.util.stream.Collectors;
import java.io.BufferedWriter;
import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.IOException;

// Bu sınıf Business + Data Layer görevini görüyor.
// (Multitier: Entity/Model ayrı, Service burada, UI MainApp'te)
public class StudentService {

    // (5) Generic Collections: Map, Set kullanımı (List de metot içinde)
    // Öğrencileri ID'ye göre saklıyoruz.
    private final Map<Integer, Student> studentsById = new HashMap<>(); // Map<Integer, Student>
    // Benzersiz bölüm isimlerini tutuyoruz.
    private final Set<String> departments = new HashSet<>();            // Set<String>

    // Öğrenci ekleme iş kuralı
    public Result<Student> addStudent(Student student) {
        // ID daha önce kullanılmış mı? İş kuralı burada.
        if (studentsById.containsKey(student.getId())) {
            // (4) Generic class kullanımı: Result<Student>
            return new Result<>(false,
                    "Bu ID zaten kayıtlı: " + student.getId(),
                    null);
        }

        // Map'e ekle
        studentsById.put(student.getId(), student);
        // Bölüm set'ine ekle
        departments.add(student.getDepartment());

        return new Result<>(
                true,
                "Öğrenci başarıyla eklendi: " + student.getName(),
                student
        );
    }

    // Belirli ID'ye göre öğrenci getirme
    public Result<Student> getStudentById(int id) {
        Student s = studentsById.get(id);
        if (s == null) {
            return new Result<>(false,
                    "Bu ID ile öğrenci bulunamadı: " + id,
                    null);
        }
        return new Result<>(true, "Öğrenci bulundu", s);
    }

    // Öğrenci silme
    public Result<Boolean> deleteStudentById(int id) {
        Student removed = studentsById.remove(id);
        if (removed == null) {
            return new Result<>(false,
                    "Bu ID ile öğrenci bulunamadı: " + id,
                    false);
        }

        // Eğer bu bölümde başka öğrenci kalmadıysa departments set'inden çıkar
        String dep = removed.getDepartment();

        // (6) Lambda + Stream kullanımı
        boolean stillExists = studentsById.values()
                .stream()
                .anyMatch(s -> s.getDepartment().equals(dep)); // lambda ifadesi

        if (!stillExists) {
            departments.remove(dep);
        }
        return new Result<>(true, "Öğrenci silindi.", true);
    }

    // Tüm öğrencileri isimlerine göre sıralı döndür
    public Result<List<Student>> getAllStudentsSortedByName() {
        // (5) List kullanımı
        List<Student> list = new ArrayList<>(studentsById.values());

        // (6) Lambda + Comparator + Method Reference
        list.sort(Comparator.comparing(Student::getName));

        return new Result<>(true,
                "Öğrenciler isimlerine göre listelendi.",
                list);
    }

    // Bölüm isimlerini Set olarak döndür
    public Set<String> getDepartments() {
        return Collections.unmodifiableSet(departments);
    }

    // (YENİ) Department Summary: bölüm -> öğrenci sayısı
    // (5) Map + (6) groupingBy + Lambda
    public Map<String, Long> getDepartmentSummary() {
        return studentsById.values()
                .stream()
                .collect(Collectors.groupingBy(
                        Student::getDepartment,  // gruplama anahtarı
                        Collectors.counting()    // her bölümde kaç öğrenci var?
                ));
    }

    // --------------------------------------------------------------------
    // PERSISTENCE – Öğrencileri dosyaya kaydetme
    // --------------------------------------------------------------------
    public void saveToFile(String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {

            for (Student s : studentsById.values()) {
                String type;
                double scholarshipRate = 0.0;

                // Burslu mu?
                if (s instanceof ScholarshipStudent) {
                    type = "SCHOLAR";
                    scholarshipRate = ((ScholarshipStudent) s).getScholarshipRatePercent();
                } else {
                    type = "STUDENT";
                }

                // Format: TYPE;id;name;department;grade;scholarshipRate
                String line = String.join(";",
                        type,
                        String.valueOf(s.getId()),
                        s.getName(),
                        s.getDepartment(),
                        String.valueOf(s.getGrade()),
                        String.valueOf(scholarshipRate)
                );

                writer.write(line);
                writer.newLine();
            }

        } catch (IOException e) {
            System.err.println("Error while saving students: " + e.getMessage());
        }
    }

    // --------------------------------------------------------------------
    // PERSISTENCE – Öğrencileri dosyadan yükleme
    // --------------------------------------------------------------------
    public void loadFromFile(String fileName) {
        // Eski veriyi temizle
        studentsById.clear();
        departments.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(";");
                if (parts.length < 6) continue; // bozuk satır varsa atla

                String type = parts[0];
                int id = Integer.parseInt(parts[1]);
                String name = parts[2];
                String department = parts[3];
                int grade = Integer.parseInt(parts[4]);
                double scholarshipRate = Double.parseDouble(parts[5]);

                Student student;
                if ("SCHOLAR".equalsIgnoreCase(type)) {
                    student = new ScholarshipStudent(id, name, department, grade, scholarshipRate);
                } else {
                    student = new Student(id, name, department, grade);
                }

                studentsById.put(id, student);
                departments.add(department);
            }

        } catch (IOException e) {
            // İlk çalıştırmada dosya yoksa bu normal
            System.err.println("No existing student file found or error reading file: " + e.getMessage());
        }
    }

}
