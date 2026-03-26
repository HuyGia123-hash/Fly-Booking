package com.example.demo.controller;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Hiển thị form đăng ký
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        // Khởi tạo object User và Role rỗng để tránh lỗi null pointer tại giao diện
        // Thymeleaf
        if (!model.containsAttribute("user")) {
            User user = new User();
            user.setRole(new Role());
            model.addAttribute("user", user);
        }
        return "register";
    }

    // Xử lý logic đăng ký người dùng
    @PostMapping("/register")
    public String registerUser(@ModelAttribute(name = "user") User user, RedirectAttributes redirectAttributes) {
        try {
            // 1. Kiểm tra xem tên đăng nhập đã tồn tại trong DB chưa
            if (userRepository.findByUsername(user.getUsername()).isPresent()) {
                redirectAttributes.addFlashAttribute("error", "Tên đăng nhập đã tồn tại! Vui lòng chọn tên khác.");
                return "redirect:/register";
            }

            // 2. Mã hóa mật khẩu (Bcrypt) trước khi lưu để bảo mật
            user.setPassword(passwordEncoder.encode(user.getPassword()));

            // 3. Xử lý gán Role dựa trên ID người dùng chọn từ dropdown (1: Admin, 2:
            // Passenger)
            if (user.getRole() != null && user.getRole().getRoleId() != null) {
                // Lấy đối tượng Role thực thể từ Database
                Role selectedRole = roleRepository.findById(user.getRole().getRoleId())
                        .orElseThrow(() -> new RuntimeException("Vai trò không hợp lệ trong hệ thống!"));
                user.setRole(selectedRole);
            }

            // 4. Lưu thông tin người dùng vào bảng users
            userRepository.save(user);

            // 5. Thông báo thành công và chuyển hướng sang trang đăng nhập
            redirectAttributes.addFlashAttribute("success", "Đăng ký thành công! Bạn có thể đăng nhập ngay.");
            return "redirect:/login";

        } catch (Exception e) {
            // Bắt các lỗi ngoại lệ (ví dụ lỗi kết nối DB) và thông báo lại cho người dùng
            redirectAttributes.addFlashAttribute("error", "Lỗi hệ thống: " + e.getMessage());
            return "redirect:/register";
        }
    }

    // Trang đăng nhập
    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    // Trang chủ sau khi đăng nhập thành công
    @GetMapping("/home")
    public String home() {
        return "home";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}