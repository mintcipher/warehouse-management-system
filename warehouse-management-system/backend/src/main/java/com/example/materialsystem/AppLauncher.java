package com.example.materialsystem;

import java.awt.Desktop;
import java.net.URI;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 应用启动器
 * 启动 Spring Boot 应用并自动打开浏览器
 */
public class AppLauncher {
    
    public static void main(String[] args) {
        System.out.println("正在启动物料管理系统...");
        
        // 检查是否已在运行
        if (isServerRunning()) {
            System.out.println("应用已在运行，打开浏览器...");
            openBrowser();
            return;
        }
        
        // 在新线程中启动 Spring Boot
        Thread bootThread = new Thread(() -> {
            try {
                // 直接调用 MaterialSystemApplication
                com.example.materialsystem.MaterialSystemApplication.main(args);
            } catch (Exception e) {
                System.err.println("启动失败: " + e.getMessage());
                e.printStackTrace();
            }
        });
        bootThread.setDaemon(false);
        bootThread.start();
        
        // 等待服务器启动
        System.out.println("等待服务启动...");
        int timeout = 30; // 最多等待30秒
        for (int i = 0; i < timeout; i++) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                break;
            }
            
            if (isServerRunning()) {
                System.out.println("\n✓ 服务已启动！");
                System.out.println("正在打开浏览器...");
                openBrowser();
                return;
            }
            
            if (i % 5 == 0 && i > 0) {
                System.out.print(".");
            }
        }
        
        System.err.println("\n⚠ 启动超时");
        System.exit(1);
    }
    
    /**
     * 检查服务器是否正在运行
     */
    private static boolean isServerRunning() {
        try {
            URL url = new URL("http://localhost:8080");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(1000);
            conn.setReadTimeout(1000);
            int responseCode = conn.getResponseCode();
            conn.disconnect();
            return responseCode == 200;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 打开默认浏览器
     */
    private static void openBrowser() {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.BROWSE)) {
                    desktop.browse(new URI("http://localhost:8080"));
                    System.out.println("浏览器已打开");
                }
            } else {
                // 备用方案：使用系统命令
                String os = System.getProperty("os.name").toLowerCase();
                Runtime runtime = Runtime.getRuntime();
                
                if (os.contains("mac")) {
                    runtime.exec("open http://localhost:8080");
                } else if (os.contains("win")) {
                    runtime.exec("rundll32 url.dll,FileProtocolHandler http://localhost:8080");
                } else if (os.contains("linux")) {
                    runtime.exec("xdg-open http://localhost:8080");
                }
            }
        } catch (Exception e) {
            System.err.println("无法打开浏览器: " + e.getMessage());
        }
    }
}
