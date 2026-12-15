package com.tcn.mini_api_application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CompanyDTO {
    @NotNull(message = "Không được để trống tên công ty")
    private String companyName;
    @NotNull(message = "Không được để trống địa chỉ")
    private String address;
    @NotNull(message = "Không được để trống website")
    private String website;
}
