package edu.gcu.cst239.vatala.dominic.lab5.model;

/** Simple person record exchanged over the network as JSON. */
public class Person {
    private int id;
    private String name;
    private int age;

    /** Required by Jackson when reading a Person from JSON. */
    public Person() { }

    /** Constructs a person with an ID, name, and age. */
    public Person(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }

    @Override
    public String toString() {
        return "Person{id=" + id + ", name='" + name + "', age=" + age + "}";
    }
}
