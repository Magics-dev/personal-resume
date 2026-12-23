-- H2 默认数据
INSERT INTO user_info (name, title, intro, email, github) VALUES
('张三', '全栈开发工程师', '热爱技术，专注于Web开发，拥有5年开发经验', 'zhangsan@example.com', 'https://github.com/zhangsan');

INSERT INTO skill_category (name, sort_order) VALUES
('前端技术', 1), ('后端技术', 2), ('数据库', 3), ('工具软件', 4);

INSERT INTO skill (category_id, name, level, sort_order) VALUES
(1, 'Vue.js', 90, 1),
(1, 'React', 85, 2),
(1, 'TypeScript', 80, 3),
(2, 'Spring Boot', 85, 1),
(2, 'Node.js', 80, 2),
(2, 'Python', 75, 3),
(3, 'MySQL', 85, 1),
(3, 'Redis', 80, 2),
(4, 'Git', 90, 1),
(4, 'Docker', 75, 2);

INSERT INTO work_experience (company, position, start_date, end_date, description, technologies, sort_order) VALUES
('ABC科技有限公司', '高级前端工程师', '2022-01-01', '2024-12-31', '负责公司核心产品前端架构设计和开发', 'Vue.js, TypeScript, Element Plus', 1),
('XYZ互联网公司', '前端开发工程师', '2020-06-01', '2021-12-31', '参与多个Web应用开发，负责UI组件库建设', 'React, JavaScript, Ant Design', 2);

INSERT INTO project (name, description, tech_stack, demo_url, github_url, image_url, sort_order) VALUES
('个人博客系统', '基于Vue3和Spring Boot的博客系统，支持Markdown编辑', 'Vue3, Spring Boot, MySQL, Element Plus', 'https://demo.example.com', 'https://github.com/zhangsan/blog', '', 1),
('电商平台', 'B2C电商平台，包含商品管理、订单系统、支付功能', 'React, Node.js, MongoDB, Express', 'https://shop.example.com', 'https://github.com/zhangsan/shop', '', 2);

INSERT INTO education (school, major, degree, start_date, end_date, description, sort_order) VALUES
('某某大学', '计算机科学与技术', '本科', '2016-09-01', '2020-06-30', '主修课程：数据结构、算法设计、软件工程等', 1);

INSERT INTO article (title, content, summary, cover_image, tags, status, is_top, sort_order) VALUES
('Spring Boot 3.x 最佳实践', '## 引言\n\nSpring Boot 3.x 带来了许多令人兴奋的特性。本文将从实际项目出发，介绍 Spring Boot 3.x 中的最佳实践和常见开发模式。\n\n## 核心特性\n\n1. **AOT 编译支持**：Spring Boot 3.x 引入了对 GraalVM Native Image 的原生支持\n2. **虚拟线程**：基于 Java 21 虚拟线程，大幅提升并发处理能力\n3. **Observability**：内置 Micrometer Tracing，提供开箱即用的可观测性\n\n## 实践建议\n\n在实际项目中，建议使用分层架构，合理利用 Spring Boot 的自动配置特性。', '本文将介绍 Spring Boot 3.x 中的最佳实践和常见开发模式', '', 'Spring Boot, Java, 后端', 'published', 1, 1),
('Vue 3 Composition API 深入解析', '## 什么是 Composition API\n\nVue 3 的 Composition API 提供了一种全新的组织组件逻辑的方式。与 Options API 相比，它更灵活、更易于复用。\n\n## 核心概念\n\n1. **ref 和 reactive**：响应式数据的基础\n2. **computed 和 watch**：派生状态和副作用\n3. **生命周期钩子**：onMounted、onUnmounted 等\n\n## 实战技巧\n\n合理封装 composables，提高代码复用性。', '深入理解 Vue 3 Composition API 的设计思想和实际应用', '', 'Vue3, JavaScript, 前端', 'published', 0, 2);

INSERT INTO site_config (config_key, config_value, description) VALUES
('site_name', '张三的个人简历', '网站名称'),
('site_description', '全栈开发工程师的个人简历网站', '网站描述'),
('site_keywords', '张三,全栈开发,前端,后端,Vue,Spring Boot', '网站关键词');
