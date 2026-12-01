package edu.gcu.cst239.vatala.dominic.lab5.service;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import edu.gcu.cst239.vatala.dominic.lab5.model.Person;

class DataServiceTest {
    @Test void constructorCopiesList() {
        java.util.ArrayList<Person> supplied = new java.util.ArrayList<>();
        supplied.add(new Person(1, "Alice", 25));
        DataService data = new DataService(supplied);
        supplied.clear();
        assertEquals(1, data.getPeople().size());
    }
    @Test void getPeopleCannotBeModified() {
        DataService data = DataService.createWithSampleData();
        assertThrows(UnsupportedOperationException.class, () -> data.getPeople().clear());
    }
    @Test void findIsCaseInsensitivePartialMatch() {
        DataService data = DataService.createWithSampleData();
        assertEquals("Alice", data.findByName("LIC").get(0).getName());
    }
    @Test void duplicateIdsDoNotModifyCollection() {
        DataService data = DataService.createWithSampleData();
        assertFalse(data.addPerson(new Person(1, "Other", 22)));
        assertEquals(3, data.getPeople().size());
    }
}
