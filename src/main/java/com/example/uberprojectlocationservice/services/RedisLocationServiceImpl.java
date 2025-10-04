package com.example.uberprojectlocationservice.services;

import com.example.uberprojectlocationservice.dto.DriverLocationDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.GeoOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.List;


@Service
public class RedisLocationServiceImpl implements LocationService {
    private StringRedisTemplate stringRedisTemplate;
    private static final String DRIVER_GEO_OPS_KEY = "driver";
    private static final Double SEARCH_RADIUS = 5.0;


    public RedisLocationServiceImpl(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public Boolean saveDriverLocation(String driverId, Double latitude, Double longitude) {
        GeoOperations<String, String> geoOperations = stringRedisTemplate.opsForGeo();
        geoOperations.add(DRIVER_GEO_OPS_KEY, new RedisGeoCommands.GeoLocation<>(driverId,
                new Point(longitude, latitude)));

        return true;
    }

    @Override
    public List<DriverLocationDto> getNearbyDriver(Double latitude, Double longitude) {
        GeoOperations<String, String> geoOperations = stringRedisTemplate.opsForGeo();
        Distance distance = new Distance(SEARCH_RADIUS, Metrics.KILOMETERS);

        // FIXED: longitude first, then latitude
        Circle circle = new Circle(new Point(longitude, latitude), distance);

        GeoResults<RedisGeoCommands.GeoLocation<String>> geoResults =
                geoOperations.radius(DRIVER_GEO_OPS_KEY, circle);

        List<DriverLocationDto> drivers = new ArrayList<>();

        if (geoResults != null) {
            for (GeoResult<RedisGeoCommands.GeoLocation<String>> geoResult : geoResults) {
                Point point = geoOperations.position(DRIVER_GEO_OPS_KEY,geoResult.getContent().getName()).get(0);

                DriverLocationDto driverLocationDto = DriverLocationDto.builder()
                        .driverId(geoResult.getContent().getName())
                        .longitude(point.getX())
                        .latitude(point.getY())
                        .build();

                drivers.add(driverLocationDto);
            }
        }



        return drivers;
    }
}