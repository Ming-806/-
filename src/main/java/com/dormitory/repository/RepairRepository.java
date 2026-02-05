package com.dormitory.repository;

import com.dormitory.entity.Repair;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface RepairRepository extends JpaRepository<Repair, Long> {
    
    /**
     * 根据学生ID查找报修记录
     */
    List<Repair> findByStudentId(Long studentId);
    
    /**
     * 根据状态查找报修记录
     */
    List<Repair> findByStatus(String status);
    
    /**
     * 根据标题或描述搜索报修记录
     */
    List<Repair> findByTitleContainingOrDescriptionContaining(String title, String description);
    
    /**
     * 统计特定状态的报修记录数量
     */
    long countByStatus(String status);
    
    /**
     * 获取最近N条报修记录
     */
    @Query("SELECT r FROM Repair r ORDER BY r.createTime DESC LIMIT :limit")
    List<Repair> findTopNByOrderByCreateTimeDesc(@Param("limit") int limit);
    
    /**
     * 根据优先级查找报修记录
     */
    List<Repair> findByPriority(String priority);
    
    /**
     * 根据处理人查找报修记录
     */
    List<Repair> findByProcessorId(Long processorId);
    
    /**
     * 根据学生ID删除报修记录
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM Repair r WHERE r.student.id = :studentId")
    void deleteByStudentId(@Param("studentId") Long studentId);
}