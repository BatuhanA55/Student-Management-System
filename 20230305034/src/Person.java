public abstract class Person { // (1) Inheritance için üst sınıf

    protected int id;
    protected String name;

    public Person(int id, String name) { // Kurucu metot
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // Polymorphism için alt sınıfların kendine göre doldurduğu metod
    public abstract String getPersonType(); // (3) Polymorphism - abstract method

    @Override
    public String toString() {
        return id + " - " + name + " (" + getPersonType() + ")";
    }
}
