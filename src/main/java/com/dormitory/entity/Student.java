package com.dormitory.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "student")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "学号不能为空")
    @Size(max = 20)
    @Column(name = "student_id", unique = true, nullable = false)
    private String studentId;
    
    @NotBlank(message="姓名不能为空")
    @Size(max = 50)
    @Column(nullable = false)
    private String name;
    
    @NotBlank(message="密码不能为空")
    @Size(min = 6, message="密码长度至少6位")
    @Column(nullable = false)
    private String password;
    
    @Column
    private String gender = "MALE";
    
    @Size(max = 20)
    private String phone;
    
    @Email(message = "邮箱格式不正确")
    @Size(max = 100)
    private String email;
    
    @Size(max = 100)
    @Column(name = "class_name")
    private String className;
    
    @Size(max = 100)
    private String major;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})  // 替代@JsonIgnore
    private Room room;
    
    @Column(name = "check_in_date")
    private LocalDate checkInDate;
    
    @Column(nullable = false)
    private Integer status = 1;
    
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
    
    @Column(name = "update_time")
    private LocalDateTime updateTime;
    
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore  // 防止循环引用
    private List<Repair> repairs = new ArrayList<>();
    

    
    // 构造函数
    public Student() {}
    
    public Student(String studentId, String name, String gender) {
        this.studentId = studentId;
        this.name = name;
        this.gender = gender;
    }
    
    // Getter和Setter方法
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    
    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }
    
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
    
    public List<Repair> getRepairs() { return repairs; }
    public void setRepairs(List<Repair> repairs) { this.repairs = repairs; }
    

    
    // 实体生命周期回调
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
    
    // 辅助方法
    public boolean isLivingInDorm() {
        return room != null && status == 1;
    }
    
    public String getBuildingInfo() {
        if (room != null && room.getBuilding() != null) {
            return room.getBuilding().getBuildingName() + " - " + room.getRoomNumber();
        }
        return "未分配宿舍";
    }
    
    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", gender='" + gender + '\'' +
                ", className='" + className + '\'' +
                ", major='" + major + '\'' +
                ", status=" + status +
                '}';
    }
}