package com.dormitory.repository;

import com.dormitory.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    
    // 根据宿舍楼ID查找房间
    List<Room> findByBuilding_Id(Long buildingId);
    
    // 根据宿舍楼ID和状态查找房间
    List<Room> findByBuilding_IdAndStatus(Long buildingId, Integer status);
    
    // 根据状态查找房间
    List<Room> findByStatus(Integer status);
    
    // 查找有空位的房间
    @Query("SELECT r FROM Room r WHERE r.currentOccupancy < r.capacity AND r.status = 1")
    List<Room> findAvailableRooms();
    
    // 根据宿舍楼ID和房间号查找房间
    Optional<Room> findByBuilding_IdAndRoomNumber(Long buildingId, String roomNumber);
    
    // 统计房间数量
    @Query("SELECT COUNT(r) FROM Room r WHERE r.status = :status")
    Long countByStatus(@Param("status") Integer status);
    
    // 统计宿舍楼内的房间数量
    @Query("SELECT COUNT(r) FROM Room r WHERE r.building.id = :buildingId AND r.status = :status")
    Long countByBuildingIdAndStatus(@Param("buildingId") Long buildingId, @Param("status") Integer status);
    
    // 统计各楼层的房间数量
    @Query("SELECT r.floor, COUNT(r) FROM Room r WHERE r.building.id = :buildingId AND r.status = 1 GROUP BY r.floor")
    List<Object[]> countRoomsByFloor(@Param("buildingId") Long buildingId);
    
    // 统计空床位数量
    @Query("SELECT SUM(r.capacity - r.currentOccupancy) FROM Room r WHERE r.status = 1")
    Long countAvailableBeds();
    
    // 检查房间号是否存在
    boolean existsByBuilding_IdAndRoomNumber(Long buildingId, String roomNumber);
    
    // 检查房间号是否存在（排除指定ID）
    boolean existsByBuilding_IdAndRoomNumberAndIdNot(Long buildingId, String roomNumber, Long id);
    
    // 根据房间号模糊查询
    List<Room> findByRoomNumberContaining(String roomNumber);
    
    // 根据楼层查询房间
    List<Room> findByFloor(Integer floor);
    
    // 根据房间类型查询房间
    List<Room> findByRoomType(String roomType);
    
    // 统计指定宿舍楼的房间数量
    long countByBuilding_Id(Long buildingId);
    
    // 统计指定宿舍楼中状态为指定值的房间数量
    long countByBuilding_IdAndStatus(Long buildingId, Integer status);
    
    // 统计指定宿舍楼中当前入住人数大于0的房间数量
    long countByBuilding_IdAndCurrentOccupancyGreaterThan(Long buildingId, Integer currentOccupancy);
}