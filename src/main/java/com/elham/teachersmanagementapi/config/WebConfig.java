package com.elham.teachersmanagementapi.config;

import com.elham.teachersmanagementapi.storage.FileStorageProperties;
import java.nio.file.Path;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableConfigurationProperties(FileStorageProperties.class)
public class WebConfig implements WebMvcConfigurer {

    private final FileStorageProperties storageProperties;

    public WebConfig(FileStorageProperties storageProperties) {
        this.storageProperties = storageProperties;
    }

    /**
     * Serves files written by {@link com.elham.teachersmanagementapi.storage.LocalFileStorageService}
     * at {@code /media/**} so Flutter can load them with {@code Image.network(baseUrl + photoUrl)}.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Path.of(storageProperties.rootDir())
                .toAbsolutePath()
                .normalize()
                .toUri()
                .toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }

        String pattern = storageProperties.publicPathPrefix();
        if (!pattern.endsWith("/")) {
            pattern = pattern + "/";
        }
        pattern = pattern + "**";

        registry.addResourceHandler(pattern).addResourceLocations(location);
    }
}
