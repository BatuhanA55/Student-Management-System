// Student, Person'dan kalıtım alıyor ve TuitionCalculable interface'ini uyguluyor.
// (1) Inheritance  (2) Interface
public class Student extends Person implements TuitionCalculable {

    private String department;
    private int grade; // Year

    public Student(int id, String name, String department, int grade) { // Kurucu metot
        super(id, name); // (1) Inheritance: Person kurucusunu çağırıyoruz
        this.department = department;
        this.grade = grade;
    }

    public String getDepartment() {
        return department;
    }

    public int getGrade() {
        return grade;
    }

    @Override
    public String getPersonType() { // (3) Polymorphism: Person'daki abstract metodu kendine göre dolduruyor
        return "Regular Student";
    }

    @Override
    public double calculateTuition() { // (2) Interface metodunun normal öğrenci versiyonu
        // 0 burslu (yani normal) bir öğrenci için sabit 500000
        return 500000;
    }
}
