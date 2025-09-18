package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/weather")
public class WeatherController {

    private final String WEATHER_API = "https://api.openweathermap.org/data/2.5/weather";
    private final String GEO_API = "http://api.openweathermap.org/geo/1.0/direct";
    private final String API_KEY = "6df06dfc28dfa59f13827a26f3fc5fb4";

    // Endpoint con lat/lon
    @GetMapping()
    public String getWeatherByCoordinates(@RequestParam String latitude, @RequestParam String longitude) {
        RestTemplate restTemplate = new RestTemplate();
        String url = WEATHER_API + "?lat=" + latitude + "&lon=" + longitude
                + "&units=metric" + "&appid=" + API_KEY;
        String result = restTemplate.getForObject(url, String.class);
        return result != null ? result : "Error: Unable to fetch weather data.";
    }

    // Endpoint por ciudad
    @GetMapping("/city")
    public String getWeatherByCity(@RequestParam String city) {
        RestTemplate restTemplate = new RestTemplate();

        try {
            // 1. Buscar coordenadas en México
            String geoUrl = GEO_API + "?q=" + city + ",MX&limit=1&appid=" + API_KEY;
            GeoLocation[] locations = restTemplate.getForObject(geoUrl, GeoLocation[].class);

            if (locations == null || locations.length == 0) {
                return "Error: City not found.";
            }

            double lat = locations[0].getLat();
            double lon = locations[0].getLon();

            // 2. Usar coordenadas para obtener clima
            String weatherUrl = WEATHER_API + "?lat=" + lat + "&lon=" + lon
                    + "&units=metric&appid=" + API_KEY;

            String weatherData = restTemplate.getForObject(weatherUrl, String.class);
            return weatherData != null ? weatherData : "Error: Unable to fetch weather data.";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
