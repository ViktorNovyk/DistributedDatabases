package com.example.ds;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MainController {
  private static final Logger log = LoggerFactory.getLogger(MainController.class);
  private final Path filePath;
  private final Object lock = new Object();

  public MainController() throws IOException {
    this.filePath = Files.createTempFile("counter", ".txt");
    log.info("Counter file path {}", filePath.toFile().getAbsolutePath());
    this.filePath.toFile().deleteOnExit();
    Files.writeString(this.filePath, "0", StandardCharsets.UTF_8);
  }

  @PostMapping(path = "/inc")
  public int inc() throws IOException {
    synchronized (lock) {
      try (RandomAccessFile raf = new RandomAccessFile(filePath.toFile(), "rw");
          FileChannel channel = raf.getChannel();
          FileLock fileLock = channel.lock()) {

        raf.seek(0);
        String content = raf.readLine();
        int count = (content == null || content.isBlank()) ? 0 : Integer.parseInt(content.trim());

        count++;

        raf.setLength(0);
        raf.writeBytes(String.valueOf(count));

        return count;
      }
    }
  }

  @GetMapping(path = "/count")
  public int count() throws IOException {
    try (var lines = Files.lines(filePath)) {
      return lines.findFirst().map(Integer::parseInt).orElse(0);
    }
  }
}
