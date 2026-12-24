package com.github.TavstalDev.yggraLib.api.scheduler;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * Provides methods to run tasks asynchronously.
 */
public interface IScheduler {

    /**
     * Runs a task asynchronously.
     *
     * @param runnable the task to run
     * @return the created task
     */
    ITask runAsync(Runnable runnable);

    /**
     * Runs a task asynchronously after a delay.
     *
     * @param runnable the task to run
     * @param delay    the delay before execution
     * @return the created task
     */
    ITask runLaterAsync(Runnable runnable, Duration delay);

    /**
     * Runs a task asynchronously on a repeating schedule.
     *
     * @param runnable the task to run
     * @param delay    the delay before the first run
     * @param period   the time between runs
     * @return the created task
     */
    ITask runRepeatingAsync(Runnable runnable, Duration delay, Duration period);
}