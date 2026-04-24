package com.campus.booking.controller;

import com.campus.booking.entity.Room;
import com.campus.booking.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller // Perhatikan, ini @Controller, BUKAN @RestController
@RequiredArgsConstructor
public class RoomGraphQLController {

    private final RoomService roomService;

    @QueryMapping
    public List<Room> getAllRooms() {
        return roomService.getAllRooms();
    }

    @QueryMapping
    public List<Room> getAvailableRooms() {
        return roomService.getAvailableRooms();
    }
}