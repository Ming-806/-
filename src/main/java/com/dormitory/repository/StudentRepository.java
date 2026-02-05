package com.dormitory.repository;

import com.dormitory.entity.Room;
import com.dormitory.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    
    // 根据学号查找学生
    Optional<Student> findByStudentId(String studentId);
    
    // 根据学号和状态查找学生
    Optional<Student> findByStudentIdAndStatus(String studentId, Integer status);
    
    // 根据姓名查找学生
    List<Student> findByName(String name);
    
    // 根据姓名模糊查询
    List<Student> findByNameContaining(String name);
    
    // 根据班级查找学生
    List<Student> findByClassName(String className);
    
    // 根据专业查找学生
    List<Student> findByMajor(String major);
    
    // 根据性别查找学生
    List<Student> findByGender(String gender);
    
    // 根据状态查找学生
    List<Student> findByStatus(Integer status);
    
    // 根据房间查找学生
    List<Student> findByRoom(Room room);
    
    // 查找已分配宿舍的学生
    @Query("SELECT s FROM Student s WHERE s.room IS NOT NULL AND s.status = 1")
    List<Student> findStudentsWithRoom();
    
    // 查找未分配宿舍的学生
    @Query("SELECT s FROM Student s WHERE s.room IS NULL AND s.status = 1")
    List<Student> findStudentsWithoutRoom();
    
    // 统计学生数量
    @Query("SELECT COUNT(s) FROM Student s WHERE s.status = :status")
    Long countByStatus(@Param("status") Integer status);
    
    // 统计各专业学生数量
    @Query("SELECT s.major, COUNT(s) FROM Student s WHERE s.status = 1 GROUP BY s.major")
    List<Object[]> countByMajor();
    
    // 统计各班级学生数量
    @Query("SELECT s.className, COUNT(s) FROM Student s WHERE s.status = 1 GROUP BY s.className")
    List<Object[]> countByClassName();
    
    // 检查学号是否存在
    boolean existsByStudentId(String studentId);
    
    // 检查学号是否存在（排除指定ID）
    boolean existsByStudentIdAndIdNot(String studentId, Long id);
    
    // 统计学生性别分布
    @Query("SELECT s.gender AS gender, COUNT(s) AS count FROM Student s WHERE s.status = 1 GROUP BY s.gender")
    List<Map<String, Object>> countByGender();

     @Query("SELECT DISTINCT s FROM Student s LEFT JOIN FETCH s.room r LEFT JOIN FETCH r.building")
    List<Student> findAllWithRoomAndBuilding();
    
    /**
     * 分页获取学生（包含房间和宿舍楼信息）
     */
    @Query(value = "SELECT DISTINCT s FROM Student s LEFT JOIN FETCH s.room r LEFT JOIN FETCH r.building",
           countQuery = "SELECT COUNT(DISTINCT s) FROM Student s")
    Page<Student> findAllWithRoomAndBuilding(Pageable pageable);
    
    /**
     * 根据ID获取学生详情（包含房间和宿舍楼信息）
     */
    @Query("SELECT s FROM Student s LEFT JOIN FETCH s.room r LEFT JOIN FETCH r.building WHERE s.id = :id AND s.status = 1")
    Optional<Student> findByIdWithRoomAndBuilding(@Param("id") Long id);
    
    /**
     * 根据学号获取学生详情（包含房间和宿舍楼信息）
     */
    @Query("SELECT s FROM Student s LEFT JOIN FETCH s.room r LEFT JOIN FETCH r.building WHERE s.studentId = :studentId AND s.status = 1")
    Optional<Student> findByStudentIdWithRoomAndBuilding(@Param("studentId") String studentId);
    
    /**
     * 搜索学生（包含房间和宿舍楼信息）
     */
    @Query("SELECT DISTINCT s FROM Student s LEFT JOIN FETCH s.room r LEFT JOIN FETCH r.building WHERE " +
           "(s.studentId LIKE %:keyword% OR s.name LIKE %:keyword% OR s.phone LIKE %:keyword%)")
    List<Student> searchStudentsWithRoomAndBuilding(@Param("keyword") String keyword);
     
    /**
     * 分页搜索学生（包含房间和宿舍楼信息）
     */
    @Query(value = "SELECT DISTINCT s FROM Student s LEFT JOIN FETCH s.room r LEFT JOIN FETCH r.building WHERE " +
                   "(s.studentId LIKE %:keyword% OR s.name LIKE %:keyword% OR s.phone LIKE %:keyword%)",
           countQuery = "SELECT COUNT(DISTINCT s) FROM Student s WHERE " +
                       "(s.studentId LIKE %:keyword% OR s.name LIKE %:keyword% OR s.phone LIKE %:keyword%)")
    Page<Student> searchStudentsWithRoomAndBuilding(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 根据状态获取学生（包含房间和宿舍楼信息）
     */
    @Query("SELECT DISTINCT s FROM Student s LEFT JOIN FETCH s.room r LEFT JOIN FETCH r.building WHERE s.status = :status")
    List<Student> findByStatusWithRoomAndBuilding(@Param("status") Integer status);
}
