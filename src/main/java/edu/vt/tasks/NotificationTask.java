/*
 * Created by Mikhail Schneide on 2025.12.8
 * Copyright © 2025 Mikhail Schneide. All rights reserved.
 */

package edu.vt.tasks;

import edu.vt.EntityBeans.Meal;
import edu.vt.EntityBeans.User;
import edu.vt.FacadeBeans.MealFacade;
import edu.vt.services.EmailService;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Dependent
public class NotificationTask implements Runnable {
    private static final String bodyTemplate = "<h1>%s</h1><hr/><h2>Area</h2><p>%s</p><hr/><h2>Category</h2><p>%s</p><hr/><img src=\"%s\" alt=\"Picture of meal.\"/><hr/><h2>Ingredients</h2><p>%s</p><hr/><h2>Instructions</h2><p>%s</p>%s";

    private Integer userId;
    private Integer scheduleId;

    // Inject the persistence context, which will be managed by the container
    @PersistenceContext(unitName = "Meal-Team9PU")
    private EntityManager em;

    @EJB
    MealFacade mealFacade;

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

            Meal meal = mealFacade.getRandomByUser(user.getId());

            if (meal == null) {
                meal = mealFacade.getRandomPublic();
            }

            if (meal == null) {
                System.out.println("No data for reminder for user " + userId + "... Skipping reminder... ");
                return;
            }

            String[] ingredients = meal.getIngredients().split(", ");
            String[] measures = meal.getMeasures().split(", ");
            
            String videoLink = "";
            
            if (meal.getVideoUrl() != null) {
                videoLink = "<hr/><h2><a href=\"" + meal.getVideoUrl() + "\">YouTube Tutorial: " + meal.getVideoUrl() + "</a></h2>";
            }

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < ingredients.length && i < measures.length; i++) {
                sb.append(ingredients[i]);
                sb.append(" (");
                sb.append(measures[i]);
                sb.append("), ");
            }
            sb.delete(sb.length() - 2, sb.length());

            String mealIngredientsAndMeasures = sb.toString();

            // Send email
            String userEmail = user.getEmail();
            String finalBody = String.format(bodyTemplate, meal.getName(), meal.getArea(), meal.getCategory(), meal.getImageUrl(), mealIngredientsAndMeasures, meal.getInstructions(), videoLink);
            emailService.sendEmail(userEmail, "Your CloudMeal Pick!", finalBody);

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