package com.dormitory.repository;

import com.dormitory.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
    
    // 根据用户名查找管理员
    Optional<Admin> findByUsername(String username);
    
    // 根据用户名和状态查找管理员
    Optional<Admin> findByUsernameAndStatus(String username, Integer status);
    
    // 根据真实姓名模糊查询
    List<Admin> findByRealNameContaining(String realName);
    
    // 根据角色查找管理员
    List<Admin> findByRole(String role);
    
    // 根据状态查找管理员
    List<Admin> findByStatus(Integer status);
    
    // 统计管理员数量
    @Query("SELECT COUNT(a) FROM Admin a WHERE a.status = :status")
    Long countByStatus(@Param("status") Integer status);
    
    // 检查用户名是否存在
    boolean existsByUsername(String username);
    
    // 检查用户名是否存在（排除指定ID）
    boolean existsByUsernameAndIdNot(String username, Long id);
}