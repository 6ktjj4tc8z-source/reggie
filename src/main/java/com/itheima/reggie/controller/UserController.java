package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.User;
import com.itheima.reggie.service.UserService;
import com.itheima.reggie.utils.ValidateCodeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.util.Map;

/**
 * 用户端：注册与登录（对应教材 10.4.1 用户登录）
 * 说明：本项目没有接入真实的短信服务，验证码会打印在控制台日志中（开发模式）。
 *       首次使用手机号登录时，系统会自动完成注册（即在 user 表中新增该用户）。
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    /**
     * 手机号正则校验
     */
    public static final String PHONE_REGEX = "^(13[0-9]|15[0-9]|17[0-9]|18[0-9]|19[0-9])\\d{8}$";

    @Autowired
    private UserService userService;

    /**
     * 发送手机短信验证码
     * @param map 请求参数：phone（手机号）
     * @return
     */
    @PostMapping("/sendMsg")
    public R<String> sendMsg(@RequestBody Map<String, String> map, HttpSession session) {
        // 获取手机号
        String phone = map.get("phone");
        if (StringUtils.isEmpty(phone) || !phone.matches(PHONE_REGEX)) {
            return R.error("手机号格式不正确，请重新输入");
        }
        // 生成随机的6位验证码
        String code = ValidateCodeUtils.generateValidateCode(6).toString();
        log.info("验证码已生成，手机号：{}，验证码：{}（开发模式：未接入短信服务，验证码直接打印在控制台）", phone, code);

        // 需要将生成的验证码保存到Session
        session.setAttribute(phone, code);

        return R.success("手机验证码短信发送成功");
    }

    /**
     * 移动端用户登录（首次登录自动注册）
     * @param map 请求参数：phone（手机号）、code（验证码）
     * @param session
     * @return
     */
    @PostMapping("/login")
    public R<User> login(@RequestBody Map<String, String> map, HttpSession session) {
        log.info(map.toString());

        // 获取手机号和验证码
        String phone = map.get("phone");
        String code = map.get("code");
        if (StringUtils.isEmpty(phone) || StringUtils.isEmpty(code)) {
            return R.error("请输入手机号和验证码");
        }

        // 从Session中获取保存的验证码
        String codeInSession = (String) session.getAttribute(phone);

        // 进行验证码的比对（页面提交的验证码和Session中保存的验证码比对）
        if (codeInSession != null && codeInSession.equals(code)) {
            // 如果能够比对成功，说明登录成功

            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getPhone, phone);
            User user = userService.getOne(queryWrapper);

            if (user == null) {
                // 判断当前手机号对应的用户是否为新用户，如果是新用户就自动完成注册
                user = new User();
                user.setPhone(phone);
                user.setStatus(1);
                userService.save(user);
                log.info("新用户首次登录，自动完成注册，用户id：{}", user.getId());
            }

            // 将用户id存储到Session中，表示登录成功
            session.setAttribute("user", user.getId());

            return R.success(user);
        }
        return R.error("验证码错误，请重新输入");
    }

    /**
     * 退出登录
     * @param session
     * @return
     */
    @PostMapping("/loginout")
    public R<String> loginout(HttpSession session) {
        // 清理Session中保存的当前登录用户的id
        session.removeAttribute("user");
        return R.success("退出成功");
    }
}
