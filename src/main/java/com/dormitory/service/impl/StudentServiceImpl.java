package com.dormitory.service.impl;

import com.dormitory.entity.Room;
import com.dormitory.entity.Student;
import com.dormitory.repository.RepairRepository;
import com.dormitory.repository.RoomRepository;
import com.dormitory.repository.StudentRepository;
import com.dormitory.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private RoomRepository roomRepository;
    
    @Autowired
    private RepairRepository repairRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public Student login(String studentId, String password) {
        Optional<Student> studentOptional = studentRepository.findByStudentIdAndStatus(studentId, 1);
        if (studentOptional.isPresent()) {
            Student student = studentOptional.get();
            // 直接比较明文密码，不再使用BCrypt加密验证
            if (password.equals(student.getPassword())) {
                return student;
            }
        }
        return null;
    }
    
    @Override
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }
    
    @Override
    public Page<Student> getStudents(Pageable pageable) {
        return studentRepository.findAll(pageable);
    }
    
    @Override
    public Student getStudentById(Long id) {
        return studentRepository.findById(id).orElse(null);
    }
    
    @Override
    public Student getStudentByStudentId(String studentId) {
        return studentRepository.findByStudentId(studentId).orElse(null);
    }
    
    @Override
    public Student createStudent(Student student) {
        // 检查学号是否已存在（只检查状态为1的学生）
        Optional<Student> existingStudent = studentRepository.findByStudentIdAndStatus(student.getStudentId(), 1);
        if (existingStudent.isPresent()) {
            throw new RuntimeException("学号已存在");
        }
        
        // 如果有房间ID，确保加载完整的房间对象并检查容量
        if (student.getRoom() != null && student.getRoom().getId() != null) {
            Room room = roomRepository.findById(student.getRoom().getId())
                    .orElseThrow(() -> new RuntimeException("房间不存在"));
            
            // 检查房间是否可用
            if (room.getStatus() != 1) {
                throw new RuntimeException("房间不可用");
            }
            
            // 检查房间是否已满
            if (room.isFull()) {
                throw new RuntimeException("房间已满");
            }
            
            // 设置学生房间
            student.setRoom(room);
            
            // 更新房间当前居住人数
            room.setCurrentOccupancy(room.getCurrentOccupancy() + 1);
            roomRepository.save(room);
        }
        
        // 直接保存明文密码
        student.setStatus(1);
        // 自动设置入住时间为当前日期
        student.setCheckInDate(LocalDate.now());
        return studentRepository.save(student);
    }
    
    @Override
    public Student updateStudent(Long id, Student student) {
        Student existingStudent = getStudentById(id);
        if (existingStudent == null) {
            throw new RuntimeException("学生不存在");
        }
        
        // 检查学号是否已被其他学生使用
        if (!existingStudent.getStudentId().equals(student.getStudentId()) && 
            studentRepository.existsByStudentIdAndIdNot(student.getStudentId(), id)) {
            throw new RuntimeException("学号已被其他学生使用");
        }
        
        // 保存基本信息
        existingStudent.setStudentId(student.getStudentId());
        existingStudent.setName(student.getName());
        existingStudent.setGender(student.getGender());
        existingStudent.setPhone(student.getPhone());
        existingStudent.setEmail(student.getEmail());
        existingStudent.setClassName(student.getClassName());
        existingStudent.setMajor(student.getMajor());
        existingStudent.setStatus(student.getStatus());
        
        // 如果提供了新密码，直接保存明文密码
        if (student.getPassword() != null && !student.getPassword().isEmpty()) {
            existingStudent.setPassword(student.getPassword());
        }
        
        // 处理房间信息更新 - 这是修复房间号显示不一致的关键部分
        if (student.getRoom() != null && student.getRoom().getId() != null) {
            // 获取新房间
            Room newRoom = roomRepository.findById(student.getRoom().getId())
                    .orElseThrow(() -> new RuntimeException("房间不存在"));
            
            // 检查房间是否可用
            if (newRoom.getStatus() != 1) {
                throw new RuntimeException("房间不可用");
            }
            
            // 检查学生是否已有不同的房间
            if (existingStudent.getRoom() == null || !existingStudent.getRoom().getId().equals(newRoom.getId())) {
                // 1. 处理旧房间（如果有）
                if (existingStudent.getRoom() != null) {
                    Room oldRoom = existingStudent.getRoom();
                    // 减少旧房间的当前居住人数
                    if (oldRoom.getCurrentOccupancy() > 0) {
                        oldRoom.setCurrentOccupancy(oldRoom.getCurrentOccupancy() - 1);
                        roomRepository.save(oldRoom);
                    }
                }
                
                // 2. 检查新房间是否已满
                if (newRoom.isFull()) {
                    throw new RuntimeException("房间已满");
                }
                
                // 3. 设置新房间并更新床位信息
                existingStudent.setRoom(newRoom);
                // 更新新房间的当前居住人数
                newRoom.setCurrentOccupancy(newRoom.getCurrentOccupancy() + 1);
                roomRepository.save(newRoom);
                
                // 4. 更新入住日期为当前日期
                existingStudent.setCheckInDate(LocalDate.now());
            }
        } else if (student.getRoom() == null && existingStudent.getRoom() != null) {
            // 如果前端明确要求移除房间关联（退宿）
            Room oldRoom = existingStudent.getRoom();
            // 减少旧房间的当前居住人数
            if (oldRoom.getCurrentOccupancy() > 0) {
                oldRoom.setCurrentOccupancy(oldRoom.getCurrentOccupancy() - 1);
                roomRepository.save(oldRoom);
            }
            existingStudent.setRoom(null);
            existingStudent.setCheckInDate(null);
        }
        
        // 保存更新后的学生信息
        return studentRepository.save(existingStudent);
    }
    
    @Override
    public void deleteStudent(Long id) {
        Student student = getStudentById(id);
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }
        
        // 如果学生已分配宿舍，先退宿
        if (student.getRoom() != null) {
            checkOut(id);
        }
        
        // 软删除，设置状态为0
        student.setStatus(0);
        studentRepository.save(student);
    }
    
    @Override
    @Transactional
    public void deleteStudentPermanently(Long id) {
        System.out.println("=== 开始物理删除学生 ID: " + id + " ===");
        
        // 1. 先解除所有关联关系
        Student student = studentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("学生不存在，ID: " + id));
        
        System.out.println("找到学生: " + student.getName() + " (学号: " + student.getStudentId() + ")");
        
        // 2. 解除房间关联（如果有关联）
        if (student.getRoom() != null) {
            System.out.println("解除房间关联并更新床位...");
            Room room = student.getRoom();
            // 更新房间当前居住人数
            if (room.getCurrentOccupancy() > 0) {
                room.setCurrentOccupancy(room.getCurrentOccupancy() - 1);
                roomRepository.save(room);
            }
            student.setRoom(null);
            studentRepository.save(student);
        }
        
        // 3. 删除相关记录（如报修记录）
        System.out.println("删除相关报修记录...");
        repairRepository.deleteByStudentId(id);
        
        // 4. 物理删除学生记录
        System.out.println("从数据库删除学生记录...");
        studentRepository.delete(student);
        
        System.out.println("物理删除完成！");
    }
    
    @Override
    public Student assignRoom(Long studentId, Long roomId) {
        Student student = getStudentById(studentId);
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }
        
        Room room = roomRepository.findById(roomId).orElse(null);
        if (room == null) {
            throw new RuntimeException("房间不存在");
        }
        
        if (room.getStatus() != 1) {
            throw new RuntimeException("房间不可用");
        }
        
        if (room.isFull()) {
            throw new RuntimeException("房间已满");
        }
        
        // 检查学生是否已分配宿舍
        if (student.getRoom() != null) {
            throw new RuntimeException("学生已分配宿舍，请先办理退宿");
        }
        
        // 分配宿舍
        student.setRoom(room);
        // 自动同步当前日期作为入住日期
        LocalDate currentDate = LocalDate.now();
        student.setCheckInDate(currentDate);
        
        // 更新房间当前居住人数
        room.setCurrentOccupancy(room.getCurrentOccupancy() + 1);
        
        roomRepository.save(room);
        return studentRepository.save(student);
    }
    
    @Override
    public Student checkOut(Long studentId) {
        Student student = getStudentById(studentId);
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }
        
        if (student.getRoom() == null) {
            throw new RuntimeException("学生未分配宿舍");
        }
        
        Room room = student.getRoom();
        
        // 退宿
        student.setRoom(null);
        student.setCheckInDate(null);
        
        // 更新房间当前居住人数
        room.setCurrentOccupancy(room.getCurrentOccupancy() - 1);
        
        roomRepository.save(room);
        return studentRepository.save(student);
    }
    
    @Override
    public List<Student> searchStudents(String keyword) {
        return studentRepository.findByNameContaining(keyword);
    }
    
    @Override
    public List<Student> getStudentsByClass(String className) {
        return studentRepository.findByClassName(className);
    }
    
    @Override
    public List<Student> getStudentsByMajor(String major) {
        return studentRepository.findByMajor(major);
    }
    
    @Override
    public List<Student> getStudentsWithRoom() {
        return studentRepository.findStudentsWithRoom();
    }
    
    @Override
    public List<Student> getStudentsWithoutRoom() {
        return studentRepository.findStudentsWithoutRoom();
    }
    
    @Override
    public long countStudents() {
        return studentRepository.countByStatus(1);
    }
    
    @Override
    public List<Object[]> countStudentsByMajor() {
        return studentRepository.countByMajor();
    }
    
    @Override
    public boolean existsByStudentId(String studentId) {
        return studentRepository.existsByStudentId(studentId);
    }
    
    @Override
    public List<Student> getAllStudentsWithRoomAndBuilding() {
        return studentRepository.findAllWithRoomAndBuilding();
    }
    
    @Override
    public Page<Student> getStudentsWithRoomAndBuilding(Pageable pageable) {
        return studentRepository.findAllWithRoomAndBuilding(pageable);
    }
    
    @Override
    public Student getStudentByIdWithRoomAndBuilding(Long id) {
        return studentRepository.findByIdWithRoomAndBuilding(id)
                .orElseThrow(() -> new RuntimeException("学生不存在，ID: " + id));
    }
    
    @Override
    public Student getStudentByStudentIdWithRoomAndBuilding(String studentId) {
        return studentRepository.findByStudentIdWithRoomAndBuilding(studentId)
                .orElseThrow(() -> new RuntimeException("学生不存在，学号: " + studentId));
    }
    
    @Override
    public List<Student> searchStudentsWithRoomAndBuilding(String keyword) {
        return studentRepository.searchStudentsWithRoomAndBuilding(keyword);
    }
    
    @Override
    public Page<Student> searchStudentsWithRoomAndBuilding(String keyword, Pageable pageable) {
        return studentRepository.searchStudentsWithRoomAndBuilding(keyword, pageable);
    }
    
    @Override
    public List<Map<String, Object>> getGenderDistribution() {
        return studentRepository.countByGender();
    }
}