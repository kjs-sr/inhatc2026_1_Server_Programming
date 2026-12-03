package com.svfinal.main.user;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserCreateForm {

    @Size(min = 4, max = 25, message = "아이디는 4자 이상 25자 이하로 설정해 주세요.")
    @NotEmpty(message = "아이디는 필수항목입니다.")
    private String userid;

    @NotEmpty(message = "비밀번호는 필수항목입니다.")
    private String password1;

    @NotEmpty(message = "비밀번호 확인은 필수항목입니다.")
    private String password2;

    @Size(min = 2, max = 20, message = "닉네임은 2자 이상 20자 이하로 설정해 주세요.")
    @NotEmpty(message = "닉네임은 필수항목입니다.")
    private String nickname;
}