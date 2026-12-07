package com.example.aispringboot.service;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.aispringboot.DTO.command.UserLoginCommandDTO;
import com.example.aispringboot.DTO.command.UserRegisterCommandDTO;
import com.example.aispringboot.DTO.response.UserLoginResponseDTO;
import com.example.aispringboot.common.Result;
import com.example.aispringboot.entity.User;
import com.example.aispringboot.enumClass.UserType;
import com.example.aispringboot.exception.BusinessException;
import com.example.aispringboot.mapper.UserMapper;
import com.example.aispringboot.service.convert.UserConvert;
import com.example.aispringboot.util.JwtTokenUtil;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Resource
    private UserMapper userMapper;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    public UserLoginResponseDTO login(UserLoginCommandDTO commandDTO) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, commandDTO.getUsername()).or().eq(User::getEmail, commandDTO.getUsername());
        //调用mp api 查询
        User user = userMapper.selectOne(queryWrapper);

        if(user == null){
            throw new BusinessException("用户不存在");
        }

        //密码匹配
        String inputPassword = commandDTO.getPassword().trim();
        if(!passwordEncoder.matches(inputPassword, user.getPassword())){
            throw new BusinessException("密码错误");
        }

        if(!user.isActive()){
            throw new BusinessException("用户已被禁用");
        }

        String token = JwtTokenUtil.generateToken(user.getId(), user.getUsername(), user.getUserType());
        UserLoginResponseDTO.UserDetailResponseDTO userinfo = UserConvert.entityToDetailResponse(user);
        UserLoginResponseDTO result = UserConvert.entityToLoginResponse(token, userinfo);
        return result;
    }
    public UserLoginResponseDTO.UserDetailResponseDTO register(UserRegisterCommandDTO commandDTO) {
        commandDTO.setUserType(1); // Public registration only creates regular users
        //验证密码是否一致
        if(!commandDTO.getPassword().equals(commandDTO.getConfirmPassword())){
            throw new BusinessException("两次输入密码不一致");
        }
        //检查用户名是否存在
        LambdaQueryWrapper<User> userNamequery = new LambdaQueryWrapper<>();
        userNamequery.eq(User::getUsername, commandDTO.getUsername());
        if(userMapper.selectCount(userNamequery)>0){
            throw new BusinessException("用户名已存在");
        }
        //检查邮箱是否存在
        LambdaQueryWrapper<User> emailquery = new LambdaQueryWrapper<>();
        emailquery.eq(User::getEmail, commandDTO.getEmail());
        if(userMapper.selectCount(emailquery)>0){
            throw new BusinessException("邮箱已存在");
        }
        //检查用户类型
        if(!UserType.isValidCode(commandDTO.getUserType())){
            throw new BusinessException("用户类型无效");
        }
        //创建用户
        String password = commandDTO.getPassword().trim();
        String encodedPassword = passwordEncoder.encode(password);
        User user = UserConvert.registerCommandToEntity(commandDTO, encodedPassword);

        userMapper.insert(user);

        return UserConvert.entityToDetailResponse(user);
    }
    public UserLoginResponseDTO.UserDetailResponseDTO getUserById(Long id){
        User user = userMapper.selectById(id);
        if(user == null){
            throw new BusinessException("用户不存在");
        }
        return UserConvert.entityToDetailResponse(user);
    }
}
