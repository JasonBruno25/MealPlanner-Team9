/*
 * Created by Mikhail Schneide on 2025.12.8
 * Copyright © 2025 Mikhail Schneide. All rights reserved.
 */

package edu.vt.services;

import edu.vt.EntityBeans.UserNotificationSchedule;
import edu.vt.FacadeBeans.UserNotificationScheduleFacade;
import edu.vt.tasks.NotificationTask;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import jakarta.ejb.EJB;
import jakarta.enterprise.concurrent.ContextService;
import jakarta.enterprise.concurrent.CronTrigger;
import jakarta.enterprise.concurrent.ManagedScheduledExecutorService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@ApplicationScoped
public class NotificationSchedulerService {

    @Resource
    private ManagedScheduledExecutorService scheduler;

    // Resource for managing execution context
    @Resource
    private ContextService contextService;

    // Use CDI Instance to get a managed instance of the Dependent task
    @Inject
    private Instance<NotificationTask> taskInstance;

    @EJB
    UserNotificationScheduleFacade userNotificationScheduleFacade;

    // Cache to hold active tasks so we can cancel them later if the user deletes the row
    private final Map<Integer, ScheduledFuture<?>> activeTasks = new ConcurrentHashMap<>();

    /**
     * After application startup, load all schedules from the database
     */
    @PostConstruct
    public void init() {
        List<UserNotificationSchedule> schedules = userNotificationScheduleFacade.findAll();

        for (UserNotificationSchedule schedule : schedules) {
            scheduleTask(schedule);
        }
    }

    /**
     * Schedule a notification task to run
     * @param schedule notification schedule information
     */
    public void scheduleTask(UserNotificationSchedule schedule) {
        // Cancel task if it exists
        cancelTask(schedule.getId());

        // Get user's timezone
        String userTimezone = schedule.getUserId().getTimezone();

        // Set default in case user has no timezone set since the database entry could be null
        if (userTimezone == null) {
            userTimezone = "America/New_York";
        }

        ZoneId zone = ZoneId.of(userTimezone);

        // Create trigger that the concurrency system will execute using
        CronTrigger trigger = new CronTrigger(zone)
                .hours(schedule.getHour())
                .daysOfWeek(schedule.getDay())
                .minutes(schedule.getMinute());

        NotificationTask task = taskInstance.get();

        // Configure the task with runtime data
        task.configure(schedule.getUserId().getId(), schedule.getId());

        // Create the task and submit to scheduler
        Runnable contextualTask = contextService.contextualRunnable(task);
        ScheduledFuture<?> future = scheduler.schedule(contextualTask, trigger);

        // Keep track of task so we can cancel it later
        activeTasks.put(schedule.getId(), future);

        System.out.println("Scheduled notification for User " + schedule.getUserId() + " at " + schedule.getHour() + ":" + schedule.getMinute() + " on " + schedule.getDay() + " in timezone " + userTimezone);
    }

    /**
     * Cancel a task
     * @param scheduleId task id to cancel
     */
    public void cancelTask(Integer scheduleId) {
        ScheduledFuture<?> future = activeTasks.remove(scheduleId);
        if (future != null) {
            // True => Kill task if running rather than let it finish
            future.cancel(true);
            System.out.println("Future " + scheduleId + " canceled");
        }
    }

    /**
     * Updates the tasks for a user with their new timezone
     * @param userId user id
     */
    public void updateTimezone(Integer userId) {
        List<UserNotificationSchedule> schedules = userNotificationScheduleFacade.findByUserPrimaryKey(userId);

        for (UserNotificationSchedule schedule : schedules) {
            this.scheduleTask(schedule);
        }
    }

    /**
     * Cancels all tasks before shutting down server
     */
    @PreDestroy
    public void cleanup() {
        activeTasks.values().forEach(f -> f.cancel(true));
    }
}