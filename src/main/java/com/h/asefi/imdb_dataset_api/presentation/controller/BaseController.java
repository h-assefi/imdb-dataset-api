package com.h.asefi.imdb_dataset_api.presentation.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = BaseController.BASE_URL)
public class BaseController {
    public static final String BASE_URL = "/api";
}
