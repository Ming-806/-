package com.dormitory.service.impl;

import com.dormitory.entity.Admin;
import com.dormitory.repository.AdminRepository;
import com.dormitory.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public Admin login(String username, String password) {
        Optional<Admin> adminOptional = adminRepository.findByUsernameAndStatus(username, 1);
        if (adminOptional.isPresent()) {
            Admin admin = adminOptional.get();
            // 直接比较明文密码，不再使用BCrypt加密验证
            if (password.equals(admin.getPassword())) {
                return admin;
            }
        }
        return null;
    }
    
    @Override
    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }
    
    @Override
    public Page<Admin> getAdmins(Pageable pageable) {
        return adminRepository.findAll(pageable);
    }
    
    @Override
    public Admin getAdminById(Long id) {
        return adminRepository.findById(id).orElse(null);
    }
    
    @Override
    public Admin getAdminByUsername(String username) {
        return adminRepository.findByUsername(username).orElse(null);
    }
    
    @Override
    public Admin createAdmin(Admin admin) {
        // 检查用户名是否已存在
        if (adminRepository.existsByUsername(admin.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 直接保存明文密码，不再加密
        admin.setCreateTime(LocalDateTime.now());
        admin.setUpdateTime(LocalDateTime.now());
        
        return adminRepository.save(admin);
    }
    
    @Override
    public Admin updateAdmin(Long id, Admin admin) {
        Admin existingAdmin = getAdminById(id);
        if (existingAdmin == null) {
            throw new RuntimeException("管理员不存在");
        }
        
        // 检查用户名是否已被其他管理员使用
        if (!existingAdmin.getUsername().equals(admin.getUsername()) && 
            adminRepository.existsByUsernameAndIdNot(admin.getUsername(), id)) {
            throw new RuntimeException("用户名已被其他管理员使用");
        }
        
        existingAdmin.setUsername(admin.getUsername());
        existingAdmin.setRealName(admin.getRealName());
        existingAdmin.setPhone(admin.getPhone());
        existingAdmin.setEmail(admin.getEmail());
        existingAdmin.setRole(admin.getRole());
        existingAdmin.setStatus(admin.getStatus());
        existingAdmin.setUpdateTime(LocalDateTime.now());
        
        return adminRepository.save(existingAdmin);
    }
    
    @Override
    public void deleteAdmin(Long id) {
        Admin admin = getAdminById(id);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        
        // 软删除，设置状态为0
        admin.setStatus(0);
        admin.setUpdateTime(LocalDateTime.now());
        adminRepository.save(admin);
    }
    
    @Override
    public void changePassword(Long id, String oldPassword, String newPassword) {
        Admin admin = getAdminById(id);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        
        // 直接比较明文密码
        if (!oldPassword.equals(admin.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        
        // 直接保存明文密码
        admin.setPassword(newPassword);
        admin.setUpdateTime(LocalDateTime.now());
        adminRepository.save(admin);
    }
    
    @Override
    public void resetPassword(Long id, String newPassword) {
        Admin admin = getAdminById(id);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        
        // 直接保存明文密码
        admin.setPassword(newPassword);
        admin.setUpdateTime(LocalDateTime.now());
        adminRepository.save(admin);
    }
    
    @Override
    public List<Admin> searchAdmins(String keyword) {
        return adminRepository.findByRealNameContaining(keyword);
    }
    
    @Override
    public long countAdmins() {
        return adminRepository.countByStatus(1);
    }
    
    @Override
    public boolean existsByUsername(String username) {
        return adminRepository.existsByUsername(username);
    }
}