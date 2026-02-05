package com.dormitory.controller;

import com.dormitory.entity.Room;
import com.dormitory.entity.Student;
import com.dormitory.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createRoom(@RequestBody Room room) {
        Map<String, Object> result = new HashMap<>();
        try {
            Room saved = roomService.saveRoom(room);
            result.put("success", true);
            result.put("data", saved);
            result.put("message", "房间创建成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateRoom(@PathVariable Long id, @RequestBody Room room) {
        Map<String, Object> result = new HashMap<>();
        try {
            room.setId(id);
            Room updated = roomService.updateRoom(room);
            result.put("success", true);
            result.put("data", updated);
            result.put("message", "房间更新成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteRoom(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            roomService.deleteRoom(id);
            result.put("success", true);
            result.put("message", "房间删除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRooms() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Room> rooms = roomService.getAllRooms();
            result.put("success", true);
            result.put("data", rooms);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRoomById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Room room = roomService.getRoomById(id);
            result.put("success", true);
            result.put("data", room);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getRoomCount() {
        Map<String, Object> result = new HashMap<>();
        try {
            long count = roomService.getRoomCount();
            result.put("success", true);
            result.put("data", count);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/building/{buildingId}")
    public ResponseEntity<Map<String, Object>> getRoomsByBuilding(@PathVariable Long buildingId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Room> rooms = roomService.getRoomsByBuildingId(buildingId);
            result.put("success", true);
            result.put("data", rooms);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/available")
    public ResponseEntity<Map<String, Object>> getAvailableRooms() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Room> rooms = roomService.getAvailableRooms();
            result.put("success", true);
            result.put("data", rooms);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchRooms(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Room> rooms = roomService.searchRooms(keyword);
            result.put("success", true);
            result.put("data", rooms);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
    
    /**
     * 获取指定房间的学生列表
     */
    @GetMapping("/{id}/students")
    public ResponseEntity<Map<String, Object>> getRoomStudents(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 先获取房间信息
            Room room = roomService.getRoomById(id);
            if (room != null) {
                // 获取房间关联的学生列表
                List<Student> students = room.getStudents();
                result.put("success", true);
                result.put("data", students);
                result.put("message", "获取学生列表成功");
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "房间不存在");
                return ResponseEntity.badRequest().body(result);
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}