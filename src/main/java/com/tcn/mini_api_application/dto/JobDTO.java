package com.tcn.mini_api_application.dto;

import com.tcn.mini_api_application.entity.JobStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobDTO {
    @NotNull(message = "Không được để trống tiêu đề")
    private String title;
    @NotNull(message = "Không được để trống mô tả")
    private String description;
    @NotNull(message = "Không được để trống lương tối thiểu")
    @Min(value = 0, message = "Lương tối thiểu phải lớn hơn hoặc bằng 0")
    private Double minimumWage;
    @NotNull(message = "Không được để trống lương tối thiểu")
    @Min(value = 0, message = "Lương tối đa phải lớn hơn hoặc bằng 0")
    private Double maximumWage;
    @NotNull(message = "Không được để trống địa chỉ")
    private String address;
    @NotNull(message = "Không được để trống trạng thái công việc")
    private JobStatus jobStatus;
    @NotNull(message = "Không được để trống mã công ty")
    private Long companyId;
}
