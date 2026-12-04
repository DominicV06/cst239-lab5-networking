package edu.gcu.cst239.vatala.dominic.lab5.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import edu.gcu.cst239.vatala.dominic.lab5.model.Person;

/** Owns person data independently from networking and command parsing. */
public class DataService {
    private final List<Person> people;

    public DataService(List<Person> people) {
        this.people = new ArrayList<>(Objects.requireNonNull(people, "people"));
    }

    public static DataService createWithSampleData() {
        return new DataService(List.of(
                new Person(1, "Alice", 25),
                new Person(2, "Bob", 30),
                new Person(3, "Charlie", 35)));
    }

    public synchronized List<Person> getPeople() { return List.copyOf(people); }

    public synchronized Person getPerson(int id) {
        return people.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }

    public synchronized boolean addPerson(Person person) {
        Objects.requireNonNull(person, "person");
        if (person.getId() <= 0 || person.getAge() < 0 || person.getName() == null || person.getName().isBlank()) {
            throw new IllegalArgumentException("Invalid person values");
        }
        if (getPerson(person.getId()) != null) return false;
        return people.add(person);
    }

    public synchronized Person deletePerson(int id) {
        Person person = getPerson(id);
        if (person != null) people.remove(person);
        return person;
    }

    public synchronized List<Person> findByName(String text) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException("Name is required");
        String search = text.toLowerCase(Locale.ROOT);
        return people.stream()
                .filter(p -> p.getName().toLowerCase(Locale.ROOT).contains(search)).toList();
    }
}
