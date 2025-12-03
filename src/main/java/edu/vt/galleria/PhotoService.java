/*
 * Created by Osman Balci on 2025.10.24
 * Copyright © 2025 Osman Balci. All rights reserved.
 */

package edu.vt.galleria;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

@Named(value = "photoService")
@ApplicationScoped
public class PhotoService {
    /*
    ============================
    Instance Variable (Property)
    ============================
     */
    private List<Photo> listOfPhotos;

    /*
    The PostConstruct annotation is used on a method that needs to be executed after
    dependency injection is done to perform any initialization. The initialization
    method init() is the first method invoked before this class is put into service.
     */
    @PostConstruct
    public void init() {
        listOfPhotos = new ArrayList<>();

        listOfPhotos.add(new Photo("/resources/images/photos/photo1.jpg", "/resources/images/photos/photo1s.jpg",
                "Panang chicken curry", "Panang Chicken Curry - A Thai curry made with coconut milk and peanuts, usually milder and sweeter than red curry."));
        listOfPhotos.add(new Photo("/resources/images/photos/photo2.jpg", "/resources/images/photos/photo2s.jpg",
                "Aussie Burgers", "Aussie Burgers - A classic Australian burger often topped with beetroot, a fried egg, and grilled pineapple."));
        listOfPhotos.add(new Photo("/resources/images/photos/photo3.jpg", "/resources/images/photos/photo3s.jpg",
                "Shakshuka with feta", "Shakshuka with Feta - Eggs poached in a spicy tomato sauce, popular across North Africa and the Middle East."));
        listOfPhotos.add(new Photo("/resources/images/photos/photo4.jpg", "/resources/images/photos/photo4s.jpg",
                "Polish doughnuts", "Polish Doughnuts (Pączki) - Traditionally eaten on Fat Thursday or Fat Tuesday before Lent."));
        listOfPhotos.add(new Photo("/resources/images/photos/photo5.jpg", "/resources/images/photos/photo5s.jpg",
                "Date squares", "Date Squares - A Canadian dessert bar made with a sweet date filling and a buttery oat crumble."));
        listOfPhotos.add(new Photo("/resources/images/photos/photo6.jpg", "/resources/images/photos/photo6s.jpg",
                "Peanut butter cookies", "Peanut Butter Cookies - The criss-cross fork pattern helps the dense dough bake evenly."));
        listOfPhotos.add(new Photo("/resources/images/photos/photo7.jpg", "/resources/images/photos/photo7s.jpg",
                "Arepa Pabellón", "Arepa Pabellón - Inspired by Venezuela’s national dish with shredded beef, beans, plantains, and cheese."));
        listOfPhotos.add(new Photo("/resources/images/photos/photo8.jpg", "/resources/images/photos/photo8s.jpg",
                "Lamb with tomato and sweet spices", "Lamb with Tomato and Sweet Spices - A Middle Eastern-style slow cooked lamb dish flavored with cinnamon and allspice."));
        listOfPhotos.add(new Photo("/resources/images/photos/photo9.jpg", "/resources/images/photos/photo9s.jpg",
                "Chicken Parmentier", "Chicken Parmentier - A French layered casserole similar to shepherd’s pie, topped with creamy mashed potatoes."));
    }

    /*
    =============
    Getter Method
    =============
     */
    public List<Photo> getListOfPhotos() {
        return listOfPhotos;
    }

    /*
    ===============
    Instance Method
    ===============
     */
    public String imageCaption(Photo aPhoto) {

        // Obtain photo number 1 to 12
        int index = listOfPhotos.indexOf(aPhoto) + 1;

        // Define the bundle key value
        String bundleKey = "Caption" + index;

        FacesContext context = FacesContext.getCurrentInstance();
        ResourceBundle bundle = context.getApplication().getResourceBundle(context, "bundle");

        return bundle.getString(bundleKey);
    }
}
