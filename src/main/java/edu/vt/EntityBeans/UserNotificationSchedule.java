/*
 * Created by Mikhail Schneide on 2025.12.2
 * Copyright © 2025 Mikhail Schneide. All rights reserved.
 */

package edu.vt.EntityBeans;

import java.io.Serial;
import java.io.Serializable;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "UserNotificationSchedule")
@NamedQueries({
        @NamedQuery(name = "UserNotificationSchedule.findByUserPrimaryKey", query = "SELECT p FROM UserNotificationSchedule p WHERE p.userId.id = :primaryKey")
        , @NamedQuery(name = "UserNotificationSchedule.findAll", query = "SELECT u FROM UserNotificationSchedule u")
        , @NamedQuery(name = "UserNotificationSchedule.findById", query = "SELECT u FROM UserNotificationSchedule u WHERE u.id = :id")
        , @NamedQuery(name = "UserNotificationSchedule.findExact", query = "SELECT u FROM UserNotificationSchedule u WHERE u.day = :day AND u.hour = :hour AND u.minute = :minute AND u.userId = :userId")
})
public class UserNotificationSchedule implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    // id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT NOT NULL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;

    @Basic(optional = false)
    @NotNull
    @Column(name = "hour")
    private Integer hour;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 128)
    @Column(name = "day")
    private String day;

    @Basic(optional = false)
    @NotNull
    @Column(name = "minute")
    private Integer minute;

    // user_id INT UNSIGNED NOT NULL,
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @ManyToOne
    private User userId;

    /*
     ***************************
     *   Getters and setters   *
     ***************************
     */

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getHour() {
        return hour;
    }

    public void setHour(Integer hour) {
        this.hour = hour;
    }

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public Integer getMinute() {
        return minute;
    }

    public void setMinute(Integer minute) {
        this.minute = minute;
    }

    public User getUserId() {
        return userId;
    }

    public void setUserId(User userId) {
        this.userId = userId;
    }

    /*
     ****************************************
     *   Instance Methods Used Internally   *
     ****************************************
     */

    // Generate and return a hash code value for the object with database primary key id
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    /*
     Checks if the UserPhoto object identified by 'object' is the same as the UserPhoto object identified by 'id'
     Parameter object = UserPhoto object identified by 'object'
     Returns True if the UserPhoto 'object' and 'id' are the same; otherwise, return False
     */
    @Override
    public boolean equals(Object object) {
        if (!(object instanceof UserNotificationSchedule other)) {
            return false;
        }
        return (this.id != null || other.id == null) && (this.id == null || this.id.equals(other.id));
    }

    // Return String representation of database primary key id
    @Override
    public String toString() {
        return id.toString();
    }
}
