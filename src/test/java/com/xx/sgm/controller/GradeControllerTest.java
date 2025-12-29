package com.xx.sgm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xx.sgm.dto.GradeDTO;
import com.xx.sgm.entity.*;
import com.xx.sgm.mapper.*;
import com.xx.sgm.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
public class GradeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private TeachingClassMapper teachingClassMapper;

    @Autowired
    private ClassStudentMapper classStudentMapper;

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private ObjectMapper objectMapper = new ObjectMapper();
    private String adminToken;

    @BeforeEach
    public void setUp() {
        // 创建管理员用户和token
        User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .status(1)
                .build();
        userMapper.insert(admin);
        adminToken = jwtUtil.generateToken("admin", List.of("ADMIN"));
    }

    @Test
    public void testCreateGrade() throws Exception {
        // 准备数据
        User student = User.builder().username("student").password("pwd").status(1).build();
        userMapper.insert(student);
        Course course = Course.builder().courseCode("CS001").courseName("Java").build();
        courseMapper.insert(course);
        TeachingClass tc = TeachingClass.builder()
                .classCode("CS001-01")
                .courseId(course.getId())
                .teacherId(1L)
                .capacity(50)
                .currentCount(0)
                .build();
        teachingClassMapper.insert(tc);
        ClassStudent cs = ClassStudent.builder()
                .classId(tc.getId())
                .studentId(student.getId())
                .build();
        classStudentMapper.insert(cs);

        GradeDTO dto = new GradeDTO();
        dto.setStudentId(student.getId());
        dto.setClassId(tc.getId());
        dto.setUsualScore(80.0);
        dto.setMidtermScore(85.0);
        dto.setExperimentScore(90.0);
        dto.setFinalScore(88.0);

        mockMvc.perform(post("/api/v1/grades")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
