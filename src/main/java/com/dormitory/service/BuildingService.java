package com.dormitory.service;

import com.dormitory.entity.Building;

import java.util.List;

public interface BuildingService {
    
    /**
     * 保存宿舍楼
     */
    Building saveBuilding(Building building);
    
    /**
     * 更新宿舍楼
     */
    Building updateBuilding(Building building);
    
    /**
     * 删除宿舍楼
     */
    void deleteBuilding(Long id);
    
    /**
     * 根据ID获取宿舍楼
     */
    Building getBuildingById(Long id);
    
    /**
     * 获取所有宿舍楼
     */
    List<Building> getAllBuildings();
    
    /**
     * 获取宿舍楼数量
     */
    long getBuildingCount();
    
    /**
     * 搜索宿舍楼
     */
    List<Building> searchBuildings(String keyword);
    
    /**
     * 根据名称获取宿舍楼
     */
    Building getBuildingByName(String name);
    
    /**
     * 根据类型获取宿舍楼
     */
    List<Building> getBuildingsByType(String type);
    
    /**
     * 获取启用的宿舍楼
     */
    List<Building> getActiveBuildings();
}