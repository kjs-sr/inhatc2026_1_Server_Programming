package com.svfinal.main.user;

import lombok.Getter;

/**
 * 사용자 권한(Role)을 관리하는 Enum 클래스입니다.
 */
@Getter
public enum UserRole {
    ADMIN("ROLE_ADMIN"),
    USER("ROLE_USER");
    
    private final String value;
    
    UserRole(String value) {
        this.value = value;
    }
}