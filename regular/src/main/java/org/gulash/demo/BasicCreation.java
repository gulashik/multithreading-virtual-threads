package org.gulash.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executors;

/**
 * <h3>Базовые примеры создания и запуска Виртуальных Потоков (Virtual Threads)</h3>
 *
 * <p>Виртуальные потоки — это легковесные потоки, которые значительно снижают затраты
 * на создание и переключение контекста по сравнению с традиционными потоками ОС (Platform Threads).</p>
 *
 * <p><b>Основные особенности:</b></p>
 * <ul>
 *   <li>Управляются JVM, а не операционной системой.</li>
 *   <li>Занимают очень мало памяти (килобайты вместо мегабайт).</li>
 *   <li>Позволяют создавать миллионы потоков без исчерпания ресурсов ОС.</li>
 *   <li>Идеальны для задач с блокирующим I/O.</li>
 * </ul>
 *
 * <p><b>Подводные камни:</b></p>
 * <ul>
 *   <li>Не подходят для CPU-bound задач (тяжелые вычисления), так как они всё равно используют ForkJoinPool под капотом.</li>
 *   <li>ThreadLocal может стать проблемой, если создавать миллионы потоков с тяжелыми данными в них.</li>
 * </ul>
 */
public class BasicCreation {
    private static final Logger log = LoggerFactory.getLogger(BasicCreation.class);

    /**
     * Демонстрация различных способов создания виртуальных потоков.
     *
     */
    public static void runExamples() throws InterruptedException {
        // Способ 1: Использование Thread.ofVirtual()
        // Это "строитель" (Builder), который позволяет настроить поток перед запуском.
        Thread vThread1 = Thread.ofVirtual()
                .name("my-virtual-thread-1")
                .unstarted(() -> {
                    log.info("Hello from: {}", Thread.currentThread());
                });
        vThread1.start();
        vThread1.join();

        // Способ 2: Мгновенный запуск через startVirtualThread
        // Удобно для быстрых задач, где не нужна настройка имени или других параметров.
        Thread vThread2 = Thread.startVirtualThread(() -> {
            log.info("Started instantly: {}", Thread.currentThread());
        });
        vThread2.join();

        // Способ 3: Использование фабрики (ThreadFactory)
        // Полезно при интеграции с библиотеками, которые принимают фабрику для создания потоков.
        var factory = Thread.ofVirtual().name("factory-thread-", 0).factory();
        Thread vThread3 = factory.newThread(() -> {
            log.info("Created by factory: {}", Thread.currentThread());
        });
        vThread3.start();
        vThread3.join();

        // Способ 4: Использование ExecutorService (newVirtualThreadPerTaskExecutor)
        // Рекомендуемый способ для управления задачами. Создает новый виртуальный поток для каждой задачи.
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> {
                log.info("Submitted task to executor: {}", Thread.currentThread());
            });
        } // Здесь executor.close() вызовется автоматически и дождется завершения всех задач
    }

    public static void main(String[] args) throws InterruptedException {
        runExamples();
    }
}
