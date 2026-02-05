package com.dormitory.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "room")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "building_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "rooms"})  // 解决懒加载序列化问题
    private Building building;
    
    @NotBlank(message = "房间号不能为空")
    @Column(name = "room_number", nullable = false)
    private String roomNumber;
    
    @NotNull(message = "楼层不能为空")
    @Column(nullable = false)
    private Integer floor;
    
    @Column(name = "room_type")
    private String roomType = "STANDARD";
    
    // 价格字段，不存储在数据库，而是根据房间类型动态计算
    @Transient
    private Integer price;
    
    @NotNull(message = "容纳人数不能为空")
    @Column(nullable = false)
    private Integer capacity;
    
    @Column(name = "current_occupancy")
    private Integer currentOccupancy = 0;
    
    @Column(nullable = false)
    private Integer status = 1;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
    
    @Column(name = "update_time")
    private LocalDateTime updateTime;
    
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
     @JsonIgnoreProperties({"room", "hibernateLazyInitializer", "handler"})  // 防止循环引用
    private List<Student> students = new ArrayList<>();
    
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore  // 防止循环引用
    private List<Repair> repairs = new ArrayList<>();
    

    
    // 构造函数
    public Room() {}
    
    public Room(Building building, String roomNumber, Integer floor, Integer capacity) {
        this.building = building;
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.capacity = capacity;
    }
    
    // Getter和Setter方法
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Building getBuilding() { return building; }
    public void setBuilding(Building building) { this.building = building; }
    
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    
    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }
    
    public String getRoomType() { 
        return roomType; 
    }
    
    public void setRoomType(String roomType) { 
        this.roomType = roomType; 
        // 设置房间类型时自动计算价格
        calculatePrice();
    }
    
    // 根据房间类型计算价格
    private void calculatePrice() {
        switch(roomType) {
            case "SINGLE":
                this.price = 4800;  // 单人间4800元
                break;
            case "DOUBLE":
                this.price = 3800;  // 双人间3800元
                break;
            case "FOUR_PERSON":
                this.price = 3000;  // 四人间3000元
                break;
            case "SIX_PERSON":
                this.price = 2000;  // 六人间2000元
                break;
            default:
                this.price = 0;  // 默认价格
        }
    }
    
    public Integer getPrice() { 
        if (price == null) {
            calculatePrice();  // 如果价格未计算，则自动计算
        }
        return price; 
    }
    
    public void setPrice(Integer price) { 
        this.price = price; 
    }
    
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    
    public Integer getCurrentOccupancy() { return currentOccupancy; }
    public void setCurrentOccupancy(Integer currentOccupancy) { this.currentOccupancy = currentOccupancy; }
    
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
    
    public List<Student> getStudents() { return students; }
    public void setStudents(List<Student> students) { this.students = students; }
    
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
    public boolean isFull() {
        return currentOccupancy >= capacity;
    }
    
    public boolean hasVacancy() {
        return currentOccupancy < capacity;
    }
    
    public int getAvailableBeds() {
        return capacity - currentOccupancy;
    }
    
    @Override
    public String toString() {
        return "Room{" +
                "id=" + id +
                ", roomNumber='" + roomNumber + '\'' +
                ", floor=" + floor +
                ", roomType='" + roomType + '\'' +
                ", capacity=" + capacity +
                ", currentOccupancy=" + currentOccupancy +
                ", status=" + status +
                '}';
    }
}