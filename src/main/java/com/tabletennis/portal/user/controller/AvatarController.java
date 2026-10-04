package com.tabletennis.portal.user.controller;

import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/avatars")
public class AvatarController {

	@Value("${app.avatars.dir}")
	private String avatarsDir;

	@GetMapping("/{filename:.+}")
	public ResponseEntity<Resource> getAvatar(@PathVariable String filename) {
		Path base = Path.of(avatarsDir).normalize();
		Path path = base.resolve(filename).normalize();

		if (!path.startsWith(base)) {
			return ResponseEntity.notFound().build();
		}

		Resource resource = new FileSystemResource(path);
		if (!resource.exists()) {
			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.ok()
				.cacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePublic())
				.body(resource);
	}
}
