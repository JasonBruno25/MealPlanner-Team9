/*
 * Created by Osman Balci on 2025.9.26
 * Copyright © 2025 Osman Balci. All rights reserved.
 */
package edu.vt.globals;

public final class Constants {
    /*
    ==================================================
    |   Use of Class Variables as Global Constants   |
    ==================================================
    All of the variables in this class are Class Variables (typed with the "static" keyword)
    with Constant values, which can be accessed in any Java class file in the project by specifying
    Constants.CONSTANTNAME, i.e., ClassName.ClassVariableNameInCaps

    Constants are specified in capital letters.
     */

    // ------------------------------
    // Kroger Developer API Config
    // ------------------------------
    public static final String KROGER_CLIENT_ID = "cloudmeals-bbc9f3tc";
    public static final String KROGER_CLIENT_SECRET = "vy2P8vcw23rDOYlzBnsDAsGev8c9zOG2DikJvWlu";
    public static final String KROGER_TOKEN_URL = "https://api-ce.kroger.com/v1/connect/oauth2/token";
    public static final String KROGER_SCOPE = "product.compact";
    public static final String KROGER_API_BASE = "https://api-ce.kroger.com/v1";
    public static final String KROGER_DEFAULT_LOCATION_ID = "";
    // 01100002

    /*
    =====================================================
    |   Our Design Decision for Use of External Files   |
    =====================================================
    We decided to use directories external to our application for the storage and retrieval of user's files.
    We do not want to store/retrieve external files into/from our database for the following reasons:

    (a) Database storage and retrieval of large files as BLOB (Binary Large OBject) degrades performance.
    (b) BLOBs increase the database complexity.
    (c) The operating system handles the external files instead of the database management system.

    WildFly provides an internal web server, named Undertow, to access and display external files.
     */

    //---------------
    // To run locally
    //---------------
    // public static final String PHOTOS_ABSOLUTE_PATH = "../DocRoot/MealPlannerUserPhotoStorage/";

    //-----------------------------------------------------
    // Deploy
    //-----------------------------------------------------
    public static final String PHOTOS_ABSOLUTE_PATH = "/opt/wildfly/DocRoot/MealPlannerUserPhotoStorage/";

    //-----------------------------------------------------
    // Undertow example:
    // subsystem=undertow/configuration=handler/file=MealPhotosDirHandler/:add(cache-buffer-size=1024,cache-buffers=1024,directory-listing=false,follow-symlink=true,path=/Users/jj246/DocRoot/MealPlannerUserPhotoStorage/)
    //
    // subsystem=undertow/server=default-server/host=default-host/location=\/mealplanneruserprofilephotos/:add(handler=MealPhotosDirHandler)
    //
    // :reload
    //
    // exit
    //-----------------------------------------------------


    //---------------
    // To run locally
    //---------------
    // public static final String PHOTOS_URI = "http://localhost:8080/mealplanneruserprofilephotos/";

    //--------------------------------------------------------------------------------
    // Deploy
    //--------------------------------------------------------------------------------
    public static final String PHOTOS_URI = "https://wildfly.cs3754.licas.dev/mealplanneruserprofilephotos/";

    /* 
    =============================================
    |   Our Design Decision for Profile Photo   |
    =============================================
    We do not want to use the uploaded user profile photo as is, which may be very large
    degrading performance. We scale it down to size 200x200 called the Thumbnail photo size.
     */
    public static final Integer THUMBNAIL_SIZE = 200;

    public static final String[] US_STATE_NAMES = {"Alabama", "Alaska", "Arizona", "Arkansas",
            "California", "Colorado", "Connecticut", "Delaware", "Florida", "Georgia",
            "Hawaii", "Idaho", "Illinois", "Indiana", "Iowa", "Kansas", "Kentucky",
            "Louisiana", "Maine", "Maryland", "Massachusetts", "Michigan", "Minnesota",
            "Mississippi", "Missouri", "Montana", "Nebraska", "Nevada", "New Hampshire",
            "New Jersey", "New Mexico", "New York", "North Carolina", "North Dakota",
            "Ohio", "Oklahoma", "Oregon", "Pennsylvania", "Rhode Island", "South Carolina",
            "South Dakota", "Tennessee", "Texas", "Utah", "Vermont", "Virginia", "Washington",
            "West Virginia", "Wisconsin", "Wyoming"};
    /*
     A security question is selected and answered by the user at the time of account creation.
     The selected question/answer is used as a second level of authentication for
     (a) resetting user's password, and (b) deleting user's account.
     */
    public static final String[] SECURITY_QUESTIONS_EN = {
            "In what city or town did your mother and father meet?",
            "In what city or town were you born?",
            "What did you want to be when you grew up?",
            "What do you remember most from your childhood?",
            "What is the name of the boy or girl that you first kissed?",
            "What is the name of the first school you attended?",
            "What is the name of your favorite childhood friend?",
            "What is the name of your first pet?",
            "What is your mother's maiden name?",
            "What was your favorite place to visit as a child?"
    };

    public static final String[] SECURITY_QUESTIONS_ES = {
            "¿En qué ciudad o pueblo se conocieron tu madre y tu padre?",
            "¿En qué ciudad o pueblo naciste?",
            "¿Qué querías ser cuando fueras mayor?",
            "¿Qué es lo que más recuerdas de tu infancia?",
            "¿Cuál es el nombre del chico o chica que besaste por primera vez?",
            "¿Cuál es el nombre de la primera escuela a la que asististe?",
            "¿Cuál es el nombre de tu mejor amigo de la infancia?",
            "¿Cuál es el nombre de tu primera mascota?",
            "¿Cuál es el apellido de soltera de tu madre?",
            "¿Cuál era tu lugar favorito para visitar cuando eras niño?"
    };

    public static final String[] SECURITY_QUESTIONS_TR = {
            "Anne ve babanız hangi şehirde tanıştı?",
            "Hangi şehirde doğdunuz?",
            "Büyüyünce ne olmak istiyordunuz?",
            "Çocukluğunuza dair en çok ne hatırlıyorsunuz?",
            "İlk öpüştüğünüz kızın veya erkeğin adı nedir?",
            "İlkokulunuzun adı nedir?",
            "En sevdiğiniz çocukluk arkadaşınızın adı ne?",
            "İlk evcil hayvanınızın adı nedir?",
            "Annenizin kızlık soyadı nedir?",
            "Çocukken ziyaret etmeyi en sevdiğiniz yer neresiydi?"
    };

    public static final String[] MEAL_CATEGORIES = {"Beef", "Breakfast", "Chicken",
            "Dessert", "Goat", "Lamb", "Miscellaneous", "Pasta", "Pork", "Seafood",
            "Side", "Starter", "Vegan", "Vegetarian"};

    public static final String[] MEAL_AREAS = {"Algerian", "American", "Argentinian",
            "Australian", "British", "Canadian", "Chinese", "Croatian", "Dutch", "Egyptian",
            "Filipino", "French", "Greek", "Indian", "Irish", "Italian", "Jamaican", "Japanese",
            "Kenyan", "Malaysian", "Mexican", "Moroccan", "Norwegian", "Polish", "Portuguese",
            "Russian", "Russian", "Saudia Arabian", "Slovakian", "Spanish", "Syrian", "Thai",
            "Tunisian", "Turkish", "Ukrainian", "Uruguayan", "Venezulan", "Vietnamese"};

    public static final String[] SHORT_DAY_NAMES = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    public static final Integer PUBLIC_USER_ID = 0;
}
