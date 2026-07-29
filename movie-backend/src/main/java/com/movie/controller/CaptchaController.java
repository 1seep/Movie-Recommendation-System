package com.movie.controller;

import com.movie.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

@RestController
@RequestMapping("/api/captcha")
public class CaptchaController {

    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final int CODE_LENGTH = 4;
    private static final String CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";

    @GetMapping("/generate")
    public Result<String> generateCaptcha(HttpSession session) {
        String code = generateRandomCode();
        session.setAttribute("captchaCode", code.toLowerCase());
        return Result.success(code);
    }

    @GetMapping("/image")
    public void getCaptchaImage(HttpServletResponse response, HttpSession session) throws Exception {
        String code = generateRandomCode();
        session.setAttribute("captchaCode", code.toLowerCase());

        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        g.setColor(new Color(240, 245, 250));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        Random random = new Random();
        for (int i = 0; i < 50; i++) {
            g.setColor(new Color(random.nextInt(200) + 55, random.nextInt(200) + 55, random.nextInt(200) + 55));
            int x = random.nextInt(WIDTH);
            int y = random.nextInt(HEIGHT);
            g.drawOval(x, y, 1, 1);
        }

        for (int i = 0; i < 3; i++) {
            g.setColor(new Color(random.nextInt(150) + 50, random.nextInt(150) + 50, random.nextInt(150) + 50));
            int x1 = random.nextInt(WIDTH);
            int y1 = random.nextInt(HEIGHT);
            int x2 = random.nextInt(WIDTH);
            int y2 = random.nextInt(HEIGHT);
            g.drawLine(x1, y1, x2, y2);
        }

        g.setFont(new Font("Arial", Font.BOLD, 28));
        for (int i = 0; i < CODE_LENGTH; i++) {
            char c = code.charAt(i);
            g.setColor(new Color(random.nextInt(100) + 50, random.nextInt(100) + 50, random.nextInt(100) + 50));
            int x = 20 + i * 25;
            int y = 28 + random.nextInt(6) - 3;
            g.drawString(String.valueOf(c), x, y);
        }

        g.dispose();

        response.setContentType("image/png");
        ImageIO.write(image, "png", response.getOutputStream());
    }

    private String generateRandomCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return code.toString();
    }
}
