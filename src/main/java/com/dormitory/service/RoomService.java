package com.dormitory.service;

import com.dormitory.entity.Room;

import java.util.List;

public interface RoomService {
    
    /**
     * 保存房间
     */
    Room saveRoom(Room room);
    
    /**
     * 更新房间
     */
    Room updateRoom(Room room);
    
    /**
     * 删除房间
     */
    void deleteRoom(Long id);
    
    /**
     * 根据ID获取房间
     */
    Room getRoomById(Long id);
    
    /**
     * 获取所有房间
     */
    List<Room> getAllRooms();
    
    /**
     * 获取房间数量
     */
    long getRoomCount();
    
    /**
     * 根据宿舍楼ID获取房间
     */
    List<Room> getRoomsByBuildingId(Long buildingId);
    
    /**
     * 获取可用房间
     */
    List<Room> getAvailableRooms();
    
    /**
     * 搜索房间
     */
    List<Room> searchRooms(String keyword);
    
    /**
     * 根据楼层获取房间
     */
    List<Room> getRoomsByFloor(Integer floor);
    
    /**
     * 根据类型获取房间
     */
    List<Room> getRoomsByType(String type);
    
    /**
     * 获取房间的可用床位数
     */
    int getAvailableBeds(Long roomId);
    
    /**
     * 检查房间是否已满
     */
    boolean isRoomFull(Long roomId);
}