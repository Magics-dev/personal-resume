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
import com.resume.security.JwtUtil;
import com.resume.security.LoginRateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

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

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private LoginRateLimiter rateLimiter;

    @Value("${admin.username:admin}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    private static final Pattern IPV4 = Pattern.compile(
            "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$");
    private static final Pattern IPV6 = Pattern.compile(
            "^[0-9a-fA-F]{0,4}(:[0-9a-fA-F]{0,4}){2,7}$");

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> loginData,
                                      HttpServletRequest request) {
        String clientIp = getClientIp(request);
        Map<String, Object> result = new HashMap<>();

        // 速率限制检查
        if (!rateLimiter.allowAttempt(clientIp)) {
            result.put("success", false);
            result.put("message", "登录尝试过于频繁，请1分钟后再试");
            return result;
        }

        String username = loginData.get("username");
        String password = loginData.get("password");

        if (safeEquals(adminUsername, username) && safeEquals(adminPassword, password)) {
            String token = jwtUtil.generateToken(username);
            result.put("success", true);
            result.put("token", token);
            result.put("tokenType", "Bearer");
        } else {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
        }
        return result;
    }

    // 常量时间比较，降低口令比较的时序差异
    private static boolean safeEquals(String expected, String actual) {
        if (expected == null || actual == null) return false;
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 获取客户端 IP：
     * - 直连请求一律使用 remoteAddr，不信任客户端可伪造的 X-Forwarded-For
     * - 只有来自本机回环地址（同机反向代理）时才取 X-Forwarded-For 的最后一跳（由可信代理追加）
     */
    private String getClientIp(HttpServletRequest request) {
        String remote = request.getRemoteAddr();
        if (isLoopback(remote)) {
            String xf = request.getHeader("X-Forwarded-For");
            if (xf != null && !xf.isBlank()) {
                String[] parts = xf.split(",");
                String candidate = parts[parts.length - 1].trim();
                if (isIpLiteral(candidate)) return candidate;
            }
        }
        return remote != null ? remote : "unknown";
    }

    private static boolean isLoopback(String ip) {
        return "127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip);
    }

    private static boolean isIpLiteral(String value) {
        return IPV4.matcher(value).matches() || IPV6.matcher(value).matches();
    }

    @GetMapping("/profile")
    public UserInfo getProfile() {
        UserInfo userInfo = userInfoService.getById(1L);
        return userInfo != null ? userInfo : new UserInfo();
    }

    @PutMapping("/profile")
    public boolean updateProfile(@RequestBody UserInfo userInfo) {
        return userInfoService.updateById(userInfo);
    }

    @PostMapping("/skills")
    public boolean createSkill(@RequestBody Skill skill) {
        return skillService.save(skill);
    }

    @PutMapping("/skills/{id}")
    public boolean updateSkill(@PathVariable Long id, @RequestBody Skill skill) {
        skill.setId(id);
        return skillService.updateById(skill);
    }

    @DeleteMapping("/skills/{id}")
    public boolean deleteSkill(@PathVariable Long id) {
        return skillService.removeById(id);
    }

    @PostMapping("/experiences")
    public boolean createExperience(@RequestBody WorkExperience experience) {
        return workExperienceService.save(experience);
    }

    @PutMapping("/experiences/{id}")
    public boolean updateExperience(@PathVariable Long id, @RequestBody WorkExperience experience) {
        experience.setId(id);
        return workExperienceService.updateById(experience);
    }

    @DeleteMapping("/experiences/{id}")
    public boolean deleteExperience(@PathVariable Long id) {
        return workExperienceService.removeById(id);
    }

    @PostMapping("/projects")
    public boolean createProject(@RequestBody Project project) {
        return projectService.save(project);
    }

    @PutMapping("/projects/{id}")
    public boolean updateProject(@PathVariable Long id, @RequestBody Project project) {
        project.setId(id);
        return projectService.updateById(project);
    }

    @DeleteMapping("/projects/{id}")
    public boolean deleteProject(@PathVariable Long id) {
        return projectService.removeById(id);
    }

    @PostMapping("/education")
    public boolean createEducation(@RequestBody Education education) {
        return educationService.save(education);
    }

    @PutMapping("/education/{id}")
    public boolean updateEducation(@PathVariable Long id, @RequestBody Education education) {
        education.setId(id);
        return educationService.updateById(education);
    }

    @DeleteMapping("/education/{id}")
    public boolean deleteEducation(@PathVariable Long id) {
        return educationService.removeById(id);
    }

    @GetMapping("/education")
    public List<Education> getEducation() {
        return educationService.list();
    }

    // ===== 文章管理 =====
    @GetMapping("/articles")
    public List<Article> getArticles() {
        return articleService.list();
    }

    @PostMapping("/articles")
    public boolean createArticle(@RequestBody Article article) {
        return articleService.save(article);
    }

    @PutMapping("/articles/{id}")
    public boolean updateArticle(@PathVariable Long id, @RequestBody Article article) {
        article.setId(id);
        return articleService.updateById(article);
    }

    @DeleteMapping("/articles/{id}")
    public boolean deleteArticle(@PathVariable Long id) {
        return articleService.removeById(id);
    }
}