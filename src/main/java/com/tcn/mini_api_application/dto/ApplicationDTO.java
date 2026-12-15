package com.tcn.mini_api_application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApplicationDTO {
    @NotBlank(message = "Không được để trống tên")
    private String fullName;
    @NotBlank(message = "Không được để trống email")
    @Email(message = "Email không đúng định dạng")
    private String email;
    @NotBlank(message = "Không được để trống link CV")
    @Pattern(regexp = "^https?://\\S+$", message = "Link CV phải bắt đầu bằng http:// hoặc https://")
    private String cvLink;
}
