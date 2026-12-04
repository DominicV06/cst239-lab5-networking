package edu.gcu.cst239.vatala.dominic.lab5.service;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.Test;
import edu.gcu.cst239.vatala.dominic.lab5.model.Person;

/** Checks collection safety when two client workers use the same data service. */
class DataServiceThreadSafetyTest {
    @Test
    void twoConcurrentAddsPreserveAllUniquePeople() throws InterruptedException {
        DataService service = new DataService(List.of());
        CountDownLatch begin = new CountDownLatch(1);
        Runnable first = () -> addRange(service, begin, 1, 100);
        Runnable second = () -> addRange(service, begin, 101, 200);
        Thread one = new Thread(first); Thread two = new Thread(second);
        one.start(); two.start(); begin.countDown(); one.join(); two.join();
        assertEquals(200, service.getPeople().size());
        for (int id = 1; id <= 200; id++) assertNotNull(service.getPerson(id));
    }

    @Test
    void twoConcurrentAttemptsAtSameIdAddOnlyOne() throws InterruptedException {
        DataService service = new DataService(List.of());
        CountDownLatch begin = new CountDownLatch(1);
        Thread one = new Thread(() -> addOne(service, begin));
        Thread two = new Thread(() -> addOne(service, begin));
        one.start(); two.start(); begin.countDown(); one.join(); two.join();
        assertEquals(1, service.getPeople().size());
    }

    @Test
    void returnedListCannotMutateSharedCollection() {
        DataService service = DataService.createWithSampleData();
        List<Person> copy = service.getPeople();
        assertThrows(UnsupportedOperationException.class, () -> copy.clear());
        assertEquals(3, service.getPeople().size());
    }

    private static void addOne(DataService service, CountDownLatch begin) {
        await(begin);
        service.addPerson(new Person(500, "Pat", 30));
    }
    private static void addRange(DataService service, CountDownLatch begin, int from, int to) {
        await(begin);
        for (int id = from; id <= to; id++) service.addPerson(new Person(id, "Person" + id, 20));
    }
    private static void await(CountDownLatch latch) {
        try { latch.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
