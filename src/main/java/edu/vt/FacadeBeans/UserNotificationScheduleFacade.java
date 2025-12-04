/*
 * Created by Mikhail Schneide on 2025.12.1
 * Copyright © 2025 Mikhail Schneide. All rights reserved.
 */
package edu.vt.FacadeBeans;

import edu.vt.EntityBeans.User;
import edu.vt.EntityBeans.UserNotificationSchedule;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@Stateless
public class UserNotificationScheduleFacade extends AbstractFacade<UserNotificationSchedule> {

    @PersistenceContext(unitName = "Meal-Team9PU")
    private EntityManager entityManager;

    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }

    public UserNotificationScheduleFacade() {
        super(UserNotificationSchedule.class);
    }

    /*
     ************************
     *   Instance Methods   *
     ************************
     */

    public List<UserNotificationSchedule> findByUserPrimaryKey(Integer primaryKey) {
        return (List<UserNotificationSchedule>) entityManager.createNamedQuery("UserNotificationSchedule.findByUserPrimaryKey")
                .setParameter("primaryKey", primaryKey)
                .getResultList();
    }

}
