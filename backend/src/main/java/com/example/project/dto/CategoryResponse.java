package com.example.project.dto;

import com.example.project.model.Category.CategoryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class CategoryResponse {
    
    private Long id;
    private String name;
    private String description;
    private String image_url;
    private CategoryStatus status;
    private Long productCount;
    private LocalDateTime created_at;
    private LocalDateTime last_modified;
}
