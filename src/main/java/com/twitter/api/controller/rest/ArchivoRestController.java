package com.twitter.api.controller.rest;

import com.twitter.api.infrastructure.storage.ObjectStorageService;
import com.twitter.api.security.UserPrincipal;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1")
@ConditionalOnProperty(name = "storage.s3.enabled", havingValue = "true")
public class ArchivoRestController {
    private final ObjectStorageService storage;
    public ArchivoRestController(ObjectStorageService storage) { this.storage = storage; }
    @PostMapping(path = "/imagenes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ObjectStorageService.StoredObject image(@AuthenticationPrincipal UserPrincipal user,
                                                  @RequestParam("file") MultipartFile file) {
        return storage.upload(user.getUserId(), file, true);
    }
    @PostMapping(path = "/archivos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ObjectStorageService.StoredObject file(@AuthenticationPrincipal UserPrincipal user,
                                                 @RequestParam("file") MultipartFile file) {
        return storage.upload(user.getUserId(), file, false);
    }
    @GetMapping({"/imagenes", "/archivos"})
    public ResponseEntity<InputStreamResource> read(@AuthenticationPrincipal UserPrincipal user,
                                                   @RequestParam("key") String key) {
        var stream = storage.read(user.getUserId(), key);
        // Always download: arbitrary user files must not execute in the API origin.
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(stream.response().contentLength())
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"archivo\"")
                .header("X-Content-Type-Options", "nosniff")
                .body(new InputStreamResource(stream));
    }
}
