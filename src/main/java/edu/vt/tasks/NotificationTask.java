/*
 * Created by Mikhail Schneide on 2025.12.8
 * Copyright © 2025 Mikhail Schneide. All rights reserved.
 */

package edu.vt.tasks;

import edu.vt.EntityBeans.User;
import edu.vt.services.EmailService;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Dependent
public class NotificationTask implements Runnable {
    private Integer userId;
    private Integer scheduleId;

    // Inject the persistence context, which will be managed by the container
    @PersistenceContext(unitName = "Meal-Team9PU")
    private EntityManager em;

    @Inject
    private EmailService emailService;

    public void configure(Integer userId, Integer scheduleId) {
        this.userId = userId;
        this.scheduleId = scheduleId;
    }

    @Override
    @Transactional
    public void run() {
        try {
            User user = em.find(User.class, userId);

            if (user == null) {
                System.err.println("User not found for ID: " + userId);
                return;
            }

            // Send email
            String userEmail = user.getEmail();
            String finalBody = "ajhjldfhgjhdfhguu aaaahuuuugugu";
            emailService.sendEmail(userEmail, "Your CloudMeal Reminder!", finalBody);


            System.out.println("Reminder sent for user " + userId + " at email " + userEmail);
        } catch (Exception e) {
            System.err.println("Error running scheduled task for User ID " + userId);
        }
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(Integer scheduleId) {
        this.scheduleId = scheduleId;
    }
}