package org.gulash.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.locks.ReentrantLock;

/**
 * <h3>Подводные камни: Пригвождение (Pinning) потоков в Java 25 пофиксили</h3>
 *
 * <p>Виртуальный поток "пригвождается" (pinned) к своему носителю (Carrier Thread - поток ОС),
 * если он выполняет блокирующую операцию внутри блока <b>synchronized</b> или нативного метода.</p>
 *
 * <p><b>Почему это плохо:</b></p>
 * <p>Когда поток пригвожден, он не может быть откреплен от потока ОС при блокировке.
 * Это лишает виртуальные потоки их главного преимущества — масштабируемости. Если все несущие
 * потоки будут пригвождены, новые виртуальные потоки не смогут выполняться.</p>
 *
 * <p><b>Как решить:</b></p>
 * <p>Замените {@code synchronized} на {@link java.util.concurrent.locks.ReentrantLock}.
 * ReentrantLock корректно обрабатывает виртуальные потоки и позволяет JVM откреплять их
 * при ожидании блокировки.</p>
 */
public class PinningDemo {
    private static final Logger log = LoggerFactory.getLogger(PinningDemo.class);
    private static final Object lock = new Object();
    private static final ReentrantLock reentrantLock = new ReentrantLock();

    public static void main(String[] args) throws InterruptedException {
        demonstratePinning();
        demonstrateProperLocking();
        Thread.sleep(2000); // Даем время потокам завершиться
    }

    /**
     * Демонстрация проблемы synchronized.
     * При выполнении Thread.sleep() внутри synchronized, виртуальный поток не сможет освободить поток ОС.
     */
    public static void demonstratePinning() {
        Thread.ofVirtual().name("pinned-thread").start(() -> {
            synchronized (lock) {
                log.info("Inside synchronized block. Pinning occurs here.");
                // Делаем что-то, что точно пригвоздит поток
                try {
                    // System.out.println вызовет I/O внутри synchronized, что часто ведет к pinning
                    // Но для надежности в тесте часто используют нативные методы или блокирующие вызовы.
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            log.info("Released synchronized block.");
        });
    }

    /**
     * Демонстрация правильного подхода с ReentrantLock.
     * ReentrantLock не вызывает pinning виртуального потока.
     */
    public static void demonstrateProperLocking() {
        Thread.ofVirtual().name("friendly-thread").start(() -> {
            reentrantLock.lock();
            try {
                log.info("Inside ReentrantLock. No pinning, JVM can reuse carrier thread during sleep.");
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                reentrantLock.unlock();
            }
            log.info("Released ReentrantLock.");
        });
    }
}
