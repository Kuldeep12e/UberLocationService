package com.example.uberprojectlocationservice.controllers;

import com.example.uberprojectlocationservice.dto.DriverLocationDto;
import com.example.uberprojectlocationservice.dto.NearByDriverRequestDto;
import com.example.uberprojectlocationservice.dto.SaveDriverLocationRequestDto;
import com.example.uberprojectlocationservice.services.LocationService;
import com.example.uberprojectlocationservice.services.RedisLocationServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.GeoOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("api/location")
public class LocationController {



    private RedisLocationServiceImpl redisLocationService;

    public LocationController(RedisLocationServiceImpl redisLocationService) {
        this.redisLocationService = redisLocationService;
    }

    @PostMapping("/driver")
    public ResponseEntity<Boolean> saveLocation(@RequestBody SaveDriverLocationRequestDto saveDriverLocationRequestDto) {
        try{
           boolean response = redisLocationService.saveDriverLocation( saveDriverLocationRequestDto.getDriverId(),
                   saveDriverLocationRequestDto.getLatitude(), saveDriverLocationRequestDto.getLongitude());
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch(Exception e){
            return new ResponseEntity<>(false,HttpStatus.BAD_REQUEST);
        }


    }

    @PostMapping ("/nearby/driver")
    public ResponseEntity<List<DriverLocationDto >> getNearbyDriver(@RequestBody NearByDriverRequestDto nearByDriverRequestDto){
        List<DriverLocationDto> drivers = redisLocationService.getNearbyDriver(nearByDriverRequestDto.getLatitude(), nearByDriverRequestDto.getLongitude());

        return new ResponseEntity<>(drivers, HttpStatus.OK);
    }
}
