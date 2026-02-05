package com.dormitory.service;

import com.dormitory.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Map;

public interface StudentService {
    
    // 学生登录
    Student login(String studentId, String password);
    
    // 获取所有学生
    List<Student> getAllStudents();
    
    // 分页获取学生
    Page<Student> getStudents(Pageable pageable);
    
    // 根据ID获取学生
    Student getStudentById(Long id);
    
    // 根据学号获取学生
    Student getStudentByStudentId(String studentId);
    
    // 创建学生
    Student createStudent(Student student);
    
    // 更新学生
    Student updateStudent(Long id, Student student);
    
    // 删除学生（软删除）
    void deleteStudent(Long id);
    
    // 物理删除学生
    void deleteStudentPermanently(Long id);
    
    // 分配宿舍
    Student assignRoom(Long studentId, Long roomId);
    
    // 退宿
    Student checkOut(Long studentId);
    
    // 搜索学生
    List<Student> searchStudents(String keyword);
    
    // 根据班级搜索学生
    List<Student> getStudentsByClass(String className);
    
    // 根据专业搜索学生
    List<Student> getStudentsByMajor(String major);
    
    // 获取已分配宿舍的学生
    List<Student> getStudentsWithRoom();
    
    // 获取未分配宿舍的学生
    List<Student> getStudentsWithoutRoom();
    
    // 统计学生数量
    long countStudents();
    
    // 统计各专业学生数量
    List<Object[]> countStudentsByMajor();
    
    // 检查学号是否存在
    boolean existsByStudentId(String studentId);
    
    // 获取学生性别分布统计
    List<Map<String, Object>> getGenderDistribution();

    List<Student> getAllStudentsWithRoomAndBuilding();
    Page<Student> getStudentsWithRoomAndBuilding(Pageable pageable);
    Student getStudentByIdWithRoomAndBuilding(Long id);
    Student getStudentByStudentIdWithRoomAndBuilding(String studentId);
    List<Student> searchStudentsWithRoomAndBuilding(String keyword);
    Page<Student> searchStudentsWithRoomAndBuilding(String keyword, Pageable pageable);
}