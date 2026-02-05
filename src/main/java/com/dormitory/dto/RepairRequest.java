package com.dormitory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 报修请求DTO类
 * 用于接收前端提交的报修申请数据
 * 使用简单的ID字段代替复杂的实体关联，便于前端数据提交
 */
public class RepairRequest {

    @NotBlank(message = "报修标题不能为空")
    @Size(max = 200, message = "报修标题长度不能超过200个字符")
    private String title;

    @NotBlank(message = "问题描述不能为空")
    @Size(max = 1000, message = "问题描述长度不能超过1000个字符")
    private String description;

    @NotBlank(message = "报修类型不能为空")
    private String type;

    @NotBlank(message = "紧急程度不能为空")
    private String priority;

    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    private String contactPhone;

    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    @NotNull(message = "房间ID不能为空")
    private Long roomId;

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    @Override
    public String toString() {
        return "RepairRequest{" +
                "title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", type='" + type + '\'' +
                ", priority='" + priority + '\'' +
                ", contactPhone='" + contactPhone + '\'' +
                ", studentId=" + studentId +
                ", roomId=" + roomId +
                '}';
    }
}