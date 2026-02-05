package com.dormitory.service.impl;

import com.dormitory.entity.Repair;
import com.dormitory.repository.RepairRepository;
import com.dormitory.service.RepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RepairServiceImpl implements RepairService {

    @Autowired
    private RepairRepository repairRepository;

    @Override
    public Repair saveRepair(Repair repair) {
        // 设置默认状态为待处理
        if (repair.getStatus() == null) {
            repair.setStatus("PENDING"); // PENDING: 待处理
        }
        
        // 设置创建时间
        if (repair.getCreateTime() == null) {
            repair.setCreateTime(LocalDateTime.now());
        }
        
        return repairRepository.save(repair);
    }

    @Override
    public Repair updateRepair(Repair repair) {
        // 检查报修记录是否存在
        Repair existingRepair = repairRepository.findById(repair.getId())
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));
        
        // 更新字段
        existingRepair.setTitle(repair.getTitle());
        existingRepair.setDescription(repair.getDescription());
        existingRepair.setPriority(repair.getPriority());
        existingRepair.setStatus(repair.getStatus());
        existingRepair.setProcessor(repair.getProcessor());
        existingRepair.setProcessedTime(repair.getProcessedTime());
        existingRepair.setProcessNotes(repair.getProcessNotes());
        
        return repairRepository.save(existingRepair);
    }

    @Override
    public void deleteRepair(Long id) {
        // 检查报修记录是否存在
        if (!repairRepository.existsById(id)) {
            throw new RuntimeException("报修记录不存在");
        }
        
        repairRepository.deleteById(id);
    }

    @Override
    public Repair getRepairById(Long id) {
        return repairRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));
    }

    @Override
    public List<Repair> getAllRepairs() {
        return repairRepository.findAll();
    }

    @Override
    public List<Repair> getRepairsByStudentId(Long studentId) {
        return repairRepository.findByStudentId(studentId);
    }

    @Override
    public List<Repair> getPendingRepairs() {
        return repairRepository.findByStatus("PENDING"); // PENDING: 待处理
    }

    @Override
    public long getPendingRepairCount() {
        return repairRepository.countByStatus("PENDING"); // PENDING: 待处理
    }

    @Override
    public Repair processRepair(Long id, String processor) {
        Repair repair = getRepairById(id);
        
        // 只有待处理的报修记录才能开始处理
        if (!"PENDING".equals(repair.getStatus())) {
            throw new RuntimeException("只有待处理的报修记录才能开始处理");
        }
        
        repair.setStatus("PROCESSING"); // PROCESSING: 处理中
        
        // 确保处理人不为空
        if (processor == null || processor.trim().isEmpty()) {
            processor = "管理员";
        }
        
        // 设置处理人姓名字段
        repair.setProcessorName(processor);
        
        // 确保处理人信息正确保存到processNotes字段
        String currentNotes = repair.getProcessNotes();
        String newNotes = "处理人: " + processor.trim();
        
        // 如果已有备注内容，且不包含处理人信息，则添加到新内容后面
        if (currentNotes != null && !currentNotes.trim().isEmpty()) {
            // 检查现有备注是否已经包含处理人信息行
            boolean hasProcessorLine = false;
            String[] lines = currentNotes.split("\\n");
            for (String line : lines) {
                if (line.trim().startsWith("处理人: ")) {
                    hasProcessorLine = true;
                    break;
                }
            }
            
            // 如果没有处理人信息行，则添加现有备注内容
            if (!hasProcessorLine) {
                newNotes += "\n" + currentNotes;
            }
        }
        repair.setProcessNotes(newNotes);
        repair.setProcessedTime(LocalDateTime.now());
        
        return repairRepository.save(repair);
    }

    @Override
    public Repair completeRepair(Long id, String processNotes) {
        Repair repair = getRepairById(id);
        
        // 检查是否已完成
        if ("COMPLETED".equals(repair.getStatus())) {
            throw new RuntimeException("报修记录已完成");
        }
        
        // 保存原始处理人信息
        String originalProcessorName = repair.getProcessorName();
        String processorFromNotes = null;
        
        // 如果处理人姓名字段为空，尝试从处理备注中提取
        if (originalProcessorName == null || originalProcessorName.trim().isEmpty()) {
            String currentNotes = repair.getProcessNotes();
            if (currentNotes != null) {
                String[] lines = currentNotes.split("\\n");
                for (String line : lines) {
                    if (line.trim().startsWith("处理人: ")) {
                        processorFromNotes = line.trim().substring(5).trim(); // "处理人: " 长度为5
                        break;
                    }
                }
            }
        }
        
        repair.setStatus("COMPLETED"); // COMPLETED: 已完成
        
        // 构建新的处理备注，确保包含处理人信息
        StringBuilder newNotesBuilder = new StringBuilder();
        
        // 添加处理人信息（优先使用原始处理人姓名，其次使用从备注中提取的）
        String finalProcessorName = originalProcessorName != null && !originalProcessorName.trim().isEmpty() 
            ? originalProcessorName 
            : (processorFromNotes != null ? processorFromNotes : "管理员");
        
        newNotesBuilder.append("处理人: " + finalProcessorName);
        
        // 如果有新的处理备注信息，添加到处理人信息后面
        if (processNotes != null && !processNotes.trim().isEmpty()) {
            // 检查新备注是否已包含处理人信息
            boolean newNotesHasProcessor = false;
            String[] newNotesLines = processNotes.split("\\n");
            for (String line : newNotesLines) {
                if (line.trim().startsWith("处理人: ")) {
                    newNotesHasProcessor = true;
                    break;
                }
            }
            
            // 如果新备注不包含处理人信息，添加换行和新备注内容
            if (!newNotesHasProcessor) {
                newNotesBuilder.append("\n" + processNotes);
            } else {
                // 如果新备注已包含处理人信息，直接使用新备注
                repair.setProcessNotes(processNotes);
            }
        }
        
        // 如果上面的else分支没有执行，设置构建好的新备注
        if (repair.getProcessNotes() == null || !repair.getProcessNotes().startsWith("处理人: ")) {
            repair.setProcessNotes(newNotesBuilder.toString());
        }
        
        // 确保处理人姓名字段不为空
        repair.setProcessorName(finalProcessorName);
        
        repair.setProcessedTime(LocalDateTime.now());
        
        return repairRepository.save(repair);
    }

    @Override
    public List<Repair> searchRepairs(String keyword) {
        return repairRepository.findByTitleContainingOrDescriptionContaining(keyword, keyword);
    }

    @Override
    public List<Repair> getRepairsByStatus(String status) {
        return repairRepository.findByStatus(status);
    }

    @Override
    public List<Repair> getRecentRepairs(int limit) {
        return repairRepository.findTopNByOrderByCreateTimeDesc(limit);
    }
}