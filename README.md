# OpenStreet Locator

OpenStreet Locator is a small Android localization app built with OSMDroid and Volley. It records position payloads for a PHP backend and displays saved locations on an OpenStreetMap screen.

## Screenshots

<img width="300" alt="osm-sender" src="https://github.com/user-attachments/assets/89f96e5c-7fca-4853-b1ec-562ab65f7c11" />
<img width="300" alt="osm-map" src="https://github.com/user-attachments/assets/38fd30a8-da4e-46e4-aa35-5b59bd694244" />


## Overview

The app has a simple sender screen and a full map screen. The sender prepares latitude, longitude, date, and a device identifier for the backend. The map screen loads positions from JSON and places markers on OpenStreetMap.

## Features

- Runtime location permission request
- GPS updates with `LocationManager`
- Volley POST request to save coordinates
- OpenStreetMap display with OSMDroid
- Marker loading from a JSON endpoint
- Fallback demo markers when the backend is unavailable
- Cleartext network configuration for emulator backend access

## Tech Stack

- Java
- XML layouts
- AndroidX AppCompat
- Android Location APIs
- Volley
- OSMDroid
- OpenStreetMap tiles

## App Screens

- **OSM Sender**: shows the latest coordinate payload and send status.
- **OSM Map**: displays map tiles with loaded or demo markers.

## Project Structure

```text
app/
  src/main/
    java/com/example/lab14/
      MainActivity.java
      GoogleMapActivity.java
    res/
      layout/activity_main.xml
      layout/activity_google_map.xml
      xml/network_security_config.xml
docs/
  screenshots/
```

## Implementation

`MainActivity` manages location permissions, GPS updates, and Volley POST requests to `map_project/createPosition.php`. `GoogleMapActivity` configures OSMDroid, loads marker data from `map_project/getPosition.php`, and keeps demo markers available for a clear offline emulator state.

## Build

```powershell
.\gradlew.bat assembleDebug
```
