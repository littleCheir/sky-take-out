package com.sky.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sky.interceptor.JwtTokenAdminInterceptor;
import com.sky.interceptor.JwtTokenUserInterceptor;
import com.sky.json.JacksonObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value; // 新增：用于注入配置文件属性
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

import java.util.List;

/**
 * 配置类，注册web层相关组件（拦截器、静态资源映射、接口文档等）
 */
@Configuration // 标识为Spring配置类
@Slf4j // 日志注解，用于输出日志
public class WebMvcConfiguration extends WebMvcConfigurationSupport {

    @Autowired
    private JwtTokenAdminInterceptor jwtTokenAdminInterceptor; // 注入自定义JWT拦截器
    @Autowired
    private JwtTokenUserInterceptor jwtTokenUserInterceptor;

    // 新增：注入配置文件中的文件上传路径（对应application.yml中的file.upload-path）
    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 注册自定义拦截器（用于JWT令牌校验）
     * 拦截/admin/**路径的请求，排除登录接口（/admin/employee/login）
     */
    @Override // 重写父类方法，注册拦截器
    protected void addInterceptors(InterceptorRegistry registry) {
        log.info("开始注册自定义拦截器...");
        registry.addInterceptor(jwtTokenAdminInterceptor) // 添加自定义拦截器
                .addPathPatterns("/admin/**") // 拦截所有/admin/开头的请求
                .excludePathPatterns("/admin/employee/login"); // 排除登录接口（不需要校验令牌）

        registry.addInterceptor(jwtTokenUserInterceptor) // 添加自定义拦截器
                .addPathPatterns("/user/**") // 拦截所有/user/开头的请求
                .excludePathPatterns("/user/user/login") // 排除登录接口（不需要校验令牌）
                .excludePathPatterns("/user/shop/status");
    }

    /**
     * 配置Knife4j接口文档（基于Swagger）
     * 扫描com.sky.controller包下的所有接口，生成接口文档
     */
    @Bean // 将Docket对象注入Spring容器，用于生成接口文档
    public Docket docket1() {
        log.info("正在生成接口文档1");
        ApiInfo apiInfo = new ApiInfoBuilder() // 构建接口文档信息
                .title("苍穹外卖项目接口文档") // 文档标题
                .version("2.0") // 版本号
                .description("苍穹外卖项目接口文档") // 描述
                .build();
        Docket docket = new Docket(DocumentationType.SWAGGER_2) // 指定文档类型为Swagger2
                .groupName("管理端接口")
                .apiInfo(apiInfo) // 设置文档信息
                .select() // 选择要扫描的接口
                .apis(RequestHandlerSelectors.basePackage("com.sky.controller.admin")) // 扫描com.sky.controller包
                .paths(PathSelectors.any()) // 匹配所有路径
                .build();
        return docket;
    }

    @Bean // 将Docket对象注入Spring容器，用于生成接口文档
    public Docket docket2() {
        log.info("正在生成接口文档2");
        ApiInfo apiInfo = new ApiInfoBuilder() // 构建接口文档信息
                .title("苍穹外卖项目接口文档") // 文档标题
                .version("2.0") // 版本号
                .description("苍穹外卖项目接口文档") // 描述
                .build();
        Docket docket = new Docket(DocumentationType.SWAGGER_2) // 指定文档类型为Swagger2
                .groupName("用户端接口")
                .apiInfo(apiInfo) // 设置文档信息
                .select() // 选择要扫描的接口
                .apis(RequestHandlerSelectors.basePackage("com.sky.controller.user")) // 扫描com.sky.controller包
                .paths(PathSelectors.any()) // 匹配所有路径
                .build();
        return docket;
    }

    /**
     * 设置静态资源映射（解决前端访问静态资源的路径问题）
     * 包括接口文档页面、WebJars资源、文件上传的图片资源
     */
    @Override // 重写父类方法，配置静态资源映射
    protected void addResourceHandlers(ResourceHandlerRegistry registry) {
        log.info("正在设置资源映射");
        // 映射接口文档页面（doc.html）到classpath:/META-INF/resources/
        registry.addResourceHandler("/doc.html")
                .addResourceLocations("classpath:/META-INF/resources/");
        // 映射WebJars资源（前端依赖的js/css）到classpath:/META-INF/resources/webjars/
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");

        // 核心修复：映射/images/**路径到本地文件上传目录（uploadPath）
        // 前端访问http://localhost:8080/images/xxx.png时，会实际访问uploadPath目录下的xxx.png
        registry.addResourceHandler("/images/**") // 前端请求路径：/images/文件名
                .addResourceLocations("file:" + uploadPath); // 本地文件路径（file:前缀表示本地文件系统）
    }

    /**
     * 扩展Spring MVC的消息转换器（用于JSON数据格式化，如日期格式）
     * 自定义JacksonObjectMapper处理日期类型等特殊格式
     */
    @Override // 重写父类方法，扩展消息转换器
    protected void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 创建自定义消息转换器（基于Jackson）
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        // 设置自定义的对象映射器（处理日期格式等）
        converter.setObjectMapper(new JacksonObjectMapper());
        // 将自定义转换器添加到转换器列表的第一位（优先使用）
        converters.add(0, converter);
    }
}