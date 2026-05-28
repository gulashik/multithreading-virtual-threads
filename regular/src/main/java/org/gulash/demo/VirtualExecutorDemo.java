package org.gulash.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/**
 * <h3>Использование ExecutorService с Виртуальными Потоками</h3>
 *
 * <p>С приходом виртуальных потоков паттерн использования пулов потоков меняется.
 * Раньше мы создавали ограниченные пулы (FixedThreadPool), чтобы не перегружать ОС.
 * Теперь мы можем создавать новый виртуальный поток для каждой задачи.</p>
 *
 * <p><b>Почему так лучше:</b></p>
 * <ul>
 *   <li>Устраняется конкуренция за ресурсы пула.</li>
 *   <li>Код становится проще: "одна задача — один поток".</li>
 *   <li>Автоматическое масштабирование под нагрузку.</li>
 * </ul>
 *
 * <p><b>Best Practice:</b></p>
 * <p>Используйте try-with-resources для ExecutorService. В Java 19+ ExecutorService
 * реализует AutoCloseable, и метод {@code close()} ожидает завершения всех задач.</p>
 */
public class VirtualExecutorDemo {
    private static final Logger log = LoggerFactory.getLogger(VirtualExecutorDemo.class);

    public static void main(String[] args) {
        runTasks();
    }

    /**
     * Запуск 10,000 задач через виртуальные потоки.
     * Традиционный ExecutorService с обычными потоками на таком количестве мог бы вызвать OutOfMemoryError
     * или сильные задержки.
     *
     */
    public static void runTasks() {
        log.info("Starting heavy task load with Virtual Threads...");

        // Создаем исполнителя, который создает новый виртуальный поток для каждой задачи
        try (
            var executor =
                // Thread.ofVirtual().factory() - создание виртуального потока
                // Thread.ofPlatform().factory() - создание обычного(платформенного) потока
                Executors.newThreadPerTaskExecutor(Thread.ofVirtual().factory())
               /* или Executors.newVirtualThreadPerTaskExecutor()*/
        ) {
            IntStream.range(0, 10_000).forEach(i -> {
                executor.submit(() -> {
                    // Имитация блокирующей операции (например, запрос к БД)
                    try {
                        Thread.sleep(100); // Это НЕ блокирует поток ОС!
                        if (i % 1000 == 0) {
                            log.info("Task {} finished by {}", i, Thread.currentThread());
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            });
        } // Здесь executor.close() вызовется автоматически и дождется завершения всех 10,000 задач

        log.info("All tasks completed.");
    }
}
