/*
 * Created by Mikhail Schneide on 2025.12.4
 * Copyright © 2025 Mikhail Schneide. All rights reserved.
 */

package edu.vt.controllers;

import edu.vt.EntityBeans.User;
import edu.vt.EntityBeans.UserNotificationSchedule;
import edu.vt.FacadeBeans.UserFacade;
import edu.vt.FacadeBeans.UserNotificationScheduleFacade;
import edu.vt.controllers.util.JsfUtil;
import edu.vt.controllers.util.JsfUtil.PersistAction;
import edu.vt.globals.Constants;

import java.io.Serializable;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;


import edu.vt.services.NotificationSchedulerService;
import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;

import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;


@Named("notificationController")
@SessionScoped
public class NotificationController implements Serializable {
    private List<UserNotificationSchedule> scheduleList;
    private UserNotificationSchedule selected;

    private String timezone;

    private static final String[] dayNames = Constants.SHORT_DAY_NAMES;
    private static final List<String> timezones = ZoneId.getAvailableZoneIds().stream().sorted().toList();

    @EJB
    private UserNotificationScheduleFacade userNotificationScheduleFacade;

    @EJB
    private UserFacade userFacade;

    @Inject
    NotificationSchedulerService notificationSchedulerService;

    @Inject
    UserController userController;

    public void unselect() {
        this.selected = null;
    }

    public List<UserNotificationSchedule> getScheduleList() {
        if (scheduleList == null) {
            Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
            User signedInUser = (User) sessionMap.get("user");

            scheduleList = userNotificationScheduleFacade.findByUserPrimaryKey(signedInUser.getId());
        }

        return scheduleList;
    }

    public void setScheduleList(List<UserNotificationSchedule> scheduleList) {
        this.scheduleList = scheduleList;
    }

    public UserNotificationSchedule getSelected() {
        return selected;
    }

    public void setSelected(UserNotificationSchedule selected) {
        this.selected = selected;
    }

    public String[] getDayNames() {
        return dayNames;
    }

    public List<String> getTimezones() {
        return timezones;
    }

    public String getTimezone() {
        if (timezone == null) {
            timezone = userController.getSignedInUser().getTimezone();
        }

        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;

        // Update the timezone for the user
        userController.getSignedInUser().setTimezone(timezone);
        userFacade.edit(userController.getSignedInUser());

        // Update all the user's requests to their new timezone
        notificationSchedulerService.updateTimezone(userController.getSignedInUser().getId());
    }

    public void prepareCreate() {
        selected = new UserNotificationSchedule();

        Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
        User signedInUser = (User) sessionMap.get("user");

        selected.setUserId(signedInUser);
    }

    public String cancel() {
        this.selected = null;
        return "/userNotifications/List?faces-redirect=true";
    }

    /**
     * Create new
     */
    public void create() {
        if (userNotificationScheduleFacade.alreadyExists(selected.getDay(), selected.getHour(), selected.getMinute(), userController.getSignedInUser())) {
            JsfUtil.addErrorMessage("Notification already exists!");
            return;
        }

        persist(JsfUtil.PersistAction.CREATE, "New Notification was Successfully Created!");

        if (!JsfUtil.isValidationFailed()) {
            // No Jakarta Faces validation error. The CREATE operation is successfully performed.
            selected = null;            // Remove selection
            scheduleList = null;        // Invalidate to trigger re-query.
        }
    }

    /**
     * UPDATE
     */
    public void update() {
        persist(PersistAction.UPDATE, "Notification was Successfully Updated!");

        if (!JsfUtil.isValidationFailed()) {
            // No Jakarta Faces validation error. The CREATE operation is successfully performed.
            selected = null;            // Remove selection
            scheduleList = null;        // Invalidate to trigger re-query.
        }
    }

    /**
     * Delete selected from database
     */
    public void destroy() {
        persist(PersistAction.DELETE, "Notification was Successfully Deleted!");

        if (!JsfUtil.isValidationFailed()) {
            // No Jakarta Faces validation error. The DELETE operation is successfully performed.
            selected = null;            // Remove selection
            scheduleList = null;        // Invalidate to trigger re-query.
        }
    }

    /**
     * Perform CREATE, UPDATE (EDIT), and DELETE (DESTROY, REMOVE) Operations in the Database
     * @param persistAction  refers to CREATE, UPDATE (Edit) or DELETE action
     * @param successMessage displayed to inform the user about the result
     */
    private void persist(PersistAction persistAction, String successMessage) {
        if (selected != null) {
            try {
                if (persistAction != PersistAction.DELETE) {
                    /*
                     -------------------------------------------------
                     Perform CREATE or EDIT operation in the database.
                     -------------------------------------------------
                     The edit(selected) method performs the SAVE (STORE) operation of the "selected"
                     object in the database regardless of whether the object is a newly
                     created object (CREATE) or an edited (updated) object (EDIT or UPDATE).
                     */
                    notificationSchedulerService.scheduleTask(userNotificationScheduleFacade.edit(selected));
                } else {
                    /*
                     -----------------------------------------
                     Perform DELETE operation in the database.
                     -----------------------------------------
                     The remove(selected) method performs the DELETE operation of the "selected"
                     object in the database.
                     */
                    userNotificationScheduleFacade.remove(selected);
                    notificationSchedulerService.cancelTask(selected.getId());
                }
                JsfUtil.addSuccessMessage(successMessage);
            } catch (EJBException ex) {
                String msg = "";
                Throwable cause = ex.getCause();
                if (cause != null) {
                    msg = cause.getLocalizedMessage();
                }
                if (!msg.isEmpty()) {
                    JsfUtil.addErrorMessage(msg);
                } else {
                    JsfUtil.addErrorMessage(ex, "A persistence error occurred!");
                }
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, null, ex);
                JsfUtil.addErrorMessage(ex, "A persistence error occurred");
            }
        }
    }
}
