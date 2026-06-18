package com.parenting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        ConfigurableApplicationContext ctx = SpringApplication.run(Application.class, args);
        String dbPath = ctx.getEnvironment().getProperty("app.data-dir", "D:/code/DB");
        String localIp = getLocalIp();
        System.out.println("\n========================================");
        System.out.println("  亲子活动记录系统 启动成功！");
        System.out.println("  本机访问: http://localhost:8080");
        if (localIp != null) {
            System.out.println("  手机访问: http://" + localIp + ":8080");
        }
        System.out.println("  数据目录: " + dbPath);
        System.out.println("========================================\n");
    }

    private static String getLocalIp() {
        try {
            Enumeration<NetworkInterface> ifaces = NetworkInterface.getNetworkInterfaces();
            while (ifaces.hasMoreElements()) {
                NetworkInterface iface = ifaces.nextElement();
                if (iface.isLoopback() || !iface.isUp()) continue;
                Enumeration<InetAddress> addrs = iface.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (addr instanceof java.net.Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {}
        return null;
    }
}
