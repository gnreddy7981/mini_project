package com.examreg;

import org.apache.catalina.startup.Tomcat;

import java.nio.file.Files;
import java.nio.file.Path;

public final class EmbeddedTomcat {
    private EmbeddedTomcat() {
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        Path webApp = Path.of("target", "OnlineExamRegistration").toAbsolutePath();
        if (!Files.isDirectory(webApp)) {
            throw new IllegalStateException("Web application not found. Run the Maven package goal first.");
        }

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(Path.of("target", "tomcat").toAbsolutePath().toString());
        tomcat.setPort(port);
        tomcat.getConnector();
        tomcat.addWebapp("", webApp.toString());
        tomcat.start();

        System.out.println("Student profile app is running at http://localhost:" + port + "/");
        tomcat.getServer().await();
    }
}
