package com.dormitory.config;

import com.dormitory.entity.Admin;
import com.dormitory.entity.Student;
import com.dormitory.repository.AdminRepository;
import com.dormitory.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 首先尝试查找管理员
        Optional<Admin> adminOptional = adminRepository.findByUsernameAndStatus(username, 1);
        if (adminOptional.isPresent()) {
            Admin admin = adminOptional.get();
            return User.builder()
                    .username(admin.getUsername())
                    .password(admin.getPassword())
                    .roles("ADMIN")
                    .build();
        }

        // 如果管理员不存在，尝试查找学生
        Optional<Student> studentOptional = studentRepository.findByStudentIdAndStatus(username, 1);
        if (studentOptional.isPresent()) {
            Student student = studentOptional.get();
            return User.builder()
                    .username(student.getStudentId())
                    .password(student.getPassword())
                    .roles("STUDENT")
                    .build();
        }

        throw new UsernameNotFoundException("用户不存在: " + username);
    }
}