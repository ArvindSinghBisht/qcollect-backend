package com.example.qcollect.integration.cloudinary;

import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary(
            @Value("${cloudinary.url:}") String cloudinaryUrl
    ) {
        if (!StringUtils.hasText(cloudinaryUrl)) {
            // Allow local/test boot without Cloudinary; upload endpoints fail until configured.
            return new Cloudinary();
        }

        return new Cloudinary(cloudinaryUrl.trim());
    }
}
