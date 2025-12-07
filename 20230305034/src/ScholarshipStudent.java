// ScholarshipStudent, Student'tan miras alan alt sınıf.
// (1) Inheritance
public class ScholarshipStudent extends Student {

    // Scholarship rate yüzde olarak tutuluyor (0 - 100)
    private double scholarshipRatePercent;

    public ScholarshipStudent(int id, String name, String department, int grade, double scholarshipRatePercent) {
        super(id, name, department, grade); // (1) Inheritance: Student kurucusunu çağırıyor
        this.scholarshipRatePercent = scholarshipRatePercent;
    }

    public double getScholarshipRatePercent() {
        return scholarshipRatePercent;
    }

    @Override
    public String getPersonType() { // (3) Polymorphism: farklı "tip" bilgisi
        return "Scholarship Student";
    }

    @Override
    public double calculateTuition() { // (3) Polymorphism: aynı metot ismi, farklı davranış
        double base = 500000; // normal ücret
        // Yüzdeyi 0–1 aralığına çevirip indirim uyguluyoruz
        return base * (1.0 - scholarshipRatePercent / 100.0);
    }
}
