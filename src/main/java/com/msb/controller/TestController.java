package com.msb.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>TODO</p>
 *
 * @author 郑大仙丶
 * @version V1.0.0
 * @date 2023/3/13 11:05
 */
@RestController
public class TestController {

    @GetMapping("/test")
    public String test(){
        return "v5";
    }

}
