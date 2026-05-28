package com.ttl.farm_system.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/*
 * Spring Security的核心配置类
 */
@Configuration
public class SecurityConfig {

    @Autowired
    private CaptchaFilter captchaFilter;
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired
    private MyLoginSuccessHandler myLoginSuccessHandler;
    @Autowired
    private MyLoginFailureHandler myLoginFailureHandler;
    @Autowired
    private MyLogoutSuccessHandler myLogoutSuccessHandler;
    @Autowired
    private MyAccessDeniedHandler myAccessDeniedHandler;
    @Autowired
    private MyAuthenticationEntryPoint myAuthenticationEntryPoint;

    //spring security的配置
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        //自定义表单登录
        http.formLogin(
                form -> {
                    form.usernameParameter("username")//用户名项
                            .passwordParameter("password")//密码项
                            .loginProcessingUrl("/user/login")//登录的提交路径
                            .successHandler(myLoginSuccessHandler)//登入成功处理
                            .failureHandler(myLoginFailureHandler);//登入失败处理
                }
        );

        //权限拦截配置
        http.authorizeHttpRequests(
                resp ->{
                    resp.requestMatchers("/user/login","/captcha/generate").permitAll();//登录接口放行
                    resp.anyRequest().authenticated();//其余接口都是需要认证的
                }
        );

        //退出登录的配置
        http.logout(
                logout -> {
                    logout.logoutUrl("/user/logout")//退出登入接口
                            .logoutSuccessHandler(myLogoutSuccessHandler);//登出成功处理
                           /* .clearAuthentication(true)//退出成功后清除相关的认证信息
                            .invalidateHttpSession(true);//退出登录后清除session*/

                }
        );

        //设置session管理策略为无状态
        http.sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );
        //异常处理
        http.exceptionHandling(
                exception -> {
                    exception.authenticationEntryPoint(myAuthenticationEntryPoint) //未登录的处理
                            .accessDeniedHandler(myAccessDeniedHandler);//权限不足的处理
                }
        );

        //关闭csrf防护的配置
        http.csrf(csrf -> csrf.disable());

        /**
         * 添加验证码过滤器
         * 配置验证码过滤器优先于登录验证码过滤器
         * 添加JWT过滤器
         *
         */
        http.addFilterBefore(captchaFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(jwtAuthenticationFilter,UsernamePasswordAuthenticationFilter.class);

        //跨域的配置
        http.cors(cors ->cors.configurationSource(corsConfigurationSource()));
        return http.build();
    }

    //跨域的配置对象
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.addAllowedOrigin("*");//允许所有来源
        configuration.addAllowedHeader("*");//允许所有的请求头
        configuration.addAllowedMethod("*");//允许所有的方法
        configuration.setAllowCredentials(false);//不允许cookie跨域

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);//应用于所有的路径
        return source;
    }

}
