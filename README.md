# Cloud Software Development Team 9 Meal Planner

## Undertow commands
* `/subsystem=undertow/configuration=handler/file=MealPlannerUserPhotosDirHandler/:add(cache-buffer-size=1024,cache-buffers=1024,directory-listing=false,follow-symlink=true,path=/opt/wildfly/DocRoot/MealPlannerUserPhotoStorage/)`
* `/subsystem=undertow/server=default-server/host=default-host/location=\/mealplanneruserprofilephotos/:add(handler=MealPlannerUserPhotosDirHandler)`
* `:reload`
