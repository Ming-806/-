package com.dormitory.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "repair")
public class Repair {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "学生不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    @JsonIgnore  // 防止循环引用
    private Student student;
    
    @NotNull(message = "房间不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    @JsonIgnore  // 防止循环引用
    private Room room;
    
    @NotBlank(message = "报修标题不能为空")
    @Size(max = 200)
    @Column(nullable = false)
    private String title;
    
    @NotBlank(message = "报修描述不能为空")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;
    
    @Size(max = 50)
    @Column(name = "repair_type")
    private String repairType;
    
    @Column(nullable = false)
    private String status = "PENDING";
    
    @Column
    private String priority = "MEDIUM";
    
    @Column(name = "reported_time")
    private LocalDateTime reportedTime;
    
    @Column(name = "processed_time")
    private LocalDateTime processedTime;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processor_id")
    @JsonIgnore  // 防止循环引用
    private Admin processor;
    
    @Column(name = "process_notes", columnDefinition = "TEXT")
    private String processNotes;
    
    // 非持久化字段，用于存储处理人姓名
    @Transient
    private String processorName;
    
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
    
    @Column(name = "update_time")
    private LocalDateTime updateTime;
    
    // 构造函数
    public Repair() {}
    
    public Repair(Student student, Room room, String title, String description) {
        this.student = student;
        this.room = room;
        this.title = title;
        this.description = description;
    }
    
    // Getter和Setter方法
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getRepairType() { return repairType; }
    public void setRepairType(String repairType) { this.repairType = repairType; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    
    public LocalDateTime getReportedTime() { return reportedTime; }
    public void setReportedTime(LocalDateTime reportedTime) { this.reportedTime = reportedTime; }
    
    public LocalDateTime getProcessedTime() { return processedTime; }
    public void setProcessedTime(LocalDateTime processedTime) { this.processedTime = processedTime; }
    
    public Admin getProcessor() { return processor; }
    public void setProcessor(Admin processor) { this.processor = processor; }
    
    public String getProcessNotes() { return processNotes; }
    public void setProcessNotes(String processNotes) {
        this.processNotes = processNotes;
    }
    
    public String getProcessorName() {
        return processorName;
    }
    
    public void setProcessorName(String processorName) {
        this.processorName = processorName;
    }
    
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
    
    // 实体生命周期回调
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        reportedTime = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
    
    // 辅助方法
    public boolean isPending() {
        return "PENDING".equals(status);
    }
    
    public boolean isProcessing() {
        return "PROCESSING".equals(status);
    }
    
    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }
    
    public void markAsProcessing(Admin processor) {
        this.status = "PROCESSING";
        this.processor = processor;
        this.processedTime = LocalDateTime.now();
    }
    
    public void markAsCompleted(String processNotes) {
        this.status = "COMPLETED";
        this.processNotes = processNotes;
        this.processedTime = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "Repair{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", status='" + status + '\'' +
                ", priority='" + priority + '\'' +
                ", reportedTime=" + reportedTime +
                '}';
    }
}