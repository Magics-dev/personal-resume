package com.resume.controller;

import com.resume.entity.UserInfo;
import com.resume.service.UserInfoService;
import com.resume.entity.Skill;
import com.resume.service.SkillService;
import com.resume.entity.WorkExperience;
import com.resume.service.WorkExperienceService;
import com.resume.entity.Project;
import com.resume.service.ProjectService;
import com.resume.entity.Education;
import com.resume.service.EducationService;
import com.resume.entity.Article;
import com.resume.service.ArticleService;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class FrontController {

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private SkillService skillService;

    @Autowired
    private WorkExperienceService workExperienceService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private EducationService educationService;

    @Autowired
    private ArticleService articleService;

    @GetMapping("/profile")
    public UserInfo getProfile() {
        UserInfo userInfo = userInfoService.getById(1L);
        return userInfo != null ? userInfo : new UserInfo();
    }

    @GetMapping("/skills")
    public List<Skill> getSkills() {
        return skillService.list();
    }

    @GetMapping("/experiences")
    public List<WorkExperience> getExperiences() {
        return workExperienceService.list();
    }

    @GetMapping("/projects")
    public List<Project> getProjects() {
        return projectService.list();
    }

    @GetMapping("/education")
    public List<Education> getEducation() {
        return educationService.list();
    }

    @GetMapping("/articles")
    public List<Article> getArticles() {
        // 前台只返回已发布的文章，草稿仅在后台接口可见
        return articleService.lambdaQuery()
                .eq(Article::getStatus, "published")
                .list();
    }

    // 阅读数 +1（不改动 updated_time）
    @PostMapping("/articles/{id}/view")
    public void incrementArticleView(@PathVariable Long id) {
        articleService.update(
            new UpdateWrapper<Article>()
                .eq("id", id)
                .setSql("view_count = COALESCE(view_count, 0) + 1, updated_time = updated_time")
        );
    }

    @PostMapping("/contact")
    public String contact(@RequestBody Map<String, String> contactData) {
        // 这里可以添加发送邮件等逻辑
        return "Message received successfully";
    }
}