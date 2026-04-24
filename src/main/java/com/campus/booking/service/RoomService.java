package com.campus.booking.service;

import com.campus.booking.dto.BookingRequestDTO;
import com.campus.booking.entity.BookingHistory;
import com.campus.booking.entity.Room;
import com.campus.booking.repository.BookingHistoryRepository;
import com.campus.booking.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final BookingHistoryRepository bookingHistoryRepository;

    @Cacheable(value = "rooms")
    public List<Room> getAllRooms(){
        System.out.println("LOG: Ambil dari MySQL!");
        return roomRepository.findAll();
    }

    @Cacheable(value = "room", key = "#id")
    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ruangan tidak ditemukan!"));
    }

    @CacheEvict(value = {"rooms", "available_rooms"}, allEntries = true)
    public Room addRoom(Room room) {
        return roomRepository.save(room);
    }

    @CacheEvict(value = {"rooms", "room", "available_rooms"}, allEntries = true)
    public BookingHistory bookRoom(Long id, BookingRequestDTO request) {
        Room room = getRoomById(id);

        if (!"AVAILABLE".equals(room.getStatus())) {
            throw new RuntimeException("Ruangan sedang tidak tersedia!");
        }

        room.setStatus("BOOKED");
        roomRepository.save(room);

        BookingHistory history = new BookingHistory();
        history.setStudentName(request.getStudentName());
        history.setPurpose(request.getPurpose());
        history.setBookingTime(LocalDateTime.now());
        history.setRoom(room);

        return bookingHistoryRepository.save(history);
    }

    @CacheEvict(value = {"rooms", "room", "available_rooms"}, allEntries = true)
    public void deleteRoom(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new RuntimeException("Ruangan tidak ditemukan!");
        }
        roomRepository.deleteById(id);
    }

    @Cacheable(value = "available_rooms")
    public List<Room> getAvailableRooms() {
        System.out.println("LOG: Mencari ruangan AVAILABLE dari MySQL....");
        return roomRepository.findByStatus("AVAILABLE");
    }
}
