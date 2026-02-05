package com.dormitory.controller;

import com.dormitory.dto.RepairRequest;
import com.dormitory.entity.Repair;
import com.dormitory.entity.Room;
import com.dormitory.entity.Student;
import com.dormitory.exception.ResourceNotFoundException;
import com.dormitory.service.RepairService;
import com.dormitory.service.RoomService;
import com.dormitory.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/repairs")
public class RepairController {

    @Autowired
    private RepairService repairService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private RoomService roomService;

    @PostMapping
    public ResponseEntity<?> createRepair(@RequestBody RepairRequest repairRequest) {
        // 验证必填字段
        if (repairRequest.getStudentId() == null) {
            throw new IllegalArgumentException("学生ID不能为空");
        }
        if (repairRequest.getRoomId() == null) {
            throw new IllegalArgumentException("房间ID不能为空");
        }
        
        // 创建Repair实体对象
        Repair repair = new Repair();
        repair.setTitle(repairRequest.getTitle());
        repair.setDescription(repairRequest.getDescription());
        repair.setRepairType(repairRequest.getType());
        repair.setPriority(repairRequest.getPriority());
        // 注意：Repair实体类中没有contactPhone字段，根据实体类定义移除这一行
        
        // 设置默认状态为待处理
        repair.setStatus("PENDING");
        
        // 加载学生实体并处理不存在的情况
        Student student = studentService.getStudentById(repairRequest.getStudentId());
        if (student == null) {
            throw new ResourceNotFoundException("学生", "id", repairRequest.getStudentId());
        }
        repair.setStudent(student);
        
        // 加载房间实体并处理不存在的情况
        Room room = roomService.getRoomById(repairRequest.getRoomId());
        if (room == null) {
            throw new ResourceNotFoundException("房间", "id", repairRequest.getRoomId());
        }
        repair.setRoom(room);
        
        // 创建报修记录
        Repair createdRepair = repairService.saveRepair(repair);
        
        // 构建成功响应
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", createdRepair);
        response.put("message", "报修成功");
        
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateRepair(@PathVariable Long id, @RequestBody Repair repair) {
        Map<String, Object> result = new HashMap<>();
        try {
            repair.setId(id);
            Repair updated = repairService.updateRepair(repair);
            result.put("success", true);
            result.put("data", updated);
            result.put("message", "报修记录更新成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteRepair(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            repairService.deleteRepair(id);
            result.put("success", true);
            result.put("message", "报修记录删除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRepairs() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Repair> repairs = repairService.getAllRepairs();
            
            // 组装数据，添加学生姓名、宿舍楼和房间号等信息
            List<Map<String, Object>> formattedRepairs = new ArrayList<>();
            for (Repair repair : repairs) {
                Map<String, Object> repairMap = new HashMap<>();
                
                // 添加基本信息
                repairMap.put("id", repair.getId());
                repairMap.put("title", repair.getTitle());
                repairMap.put("description", repair.getDescription());
                repairMap.put("repairType", repair.getRepairType());
                repairMap.put("status", repair.getStatus());
                repairMap.put("priority", repair.getPriority());
                repairMap.put("createTime", repair.getCreateTime());
                repairMap.put("updateTime", repair.getUpdateTime());
                repairMap.put("reportedTime", repair.getReportedTime());
                
                // 添加处理人信息 - 优先使用processorName字段（如果存在）
                String processorName = "未分配";
                
                try {
                    // 尝试获取processorName字段（如果Repair类中有这个非持久化字段）
                    processorName = repair.getProcessorName();
                } catch (NoSuchMethodError e) {
                    // 如果没有此方法，继续使用原有的提取方式
                }
                
                // 如果processorName为空或不存在，则从processNotes中提取
                if (processorName == null || processorName.trim().isEmpty()) {
                    processorName = "未分配";
                    if (repair.getProcessNotes() != null) {
                        String[] lines = repair.getProcessNotes().split("\\n");
                        for (String line : lines) {
                            if (line.trim().startsWith("处理人: ")) {
                                processorName = line.trim().substring("处理人: ".length()).trim();
                                break;
                            }
                        }
                    }
                }
                
                // 为了兼容前端，设置processor字段为处理人名称
                repairMap.put("processor", processorName);
                repairMap.put("processedTime", repair.getProcessedTime());
                repairMap.put("processNotes", repair.getProcessNotes());
                
                // 添加学生信息
                if (repair.getStudent() != null) {
                    repairMap.put("studentName", repair.getStudent().getName());
                } else {
                    repairMap.put("studentName", "未知学生");
                }
                
                // 添加房间信息
                if (repair.getRoom() != null) {
                    // 安全获取楼栋名称，需要通过building对象获取
                    String buildingName = "未知楼栋";
                    if (repair.getRoom().getBuilding() != null) {
                        buildingName = repair.getRoom().getBuilding().getBuildingName();
                    }
                    repairMap.put("buildingName", buildingName);
                    repairMap.put("roomNumber", repair.getRoom().getRoomNumber());
                } else {
                    repairMap.put("buildingName", "未知楼栋");
                    repairMap.put("roomNumber", "未知房间");
                }
                
                formattedRepairs.add(repairMap);
            }
            
            result.put("success", true);
            result.put("data", formattedRepairs);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRepairById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Repair repair = repairService.getRepairById(id);
            // 从processNotes中提取处理人信息
            String processNotes = repair.getProcessNotes();
            String processorName = "未分配";
            if (processNotes != null) {
                String[] lines = processNotes.split("\\n");
                for (String line : lines) {
                    if (line.trim().startsWith("处理人: ")) {
                        processorName = line.trim().substring("处理人: ".length()).trim();
                        break;
                    }
                }
            }
            // 设置处理人姓名
            repair.setProcessorName(processorName);
            result.put("success", true);
            result.put("data", repair);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<Map<String, Object>> getRepairsByStudent(@PathVariable Long studentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Repair> repairs = repairService.getRepairsByStudentId(studentId);
            // 为每个报修记录处理处理人信息
            for (Repair repair : repairs) {
                String processNotes = repair.getProcessNotes();
                String processorName = "未分配";
                if (processNotes != null) {
                    String[] lines = processNotes.split("\\n");
                    for (String line : lines) {
                        if (line.trim().startsWith("处理人: ")) {
                            processorName = line.trim().substring("处理人: ".length()).trim();
                            break;
                        }
                    }
                }
                // 设置处理人姓名
                repair.setProcessorName(processorName);
            }
            result.put("success", true);
            result.put("data", repairs);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/pending")
    public ResponseEntity<Map<String, Object>> getPendingRepairs() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Repair> repairs = repairService.getPendingRepairs();
            result.put("success", true);
            result.put("data", repairs);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/pending/count")
    public ResponseEntity<Map<String, Object>> getPendingRepairCount() {
        Map<String, Object> result = new HashMap<>();
        try {
            long count = repairService.getPendingRepairCount();
            result.put("success", true);
            result.put("data", count);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PutMapping("/{id}/process")
    public ResponseEntity<Map<String, Object>> processRepair(@PathVariable Long id, @RequestBody Map<String, String> requestBody) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 获取处理人信息
            String processor = requestBody != null ? requestBody.get("handler") : null;
            Repair processed = repairService.processRepair(id, processor);
            
            // 创建返回的数据对象，确保包含processor字段
            Map<String, Object> repairMap = new HashMap<>();
            repairMap.put("id", processed.getId());
            repairMap.put("status", processed.getStatus());
            repairMap.put("processNotes", processed.getProcessNotes());
            
            // 提取处理人信息并放入processor字段
            String processorName = "未分配";
            String processNotes = processed.getProcessNotes();
            if (processNotes != null) {
                String[] lines = processNotes.split("\\n");
                for (String line : lines) {
                    if (line.startsWith("处理人: ")) {
                        processorName = line.substring(4).trim();
                        break;
                    }
                }
            }
            repairMap.put("processor", processorName);
            repairMap.put("processedTime", processed.getProcessedTime());
            
            result.put("success", true);
            result.put("data", repairMap);
            result.put("message", "报修记录处理成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<Map<String, Object>> completeRepair(@PathVariable Long id, @RequestBody Map<String, String> requestBody) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 获取处理备注信息
            String processNotes = requestBody != null ? requestBody.get("remark") : null;
            Repair completed = repairService.completeRepair(id, processNotes);
            
            // 创建返回的数据对象，确保包含处理人信息
            Map<String, Object> repairMap = new HashMap<>();
            repairMap.put("id", completed.getId());
            repairMap.put("status", completed.getStatus());
            repairMap.put("processNotes", completed.getProcessNotes());
            
            // 确保返回处理人信息
            String processorName = completed.getProcessorName();
            if (processorName == null || processorName.trim().isEmpty()) {
                // 如果处理人姓名字段为空，尝试从处理备注中提取
                String notes = completed.getProcessNotes();
                if (notes != null) {
                    String[] lines = notes.split("\\n");
                    for (String line : lines) {
                        if (line.startsWith("处理人: ")) {
                            processorName = line.substring(5).trim(); // "处理人: " 长度为5
                            break;
                        }
                    }
                }
                processorName = processorName != null ? processorName : "未分配";
            }
            
            // 设置处理人字段
            repairMap.put("processor", processorName);
            repairMap.put("processorName", processorName);
            
            result.put("success", true);
            result.put("data", repairMap);
            result.put("message", "报修记录完成成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchRepairs(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Repair> repairs = repairService.searchRepairs(keyword);
            result.put("success", true);
            result.put("data", repairs);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}