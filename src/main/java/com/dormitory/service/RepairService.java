package com.dormitory.service;

import com.dormitory.entity.Repair;

import java.util.List;

public interface RepairService {
    
    /**
     * 保存报修记录
     */
    Repair saveRepair(Repair repair);
    
    /**
     * 更新报修记录
     */
    Repair updateRepair(Repair repair);
    
    /**
     * 删除报修记录
     */
    void deleteRepair(Long id);
    
    /**
     * 根据ID获取报修记录
     */
    Repair getRepairById(Long id);
    
    /**
     * 获取所有报修记录
     */
    List<Repair> getAllRepairs();
    
    /**
     * 根据学生ID获取报修记录
     */
    List<Repair> getRepairsByStudentId(Long studentId);
    
    /**
     * 获取待处理的报修记录
     */
    List<Repair> getPendingRepairs();
    
    /**
     * 获取待处理报修记录数量
     */
    long getPendingRepairCount();
    
    /**
     * 处理报修记录
     */
    Repair processRepair(Long id, String processor);
    
    /**
     * 完成报修记录
     */
    Repair completeRepair(Long id, String processNotes);
    
    /**
     * 搜索报修记录
     */
    List<Repair> searchRepairs(String keyword);
    
    /**
     * 根据状态获取报修记录
     */
    List<Repair> getRepairsByStatus(String status);
    
    /**
     * 获取最近报修记录
     */
    List<Repair> getRecentRepairs(int limit);
}