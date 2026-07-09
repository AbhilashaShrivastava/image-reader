package dev.abhilasha.image_reader.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
public class ImageReaderController {

    private final Logger log = LoggerFactory.getLogger(getClass());
    private final ChatClient chatClient;

    public ImageReaderController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/describe-image")
    public String imageReader() {
        return chatClient.prompt()
                .user(userSpec -> userSpec
                        .text("Can you please describe the image")
                        .media(MimeTypeUtils.IMAGE_JPEG, new ClassPathResource("/image/<file-name>")))
                .call()
                .content();
    }

    //Same method as above. It takes a file as an input instead of classpath
    @PostMapping(value = "/describe", consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> describeUploaded(@RequestParam("file") MultipartFile file) {
        try {
            // Add file size checks here
            Resource resource = new ByteArrayResource(file.getBytes()) {
                @Override public String getFilename() { return file.getOriginalFilename(); }
            };

            String mediaType = file.getContentType() != null ? file.getContentType() : MimeTypeUtils.IMAGE_JPEG_VALUE;

            String description = chatClient.prompt()
                    .user(user -> user.text("Please describe this image.")
                            .media(MimeType.valueOf(mediaType), resource))
                    .call()
                    .content();

            return ResponseEntity.ok(Map.of("description", description));
        } catch (Exception e) {
            log.error("Error describing uploaded image", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to process image"));
        }
    }

    @GetMapping("/describe-code")
    public String codeReader() {
        return chatClient.prompt()
                .user(userSpec -> userSpec
                        .text("This is an image of a code. Can you please explain what this code does. Also, include any suggestions to make it better  with code snippets and details.")
                        .media(MimeTypeUtils.IMAGE_PNG, new ClassPathResource("/image/<file-name>")))
                .call()
                .content();
    }

}
