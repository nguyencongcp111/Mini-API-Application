package com.tcn.mini_api_application.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "application")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String cvLink;

    @OneToMany(mappedBy = "application")
    @JsonIgnore
    private List<JobApplication> jobApplication;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime postTime;

}
