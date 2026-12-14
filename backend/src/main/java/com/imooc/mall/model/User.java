package com.imooc.mall.model;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(length = 100)
    private String username;
    
    @Column(nullable = false, length = 100)
    private String password;
    
    @Column(nullable = false, unique = true, length = 20)
    private String mobile;
    
    @Column(length = 500)
    private String avatar;
    
    @Column(length = 100)
    private String email;
    
    @Column(nullable = false)
    private Integer status = 1; // 0-禁用 1-启用
    
    @Column(nullable = false)
    private Integer role = 0; // 0-普通用户 1-管理员
    
    @Column(name = "create_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createTime;
    
    @Column(name = "update_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updateTime;
    
    @Column(name = "last_login_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date lastLoginTime;
}
