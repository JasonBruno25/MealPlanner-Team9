# -------------------------------------------------------
# SQL script to create Meal Planner Database (MealDB)
# tables.
# Created by Osman Balci
# -------------------------------------------------------

/*
Tables to be dropped must be listed in logical order based on dependency.
UserFavorite and UserPhoto depend on User. Therefore, they must be dropped before User.
*/
DROP TABLE IF EXISTS KrogerIngredient, UserFavorite, Meal, UserNotificationSchedule, UserPhoto, User;

CREATE TABLE User (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    username VARCHAR(32) NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(32) NOT NULL,
    middle_name VARCHAR(32),
    last_name VARCHAR(32) NOT NULL,
    address1 VARCHAR(128) NOT NULL,
    address2 VARCHAR(128),
    city VARCHAR(64) NOT NULL,
    state_name VARCHAR(32) NOT NULL,
    zipcode VARCHAR(10) NOT NULL,
    security_question VARCHAR(255) NOT NULL,
    security_answer VARCHAR(128) NOT NULL,
    email VARCHAR(128) NOT NULL,
    two_fa_status INT NOT NULL,
    cell_phone_number VARCHAR(24),
    cell_phone_carrier VARCHAR(32),
    timezone VARCHAR(40),
    PRIMARY KEY (id)
);

CREATE TABLE UserPhoto (
    id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT NOT NULL,
    extension ENUM('jpeg', 'jpg', 'png', 'gif') NOT NULL,
    user_id INT UNSIGNED NOT NULL,
    FOREIGN KEY (user_id) REFERENCES User(id) ON DELETE CASCADE
);

CREATE TABLE Meal (
    id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT NOT NULL,
    name VARCHAR(128) NOT NULL,
    image_url VARCHAR(512),
    video_url VARCHAR(512),
    ingredients VARCHAR(1024) NOT NULL,
    measures VARCHAR(1024) NOT NULL,
    category VARCHAR(128) NOT NULL,
    area VARCHAR(128) NOT NULL,
    user_id INT UNSIGNED NOT NULL,
    FOREIGN KEY (user_id) REFERENCES User(id) ON DELETE CASCADE
);

CREATE TABLE UserFavorite (
    id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT NOT NULL,
    user_id INT UNSIGNED NOT NULL,
    meal_id INT UNSIGNED NOT NULL,
    favorited_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uniq_user_meal (user_id, meal_id),
    FOREIGN KEY (user_id) REFERENCES User(id) ON DELETE CASCADE,
    FOREIGN KEY (meal_id) REFERENCES Meal(id) ON DELETE CASCADE
);


CREATE TABLE KrogerIngredient (
    id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT NOT NULL,
    manufacturer VARCHAR(64) NOT NULL,
    name VARCHAR(64) NOT NULL,
    image_url VARCHAR(512) NOT NULL,
    product_url VARCHAR(512) NOT NULL,
    price DOUBLE NOT NULL,
    meal_id INT UNSIGNED NOT NULL,
    FOREIGN KEY (meal_id) REFERENCES Meal(id) ON DELETE CASCADE
);

CREATE TABLE UserNotificationSchedule (
    id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT NOT NULL,
    hour INT UNSIGNED NOT NULL,
    days VARCHAR(128) NOT NULL,
    user_id INT UNSIGNED NOT NULL,
    FOREIGN KEY (user_id) REFERENCES User(id) ON DELETE CASCADE
);

INSERT INTO `User` VALUES (0,'public','','','','','','','','','','','','',0,'',NULL,'Etc/Utc');
