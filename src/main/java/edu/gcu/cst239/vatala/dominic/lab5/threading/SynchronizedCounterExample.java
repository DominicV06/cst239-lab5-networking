package edu.gcu.cst239.vatala.dominic.lab5.threading;

/** Comparison run that protects every counter access with the same monitor. */
public final class SynchronizedCounterExample {
    private SynchronizedCounterExample() { }
    private static final class Counter {
        private int value;
        synchronized void increment() { value++; }
        synchronized void decrement() { value--; }
        synchronized int getValue() { return value; }
    }
    public static void main(String[] args) throws InterruptedException {
        Counter counter = new Counter();
        Runnable increase = () -> { for (int i = 0; i < 100_000; i++) counter.increment(); };
        Runnable decrease = () -> { for (int i = 0; i < 100_000; i++) counter.decrement(); };
        Thread first = new Thread(increase); Thread second = new Thread(decrease);
        first.start(); second.start(); first.join(); second.join();
        System.out.println("Synchronized final value = " + counter.getValue());
    }
}
