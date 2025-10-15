package com.mohan.jenkins_ec2_hostname;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;

@RestController
public class HostnameController {
    @GetMapping("/hostname")
    public String getHostname() {
        try {
            // Primary: Java-provided hostname
            String host = InetAddress.getLocalHost().getHostName();

            // Fallback: read /etc/hostname (works on Linux EC2)
            if (host == null || host.trim().isEmpty()) {
                java.nio.file.Path p = java.nio.file.Paths.get("/etc/hostname");
                if (java.nio.file.Files.exists(p)) {
                    host = new String(java.nio.file.Files.readAllBytes(p)).trim();
                }
            }
            return "Hostname: " + host;
        } catch (Exception e) {
            return "Unable to determine hostname: " + e.getMessage();
        }
    }
}
