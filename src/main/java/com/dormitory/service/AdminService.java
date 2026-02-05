package com.dormitory.service;

import com.dormitory.entity.Admin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AdminService {
    
    // 管理员登录
    Admin login(String username, String password);
    
    // 获取所有管理员
    List<Admin> getAllAdmins();
    
    // 分页获取管理员
    Page<Admin> getAdmins(Pageable pageable);
    
    // 根据ID获取管理员
    Admin getAdminById(Long id);
    
    // 根据用户名获取管理员
    Admin getAdminByUsername(String username);
    
    // 创建管理员
    Admin createAdmin(Admin admin);
    
    // 更新管理员
    Admin updateAdmin(Long id, Admin admin);
    
    // 删除管理员
    void deleteAdmin(Long id);
    
    // 修改密码
    void changePassword(Long id, String oldPassword, String newPassword);
    
    // 重置密码
    void resetPassword(Long id, String newPassword);
    
    // 搜索管理员
    List<Admin> searchAdmins(String keyword);
    
    // 统计管理员数量
    long countAdmins();
    
    // 检查用户名是否存在
    boolean existsByUsername(String username);
}