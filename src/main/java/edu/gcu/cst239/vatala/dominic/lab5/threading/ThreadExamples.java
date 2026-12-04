package edu.gcu.cst239.vatala.dominic.lab5.threading;

/** Shows both styles of thread creation and the difference between start and run. */
public final class ThreadExamples {
    private ThreadExamples() { }

    private static final class MessageThread extends Thread {
        @Override public void run() { System.out.println("Thread subclass: " + Thread.currentThread().getName()); }
    }
    private static final class MessageTask implements Runnable {
        @Override public void run() { System.out.println("Runnable task: " + Thread.currentThread().getName()); }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread subclass = new MessageThread();
        Thread runnable = new Thread(new MessageTask(), "runnable-worker");
        System.out.println("Main: " + Thread.currentThread().getName());
        subclass.start();
        runnable.start();
        subclass.join();
        runnable.join();
        System.out.println("done (both threads completed)");
    }
}
