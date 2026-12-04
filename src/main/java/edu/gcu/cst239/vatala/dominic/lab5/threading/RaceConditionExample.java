package edu.gcu.cst239.vatala.dominic.lab5.threading;

/** Deliberately unsafe increments/decrements; repeat runs to observe lost updates. */
public final class RaceConditionExample {
    private RaceConditionExample() { }
    private static final class Counter { int value; }
    public static void main(String[] args) throws InterruptedException {
        Counter counter = new Counter();
        Runnable increase = () -> { for (int i = 0; i < 100_000; i++) counter.value++; };
        Runnable decrease = () -> { for (int i = 0; i < 100_000; i++) counter.value--; };
        Thread first = new Thread(increase, "increase");
        Thread second = new Thread(decrease, "decrease");
        first.start(); second.start(); first.join(); second.join();
        System.out.println("Race condition final value = " + counter.value + " (expected 0)");
    }
}
