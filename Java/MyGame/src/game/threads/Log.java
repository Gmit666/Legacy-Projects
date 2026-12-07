package game.threads;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;

/* === CHANGELOG (v2025-08-14) ===============================================
- Made class final and thread-safe; added graceful shutdown message (::SHUTDOWN::).
- Kept support for ::END_GAME:: marker (logs end banner without stopping).
- Switched to NIO Files.newBufferedWriter with CREATE+APPEND for safer file handling.
- Added optional charset constructor; default UTF-8.
- Avoids infinite loop on shutdown; properly breaks and closes writer.
- Sanitizes messages (strips newlines) and timestamps consistently.
- Exposed gracefulShutdown() helper that enqueues the shutdown sentinel.
============================================================================= */

public final class Log implements Runnable {
    public static final String END_GAME_MARKER = "::END_GAME::";
    public static final String SHUTDOWN_MARKER = "::SHUTDOWN::";

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final BlockingQueue<String> logQueue;
    private final Path logPath;
    private final Charset charset;

    // ----- constructors -----
    public Log(BlockingQueue<String> logQueue, String logFile) {
        this(logQueue, logFile, Charset.forName("UTF-8"));
    }

    public Log(BlockingQueue<String> logQueue, String logFile, Charset charset) {
        this.logQueue = Objects.requireNonNull(logQueue, "logQueue");
        this.logPath  = Path.of(Objects.requireNonNull(logFile, "logFile"));
        this.charset  = Objects.requireNonNull(charset, "charset");
    }

    @Override
    public void run() {
        try (BufferedWriter writer = Files.newBufferedWriter(
                logPath,
                charset,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            logGameStart(writer);

            while (true) {
                final String raw = logQueue.take();
                if (raw == null) continue;

                if (SHUTDOWN_MARKER.equals(raw)) {
                    // Final banner and exit loop
                    logGameEnd(writer);
                    break;
                }
                if (END_GAME_MARKER.equals(raw)) {
                    // Banner but keep the logger alive
                    logGameEnd(writer);
                    continue;
                }

                final String message = sanitize(raw);
                final String line = "[" + LocalDateTime.now().format(FORMATTER) + "] " + message;
                writer.write(line);
                writer.newLine();
                writer.flush();
            }
        } catch (InterruptedException ie) {
            // Preserve interrupt status and exit quietly
            Thread.currentThread().interrupt();
        } catch (IOException ioe) {
            System.err.println("Log thread stopped due to I/O error: " + ioe.getMessage());
        }
    }

    /** Enqueue a graceful shutdown signal for this logger thread. */
    public static void gracefulShutdown(BlockingQueue<String> q) {
        if (q != null) {
            q.offer(SHUTDOWN_MARKER);
        }
    }

    // ----- banners -----

    private void logGameStart(BufferedWriter writer) throws IOException {
        writer.write("========== NEW GAME STARTED [" + LocalDateTime.now().format(FORMATTER) + "] ==========");
        writer.newLine();
        writer.flush();
    }

    private void logGameEnd(BufferedWriter writer) throws IOException {
        writer.write("========== GAME ENDED [" + LocalDateTime.now().format(FORMATTER) + "] ==========");
        writer.newLine();
        writer.newLine();  // extra spacing
        writer.flush();
    }

    // ----- utils -----

    private static String sanitize(String s) {
        // Prevent multiline/partial injection; keep the file one entry per line.
        return s.replace('\n', ' ').replace('\r', ' ').trim();
    }
}

/* === INTEGRATION NOTES ======================================================
- Keep your existing producer code. To end the current game but keep logger alive:
      logQueue.offer(Log.END_GAME_MARKER);
- To terminate the logger thread at application shutdown:
      Log.gracefulShutdown(logQueue);
  Join the thread after offering the shutdown marker.

- Example usage:
      BlockingQueue<String> q = new LinkedBlockingQueue<>();
      Thread logger = new Thread(new Log(q, "game.log"), "GameLogger");
      logger.setDaemon(true);
      logger.start();

      q.offer("Player spawned at (3,5)");
      q.offer(Log.END_GAME_MARKER);    // logs end banner, keeps thread alive
      q.offer("New run started");
      Log.gracefulShutdown(q);         // logs final banner and exits
      logger.join();

- This class remains a simple consumer; no changes needed elsewhere except using
  the provided markers instead of hard-coded strings.
============================================================================= */
