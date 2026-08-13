package com.pavan.configl.controller;

import com.pavan.configl.configs.BuildInfo;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RefreshScope
public class BuildInfoController {

//    @Value("${build.id:default}")
//    private String buildId;
//
//    @Value("${build.name:default}")
//    private String buildName;
//
//    @Value("${build.version:default}")
//    private String buildVersion;

    private BuildInfo buildInfo;

    @GetMapping("/build-info")
    public String getBuildInfo(){
        return "Build ID: " + buildInfo.getId() + "\nBuild Name: " + buildInfo.getName() + "\nBuild Version: " + buildInfo.getVersion() + "\nBuild Type: " + buildInfo.getType();
    }
}
