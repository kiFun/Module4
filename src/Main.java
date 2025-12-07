import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Main {
    private static Lock lock1 = new ReentrantLock();
    private static Lock lock2 = new ReentrantLock();

    private static Semaphore semaphore1 = new Semaphore(1);
    private static Semaphore semaphore2 = new Semaphore(0);

    public static void main(String[] args){
        print12();
    }

    private static void deadlock(){
        new Thread(() -> {
            lock1.lock();
            System.out.println("lock1 " + Thread.currentThread().getName());
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            lock2.lock();
            System.out.println("lock2 " + Thread.currentThread().getName());
            lock1.unlock();
            lock2.unlock();
        }, "tread1").start();

        new Thread(() -> {
            lock2.lock();
            System.out.println("lock2 " + Thread.currentThread().getName());
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            lock1.lock();
            System.out.println("lock1 " + Thread.currentThread().getName());
            lock1.unlock();
            lock2.unlock();
        }, "tread2").start();
    }

    private static void lifelock(){
       Runnable runnable = () -> {
           boolean isLocked1 = false, isLocked2 = false;
           try {
                while (!isLocked1 || !isLocked2){
                    isLocked1 = lock1.tryLock(100, TimeUnit.MILLISECONDS);
                    System.out.println("lock1 " + Thread.currentThread().getName());
                    isLocked2 = lock1.tryLock(100, TimeUnit.MILLISECONDS);
                    System.out.println("lock1 " + Thread.currentThread().getName());
                }
           } catch (InterruptedException e) {
               throw new RuntimeException(e);
           }
       };
       new Thread(runnable).start();
       new Thread(runnable).start();
    }

    private static void print12(){

        new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    semaphore1.acquire();
                    System.out.println(1);
                    Thread.sleep(1000);
                    semaphore2.release();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }).start();
        new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    semaphore2.acquire();
                    System.out.println(2);
                    Thread.sleep(1000);
                    semaphore1.release();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }).start();
    }
}