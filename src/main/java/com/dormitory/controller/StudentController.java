package com.dormitory.controller;

import com.dormitory.entity.Student;
import com.dormitory.service.StudentService;
import com.dormitory.config.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    // 学生登录
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        String studentId = loginRequest.get("studentId");
        String password = loginRequest.get("password");
        
        Student student = studentService.login(studentId, password);
        if (student != null) {
            // 生成JWT token
            String token = jwtUtil.generateToken(studentId);
            
            // 创建简化的学生信息，避免循环引用
            Map<String, Object> studentInfo = new HashMap<>();
            studentInfo.put("id", student.getId());
            studentInfo.put("studentId", student.getStudentId());
            studentInfo.put("name", student.getName());
            studentInfo.put("gender", student.getGender());
            studentInfo.put("phone", student.getPhone());
            studentInfo.put("email", student.getEmail());
            studentInfo.put("className", student.getClassName());
            studentInfo.put("major", student.getMajor());
            studentInfo.put("status", student.getStatus());
            
            // 只返回房间基本信息，避免循环引用
            if (student.getRoom() != null) {
                Map<String, Object> roomInfo = new HashMap<>();
                roomInfo.put("id", student.getRoom().getId());
                roomInfo.put("roomNumber", student.getRoom().getRoomNumber());
                if (student.getRoom().getBuilding() != null) {
                    roomInfo.put("buildingName", student.getRoom().getBuilding().getBuildingName());
                }
                studentInfo.put("room", roomInfo);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("token", token);
            response.put("student", studentInfo);
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "学号或密码错误");
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 获取所有学生
    @GetMapping
    public ResponseEntity<?> getAllStudents() {
        try {
            System.out.println("=== 开始获取学生数据 ===");
            List<Student> students = studentService.getAllStudents();
            System.out.println("查询到 " + students.size() + " 条数据");
            
            // 测试返回简单数据
            if (students.isEmpty()) {
                System.out.println("数据库为空，返回空数组");
                return ResponseEntity.ok(Collections.emptyList());
            }
            
            // 检查第一条数据
            if (!students.isEmpty()) {
                Student first = students.get(0);
                System.out.println("第一条数据: " + first.getStudentId() + " - " + first.getName());
            }
            
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            System.err.println("获取学生数据异常: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("服务器内部错误: " + e.getMessage());
        }
    }
    
    // 分页获取学生
    @GetMapping("/page")
    public ResponseEntity<Map<String, Object>> getStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Student> studentPage = studentService.getStudentsWithRoomAndBuilding(pageable);
        
        // 不再进行格式化，直接返回Student对象
        // Student对象应该包含room和building信息
        Map<String, Object> response = new HashMap<>();
        response.put("content", studentPage.getContent()); // 直接返回Student对象
        response.put("totalElements", studentPage.getTotalElements());
        response.put("totalPages", studentPage.getTotalPages());
        response.put("number", studentPage.getNumber());
        response.put("size", studentPage.getSize());
        
        return ResponseEntity.ok(response);
    }
    
    // 格式化学生响应数据
    private Map<String, Object> formatStudentResponse(Student student) {
        Map<String, Object> formattedStudent = new HashMap<>();
        formattedStudent.put("id", student.getId());
        formattedStudent.put("studentId", student.getStudentId());
        formattedStudent.put("name", student.getName());
        formattedStudent.put("gender", student.getGender());
        formattedStudent.put("phone", student.getPhone());
        formattedStudent.put("email", student.getEmail());
        formattedStudent.put("className", student.getClassName());
        formattedStudent.put("major", student.getMajor());
        
        // 状态转换：后端Integer转为前端字符串
        if (student.getStatus() != null) {
            formattedStudent.put("status", student.getStatus() == 1 ? "IN_SCHOOL" : "LEFT_SCHOOL");
        } else {
            formattedStudent.put("status", "IN_SCHOOL");
        }
        
        // 入住日期
        formattedStudent.put("checkInDate", student.getCheckInDate());
        
        // 扁平化处理宿舍信息
        if (student.getRoom() != null) {
            formattedStudent.put("roomNumber", student.getRoom().getRoomNumber());
            if (student.getRoom().getBuilding() != null) {
                formattedStudent.put("buildingName", student.getRoom().getBuilding().getBuildingName());
            }
        } else {
            formattedStudent.put("roomNumber", "");
            formattedStudent.put("buildingName", "");
        }
        
        return formattedStudent;
    }
    
    // 根据ID获取学生
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getStudentById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Student student = studentService.getStudentByIdWithRoomAndBuilding(id);
            result.put("success", true);
            result.put("data", formatStudentResponse(student));
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
    
    // 根据学号获取学生
    @GetMapping("/student-id/{studentId}")
    public ResponseEntity<Student> getStudentByStudentId(@PathVariable String studentId) {
        Student student = studentService.getStudentByStudentId(studentId);
        if (student != null) {
            return ResponseEntity.ok(student);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    // 创建学生
    @PostMapping
    public ResponseEntity<Map<String, Object>> createStudent(@RequestBody Student student) {
        try {
            Student createdStudent = studentService.createStudent(student);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "创建成功");
            response.put("student", createdStudent);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 更新学生
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateStudent(@PathVariable Long id, @RequestBody Student student) {
        try {
            Student updatedStudent = studentService.updateStudent(id, student);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "更新成功");
            response.put("student", updatedStudent);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 删除学生 - 修改为物理删除
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteStudent(@PathVariable Long id) {
        try {
            // 使用物理删除
            studentService.deleteStudentPermanently(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "删除成功，数据已从数据库移除");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 分配宿舍
    @PostMapping("/{studentId}/assign-room/{roomId}")
    public ResponseEntity<Map<String, Object>> assignRoom(
            @PathVariable Long studentId,
            @PathVariable Long roomId) {
        try {
            Student student = studentService.assignRoom(studentId, roomId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "分配宿舍成功");
            response.put("student", student);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 退宿
    @PostMapping("/{studentId}/check-out")
    public ResponseEntity<Map<String, Object>> checkOut(@PathVariable Long studentId) {
        try {
            Student student = studentService.checkOut(studentId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "退宿成功");
            response.put("student", student);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 搜索学生
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchStudents(
        @RequestParam String keyword,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Student> studentPage = studentService.searchStudentsWithRoomAndBuilding(keyword, pageable);
        
        // 转换为前端需要的数据格式
        List<Map<String, Object>> formattedStudents = new ArrayList<>();
        for (Student student : studentPage.getContent()) {
            Map<String, Object> formattedStudent = formatStudentResponse(student);
            formattedStudents.add(formattedStudent);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("content", formattedStudents);
        response.put("totalElements", studentPage.getTotalElements());
        response.put("totalPages", studentPage.getTotalPages());
        response.put("number", studentPage.getNumber());
        response.put("size", studentPage.getSize());
        
        return ResponseEntity.ok(response);
    }
    
    // 根据班级搜索学生
    @GetMapping("/class/{className}")
    public ResponseEntity<List<Student>> getStudentsByClass(@PathVariable String className) {
        List<Student> students = studentService.getStudentsByClass(className);
        return ResponseEntity.ok(students);
    }
    
    // 根据专业搜索学生
    @GetMapping("/major/{major}")
    public ResponseEntity<List<Student>> getStudentsByMajor(@PathVariable String major) {
        List<Student> students = studentService.getStudentsByMajor(major);
        return ResponseEntity.ok(students);
    }
    
    // 获取已分配宿舍的学生
    @GetMapping("/with-room")
    public ResponseEntity<List<Student>> getStudentsWithRoom() {
        List<Student> students = studentService.getStudentsWithRoom();
        return ResponseEntity.ok(students);
    }
    
    // 获取未分配宿舍的学生
    @GetMapping("/without-room")
    public ResponseEntity<List<Student>> getStudentsWithoutRoom() {
        List<Student> students = studentService.getStudentsWithoutRoom();
        return ResponseEntity.ok(students);
    }
    
    // 统计学生数量
    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> countStudents() {
        long count = studentService.countStudents();
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
    
    // 统计各专业学生数量
    @GetMapping("/count-by-major")
    public ResponseEntity<List<Object[]>> countStudentsByMajor() {
        List<Object[]> counts = studentService.countStudentsByMajor();
        return ResponseEntity.ok(counts);
    }
    
    // 检查学号是否存在
    @GetMapping("/exists/{studentId}")
    public ResponseEntity<Map<String, Boolean>> existsByStudentId(@PathVariable String studentId) {
        boolean exists = studentService.existsByStudentId(studentId);
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        return ResponseEntity.ok(response);
    }
    
    // 测试接口
    @GetMapping("/test") 
    public ResponseEntity<Map<String, Object>> test() { 
        Map<String, Object> response = new HashMap<>(); 
        response.put("status", "success"); 
        response.put("message", "API is working"); 
        response.put("timestamp", new Date()); 
        return ResponseEntity.ok(response); 
    }
}