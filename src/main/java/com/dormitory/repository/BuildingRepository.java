package com.dormitory.repository;

import com.dormitory.entity.Building;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BuildingRepository extends JpaRepository<Building, Long> {
    
    // 根据宿舍楼名称查找
    Optional<Building> findByBuildingName(String buildingName);
    
    // 根据宿舍楼类型查找
    List<Building> findByBuildingType(String buildingType);
    
    // 根据状态查找宿舍楼
    List<Building> findByStatus(Integer status);
    
    // 根据宿舍楼名称模糊查询
    List<Building> findByBuildingNameContaining(String buildingName);
    
    // 统计宿舍楼数量
    @Query("SELECT COUNT(b) FROM Building b WHERE b.status = :status")
    Long countByStatus(@Param("status") Integer status);
    
    // 统计各类型宿舍楼数量
    @Query("SELECT b.buildingType, COUNT(b) FROM Building b WHERE b.status = 1 GROUP BY b.buildingType")
    List<Object[]> countByBuildingType();
    
    // 检查宿舍楼名称是否存在
    boolean existsByBuildingName(String buildingName);
    
    // 检查宿舍楼名称是否存在（排除指定ID）
    boolean existsByBuildingNameAndIdNot(String buildingName, Long id);
}