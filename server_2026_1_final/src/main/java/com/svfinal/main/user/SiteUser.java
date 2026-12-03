package com.svfinal.main.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "site_user")
@Getter
@Setter
public class SiteUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String userid;
    
    private String password;
    
    @Column(unique = true)
    private String nickname;

    // 제제 여부 추가 (기본값 false)
    @Column(nullable = false)
    private boolean isSuspended = false;
}