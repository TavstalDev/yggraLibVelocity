package com.github.TavstalDev.yggraLib.bootstrap.services;

import com.github.TavstalDev.yggraLib.api.IYggraPlugin;
import com.github.TavstalDev.yggraLib.api.scheduler.IScheduler;
import com.github.TavstalDev.yggraLib.api.scheduler.ITask;
import com.github.TavstalDev.yggraLib.api.scheduler.YggraTask;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.scheduler.ScheduledTask;

import java.time.Duration;

/**
 * Scheduler service for Velocity.
 * It runs tasks with the Velocity scheduler.
 */
public class SchedulerService implements IScheduler {
    private final IYggraPlugin plugin;
    private final ProxyServer proxy;

    /**
     * Creates a new scheduler service.
     *
     * @param plugin the plugin that owns the tasks
     * @param proxy the Velocity proxy server
     */
    public SchedulerService(IYggraPlugin plugin, ProxyServer proxy) {
        this.plugin = plugin;
        this.proxy = proxy;
    }

    /** {@inheritDoc} */
    @Override
    public ITask runAsync(Runnable runnable) {
        boolean isYggraTask = runnable instanceof YggraTask;
        YggraTask yggraTask = isYggraTask ? (YggraTask)runnable : null;

        var task = proxy.getScheduler().buildTask(plugin, runnable);
        if (isYggraTask) {
            yggraTask.setParentTask(task);
            task.schedule();
            return yggraTask;
        }
        return wrap(task.schedule());
    }
    /** {@inheritDoc} */
    @Override
    public ITask runLaterAsync(Runnable runnable, Duration delay) {
        boolean isYggraTask = runnable instanceof YggraTask;
        YggraTask yggraTask = isYggraTask ? (YggraTask)runnable : null;

        var task = proxy.getScheduler().buildTask(plugin, runnable);
        task.delay(delay);
        if (isYggraTask) {
            yggraTask.setParentTask(task);
            task.schedule();
            return yggraTask;
        }
        return wrap(task.schedule());
    }
    /** {@inheritDoc} */
    @Override
    public ITask runRepeatingAsync(Runnable runnable, Duration delay, Duration period) {
        boolean isYggraTask = runnable instanceof YggraTask;
        YggraTask yggraTask = isYggraTask ? (YggraTask)runnable : null;

        var task = proxy.getScheduler().buildTask(plugin, runnable);
        task.delay(delay);
        task.repeat(period);
        if (isYggraTask) {
            yggraTask.setParentTask(task);
            task.schedule();
            return yggraTask;
        }
        return wrap(task.schedule());
    }

    private ITask wrap(ScheduledTask task) {
        return new ITask() {
            private boolean cancelled = false;

            /** {@inheritDoc} */
            @Override
            public void cancel() {
                cancelled = true;
                task.cancel();
            }
            /** {@inheritDoc} */
            @Override
            public boolean isCancelled() {
                return cancelled;
            }
        };
    }
}