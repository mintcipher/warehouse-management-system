package com.example.materialsystem.controller;

import lombok.Data;

@Data
public class PageRequest {
    private Integer current = 1;
    private Integer size = 10;
    private String keyword;
}