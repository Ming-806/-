package com.dormitory.controller;

import com.dormitory.entity.Building;
import com.dormitory.service.BuildingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/buildings")
public class BuildingController {

    @Autowired
    private BuildingService buildingService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createBuilding(@RequestBody Building building) {
        Map<String, Object> result = new HashMap<>();
        try {
            Building saved = buildingService.saveBuilding(building);
            result.put("success", true);
            result.put("data", saved);
            result.put("message", "宿舍楼创建成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateBuilding(@PathVariable Long id, @RequestBody Building building) {
        Map<String, Object> result = new HashMap<>();
        try {
            building.setId(id);
            Building updated = buildingService.updateBuilding(building);
            result.put("success", true);
            result.put("data", updated);
            result.put("message", "宿舍楼更新成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteBuilding(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            buildingService.deleteBuilding(id);
            result.put("success", true);
            result.put("message", "宿舍楼删除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllBuildings() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Building> buildings = buildingService.getAllBuildings();
            result.put("success", true);
            result.put("data", buildings);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getBuildingById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Building building = buildingService.getBuildingById(id);
            result.put("success", true);
            result.put("data", building);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getBuildingCount() {
        Map<String, Object> result = new HashMap<>();
        try {
            long count = buildingService.getBuildingCount();
            result.put("success", true);
            result.put("data", count);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchBuildings(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Building> buildings = buildingService.searchBuildings(keyword);
            result.put("success", true);
            result.put("data", buildings);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}