package com.example.ss07ex02.controller;

import com.example.ss07ex02.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/foods")
public class FoodController {

    private static final String UPLOAD_DIR = "C:/RikkeiFood_Temp/";
    private static final List<Food> FOOD_LIST = new ArrayList<>();
    private static int AUTO_ID = 1;

    @ModelAttribute("categories")
    public List<String> getCategories() {
        return Arrays.asList("Khai vị", "Món chính", "Đồ uống", "Tráng miệng", "Topping");
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("food", new Food());
        return "food-add";
    }

    @PostMapping("/add")
    public String addFood(@ModelAttribute("food") Food food,
                          @RequestParam("image") MultipartFile file,
                          Model model) {

        boolean hasError = false;

        if (food.getName() == null || food.getName().trim().isEmpty()) {
            model.addAttribute("nameError", "Tên món ăn không được để trống");
            hasError = true;
        }

        if (food.getPrice() < 0) {
            model.addAttribute("priceError", "Giá tiền phải lớn hơn hoặc bằng 0");
            hasError = true;
        }

        if (file.isEmpty()) {
            model.addAttribute("imageError", "Bạn phải chọn ảnh cho món ăn");
            hasError = true;
        } else {
            String originalFilename = file.getOriginalFilename();
            String safeFileName = originalFilename == null ? "" : Paths.get(originalFilename).getFileName().toString();
            String lowerName = safeFileName.toLowerCase();

            boolean validExtension = lowerName.endsWith(".jpg")
                    || lowerName.endsWith(".jpeg")
                    || lowerName.endsWith(".png");

            String contentType = file.getContentType();
            boolean validContentType = contentType != null && contentType.startsWith("image/");

            if (!validExtension || !validContentType) {
                model.addAttribute("imageError", "File ảnh không hợp lệ. Chỉ chấp nhận .jpg, .jpeg, .png");
                hasError = true;
            }
        }

        if (hasError) {
            return "food-add";
        }

        File uploadFolder = new File(UPLOAD_DIR);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        String originalFilename = file.getOriginalFilename();
        String safeFileName = Paths.get(originalFilename).getFileName().toString();
        String savedFileName = UUID.randomUUID() + "_" + safeFileName;

        File destination = new File(uploadFolder, savedFileName);

        try {
            file.transferTo(destination);
        } catch (IOException e) {
            model.addAttribute("imageError", "Lỗi khi lưu file lên server: " + e.getMessage());
            return "food-add";
        }

        food.setId(AUTO_ID++);
        food.setImageName(savedFileName);
        FOOD_LIST.add(food);

        System.out.println("=== MÓN ĂN VỪA THÊM ===");
        System.out.println(food);
        System.out.println("=== TỔNG SỐ MÓN HIỆN TẠI === " + FOOD_LIST.size());

        model.addAttribute("successMessage", "Thêm món ăn thành công");
        model.addAttribute("food", new Food());
        model.addAttribute("foodList", FOOD_LIST);

        return "food-add";
    }
}