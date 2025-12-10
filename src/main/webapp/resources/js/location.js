/*
 * Created by David Villon on 2025.12.08
 * Copyright © 2025 David Villon. All rights reserved.
 */

/*********************************************************************************************
 This file provides the JavaScript functions needed to obtain the user's browser geolocation
 and send it to the server-side JSF backing beans via PrimeFaces remoteCommand.
 *********************************************************************************************/

function requestUserLocation() {
    if (!navigator.geolocation) {
        alert('Geolocation is not supported by this browser.');
        return;
    }

    navigator.geolocation.getCurrentPosition(onLocationSuccess, onLocationError);
}

function onLocationSuccess(position) {
    var lat = position.coords.latitude;
    var lon = position.coords.longitude;

    // These IDs will be plain "latitude" and "longitude" (see prependId="false" below)
    var latInput = document.getElementById('latitude');
    var lonInput = document.getElementById('longitude');

    if (latInput && lonInput) {
        latInput.value = lat;
        lonInput.value = lon;
    } else {
        console.error('Latitude or longitude input element not found.');
        return;
    }

    if (typeof rcUpdateStoreFromCoords === 'function') {
        rcUpdateStoreFromCoords();
    } else {
        console.error('Remote command "rcUpdateStoreFromCoords" not found.');
    }
}

function onLocationError(error) {
    switch (error.code) {
        case error.PERMISSION_DENIED:
            alert('Location access denied. Please allow it in your browser.');
            break;
        case error.POSITION_UNAVAILABLE:
            alert('Location information is unavailable.');
            break;
        case error.TIMEOUT:
            alert('The request to get your location timed out.');
            break;
        default:
            alert('An unknown error occurred while getting your location.');
            break;
    }
}
