package com.dormitory.service.impl;

import com.dormitory.entity.Building;
import com.dormitory.entity.Room;
import com.dormitory.repository.BuildingRepository;
import com.dormitory.repository.RoomRepository;
import com.dormitory.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomServiceImpl implements RoomService {

    @Autowired
    private RoomRepository roomRepository;
    
    @Autowired
    private BuildingRepository buildingRepository;

    @Override
    public Room saveRoom(Room room) {
        // 关键：需要手动设置Building
        if (room.getBuilding() != null && room.getBuilding().getId() != null) {
            // 从数据库加载Building实体
            Building building = buildingRepository.findById(room.getBuilding().getId())
                .orElseThrow(() -> new RuntimeException("宿舍楼不存在，ID: " + room.getBuilding().getId()));
            room.setBuilding(building);
        } else {
            throw new RuntimeException("房间必须关联一个宿舍楼");
        }
        
        // 检查房间号是否已存在
        if (roomRepository.existsByBuilding_IdAndRoomNumber(room.getBuilding().getId(), room.getRoomNumber())) {
            throw new RuntimeException("该宿舍楼中房间号已存在");
        }
        
        // 设置默认状态
        if (room.getStatus() == null) {
            room.setStatus(1);
        }
        
        // 设置默认当前入住人数
        if (room.getCurrentOccupancy() == null) {
            room.setCurrentOccupancy(0);
        }
        
        Room savedRoom = roomRepository.save(room);
        
        // 更新宿舍楼的房间总数
        updateBuildingTotalRooms(room.getBuilding().getId());
        
        return savedRoom;
    }

    @Override
    public Room updateRoom(Room room) {
        // 检查房间是否存在
        Room existingRoom = roomRepository.findById(room.getId())
                .orElseThrow(() -> new RuntimeException("房间不存在"));
        
        // 检查房间号是否与其他房间冲突
        if (!existingRoom.getRoomNumber().equals(room.getRoomNumber()) || 
            !existingRoom.getBuilding().getId().equals(room.getBuilding().getId())) {
            if (roomRepository.existsByBuilding_IdAndRoomNumber(room.getBuilding().getId(), room.getRoomNumber())) {
                throw new RuntimeException("该宿舍楼中房间号已存在");
            }
        }
        
        // 更新字段
        existingRoom.setRoomNumber(room.getRoomNumber());
        existingRoom.setBuilding(room.getBuilding());
        existingRoom.setFloor(room.getFloor());
        existingRoom.setRoomType(room.getRoomType());
        existingRoom.setCapacity(room.getCapacity());
        existingRoom.setCurrentOccupancy(room.getCurrentOccupancy());
        existingRoom.setDescription(room.getDescription());
        existingRoom.setStatus(room.getStatus());
        
        Room updatedRoom = roomRepository.save(existingRoom);
        
        // 更新宿舍楼的相关数据，确保空房间数量正确计算
        updateBuildingTotalRooms(room.getBuilding().getId());
        
        return updatedRoom;
    }

    @Override
    public void deleteRoom(Long id) {
        // 检查房间是否存在
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("房间不存在"));
        
        // 检查是否有学生入住
        if (room.getCurrentOccupancy() > 0) {
            throw new RuntimeException("该房间有学生入住，无法删除");
        }
        
        Long buildingId = room.getBuilding().getId();
        
        roomRepository.deleteById(id);
        
        // 更新宿舍楼的房间总数
        updateBuildingTotalRooms(buildingId);
    }

    @Override
    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("房间不存在"));
    }

    @Override
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    @Override
    public long getRoomCount() {
        return roomRepository.count();
    }

    @Override
    public List<Room> getRoomsByBuildingId(Long buildingId) {
        return roomRepository.findByBuilding_Id(buildingId);
    }

    @Override
    public List<Room> getAvailableRooms() {
        return roomRepository.findAvailableRooms();
    }

    @Override
    public List<Room> searchRooms(String keyword) {
        return roomRepository.findByRoomNumberContaining(keyword);
    }

    @Override
    public List<Room> getRoomsByFloor(Integer floor) {
        return roomRepository.findByFloor(floor);
    }

    @Override
    public List<Room> getRoomsByType(String type) {
        return roomRepository.findByRoomType(type);
    }

    @Override
    public int getAvailableBeds(Long roomId) {
        Room room = getRoomById(roomId);
        return room.getCapacity() - room.getCurrentOccupancy();
    }

    @Override
    public boolean isRoomFull(Long roomId) {
        Room room = getRoomById(roomId);
        return room.getCurrentOccupancy() >= room.getCapacity();
    }
    
    /**
     * 更新宿舍楼的房间总数
     * @param buildingId 宿舍楼ID
     */
    private void updateBuildingTotalRooms(Long buildingId) {
        // 查找宿舍楼
        Building building = buildingRepository.findById(buildingId)
                .orElseThrow(() -> new RuntimeException("宿舍楼不存在，ID: " + buildingId));
        
        // 查询该宿舍楼的实际房间数量
        long actualRoomCount = roomRepository.countByBuilding_Id(buildingId);
        
        // 更新宿舍楼的房间总数
        building.setTotalRooms((int) actualRoomCount);
        buildingRepository.save(building);
        
        System.out.println("更新宿舍楼ID: " + buildingId + " 的房间总数为: " + actualRoomCount);
    }
}