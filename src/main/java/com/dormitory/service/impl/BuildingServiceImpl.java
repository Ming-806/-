package com.dormitory.service.impl;

import com.dormitory.entity.Building;
import com.dormitory.repository.BuildingRepository;
import com.dormitory.repository.RoomRepository;
import com.dormitory.service.BuildingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BuildingServiceImpl implements BuildingService {

    @Autowired
    private BuildingRepository buildingRepository;
    
    @Autowired
    private RoomRepository roomRepository;

    @Override
    public Building saveBuilding(Building building) {
        // 检查名称是否已存在
        if (buildingRepository.existsByBuildingName(building.getBuildingName())) {
            throw new RuntimeException("宿舍楼名称已存在");
        }
        
        // 设置默认状态
        if (building.getStatus() == null) {
            building.setStatus(1);
        }
        
        return buildingRepository.save(building);
    }

    @Override
    public Building updateBuilding(Building building) {
        // 检查宿舍楼是否存在
        Building existingBuilding = buildingRepository.findById(building.getId())
                .orElseThrow(() -> new RuntimeException("宿舍楼不存在"));
        
        // 检查名称是否与其他宿舍楼冲突
        if (!existingBuilding.getBuildingName().equals(building.getBuildingName()) && 
            buildingRepository.existsByBuildingName(building.getBuildingName())) {
            throw new RuntimeException("宿舍楼名称已存在");
        }
        
        // 更新字段
        existingBuilding.setBuildingName(building.getBuildingName());
        existingBuilding.setBuildingType(building.getBuildingType());
        existingBuilding.setTotalFloors(building.getTotalFloors());
        existingBuilding.setTotalRooms(building.getTotalRooms());
        existingBuilding.setDescription(building.getDescription());
        existingBuilding.setStatus(building.getStatus());
        
        return buildingRepository.save(existingBuilding);
    }

    @Override
    public void deleteBuilding(Long id) {
        // 检查宿舍楼是否存在
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("宿舍楼不存在"));
        
        // 检查是否有房间关联
        if (building.getRooms() != null && !building.getRooms().isEmpty()) {
            // 进一步检查房间中是否有学生入住
            boolean hasOccupiedRooms = building.getRooms().stream()
                    .anyMatch(room -> room.getCurrentOccupancy() > 0 || 
                           (room.getStudents() != null && !room.getStudents().isEmpty()));
            
            if (hasOccupiedRooms) {
                throw new RuntimeException("该宿舍楼中存在已入住的房间，无法删除。请先将学生移出后再尝试删除。");
            }
            
            // 检查是否有报修记录
            boolean hasRepairs = building.getRooms().stream()
                    .anyMatch(room -> room.getRepairs() != null && !room.getRepairs().isEmpty());
            
            if (hasRepairs) {
                throw new RuntimeException("该宿舍楼中存在报修记录，无法删除。请先处理相关报修记录后再尝试删除。");
            }
            
            // 清空关联的房间，确保级联删除正常工作
            building.getRooms().clear();
            buildingRepository.save(building);
        }
        
        // 删除宿舍楼
        buildingRepository.deleteById(id);
    }

    @Override
    public Building getBuildingById(Long id) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("宿舍楼不存在"));
        
        // 直接从数据库查询该宿舍楼下已入住房间数量
        long occupiedRoomsCount = roomRepository.countByBuilding_IdAndStatus(building.getId(), 2) + 
                                 roomRepository.countByBuilding_IdAndCurrentOccupancyGreaterThan(building.getId(), 0);
        
        // 设置已入住房间数量
        building.setOccupiedRooms((int) occupiedRoomsCount);
        // 计算并设置空房间数量
        int totalRooms = building.getTotalRooms() != null ? building.getTotalRooms() : 0;
        int vacantRooms = totalRooms - (int) occupiedRoomsCount;
        building.setVacantRooms(vacantRooms > 0 ? vacantRooms : 0);
        
        return building;
    }

    @Override
    public List<Building> getAllBuildings() {
        List<Building> buildings = buildingRepository.findAll();
        // 为每个Building计算已入住房间数量
        for (Building building : buildings) {
            // 直接从数据库查询该宿舍楼下已入住房间数量
            long occupiedRoomsCount = roomRepository.countByBuilding_IdAndStatus(building.getId(), 2) + 
                                     roomRepository.countByBuilding_IdAndCurrentOccupancyGreaterThan(building.getId(), 0);
            // 直接设置已入住房间数量
            building.setOccupiedRooms((int) occupiedRoomsCount);
            // 计算并设置空房间数量
            int totalRooms = building.getTotalRooms() != null ? building.getTotalRooms() : 0;
            int vacantRooms = totalRooms - (int) occupiedRoomsCount;
            building.setVacantRooms(vacantRooms > 0 ? vacantRooms : 0);
        }
        return buildings;
    }

    @Override
    public long getBuildingCount() {
        return buildingRepository.count();
    }

    @Override
    public List<Building> searchBuildings(String keyword) {
        List<Building> buildings = buildingRepository.findByBuildingNameContaining(keyword);
        // 为每个Building计算已入住房间数量
        for (Building building : buildings) {
            // 直接从数据库查询该宿舍楼下已入住房间数量
            long occupiedRoomsCount = roomRepository.countByBuilding_IdAndStatus(building.getId(), 2) + 
                                     roomRepository.countByBuilding_IdAndCurrentOccupancyGreaterThan(building.getId(), 0);
            building.setOccupiedRooms((int) occupiedRoomsCount);
            // 计算并设置空房间数量
            int totalRooms = building.getTotalRooms() != null ? building.getTotalRooms() : 0;
            int vacantRooms = totalRooms - (int) occupiedRoomsCount;
            building.setVacantRooms(vacantRooms > 0 ? vacantRooms : 0);
        }
        return buildings;
    }

    @Override
    public Building getBuildingByName(String name) {
        return buildingRepository.findByBuildingName(name).orElse(null);
    }

    @Override
    public List<Building> getBuildingsByType(String type) {
        List<Building> buildings = buildingRepository.findByBuildingType(type);
        // 为每个Building计算已入住房间数量
        for (Building building : buildings) {
            // 直接从数据库查询该宿舍楼下已入住房间数量
            long occupiedRoomsCount = roomRepository.countByBuilding_IdAndStatus(building.getId(), 2) + 
                                     roomRepository.countByBuilding_IdAndCurrentOccupancyGreaterThan(building.getId(), 0);
            building.setOccupiedRooms((int) occupiedRoomsCount);
            // 计算并设置空房间数量
            int totalRooms = building.getTotalRooms() != null ? building.getTotalRooms() : 0;
            int vacantRooms = totalRooms - (int) occupiedRoomsCount;
            building.setVacantRooms(vacantRooms > 0 ? vacantRooms : 0);
        }
        return buildings;
    }

    @Override
    public List<Building> getActiveBuildings() {
        List<Building> buildings = buildingRepository.findByStatus(1);
        // 为每个Building计算已入住房间数量
        for (Building building : buildings) {
            // 直接从数据库查询该宿舍楼下已入住房间数量
            long occupiedRoomsCount = roomRepository.countByBuilding_IdAndStatus(building.getId(), 2) + 
                                     roomRepository.countByBuilding_IdAndCurrentOccupancyGreaterThan(building.getId(), 0);
            building.setOccupiedRooms((int) occupiedRoomsCount);
            // 计算并设置空房间数量
            int totalRooms = building.getTotalRooms() != null ? building.getTotalRooms() : 0;
            int vacantRooms = totalRooms - (int) occupiedRoomsCount;
            building.setVacantRooms(vacantRooms > 0 ? vacantRooms : 0);
        }
        return buildings;
    }
}