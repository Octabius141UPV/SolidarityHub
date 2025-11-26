package com.is1102.solidarityhub.layerbackend;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class AsyncConfig {

    @Bean(name="taskExecutorSalsisa")
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);     // Número de hilos mínimos
        executor.setMaxPoolSize(10);     // Máximo de hilos simultáneos
        executor.setQueueCapacity(25);   // Cola de tareas si todos los hilos están ocupados
        executor.setThreadNamePrefix("AsyncExecutor-");
        executor.initialize();
        return executor;
    }
}
