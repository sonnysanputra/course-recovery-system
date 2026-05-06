package com.crs.config;

import com.crs.exception.CrsException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Application configuration loader.
 *
 * <p>Looks for {@code app.properties} in (in order):
 * <ol>
 *   <li>The current working directory (so locally-deployed configs override).</li>
 *   <li>The classpath root (bundled fallback).</li>
 *   <li>{@code app.properties.template} on the classpath (last-resort defaults
 *       — useful for first-run experience and tests).</li>
 * </ol>
 *
 * <p>Concrete getters expose the values the rest of the app cares about, so
 * the {@link Properties} object never leaks past this class.
 */
public final class AppConfig {

    private final Properties props;

    private AppConfig(Properties props) {
        this.props = props;
    }

    public static AppConfig load() {
        Properties p = new Properties();

        Path cwd = Path.of("app.properties");
        if (Files.isReadable(cwd)) {
            try (InputStream is = Files.newInputStream(cwd)) {
                p.load(is);
                return new AppConfig(p);
            } catch (IOException e) {
                throw new CrsException("Failed to load app.properties from working directory", e);
            }
        }

        try (InputStream is = AppConfig.class.getClassLoader().getResourceAsStream("app.properties")) {
            if (is != null) {
                p.load(is);
                return new AppConfig(p);
            }
        } catch (IOException e) {
            throw new CrsException("Failed to load app.properties from classpath", e);
        }

        try (InputStream is = AppConfig.class.getClassLoader().getResourceAsStream("app.properties.template")) {
            if (is != null) {
                p.load(is);
                return new AppConfig(p);
            }
        } catch (IOException e) {
            throw new CrsException("Failed to load app.properties.template from classpath", e);
        }

        // Nothing on disk or classpath — fall back to hardcoded sensible defaults so
        // the app at least boots in dev. Tests / production should provide a file.
        return new AppConfig(defaultProperties());
    }

    private static Properties defaultProperties() {
        Properties p = new Properties();
        p.setProperty("data.directory", "data");
        p.setProperty("mail.dry-run", "true");
        p.setProperty("security.pbkdf2.iterations", "120000");
        return p;
    }

    public String dataDirectory() {
        return props.getProperty("data.directory", "data");
    }

    public boolean mailDryRun() {
        return Boolean.parseBoolean(props.getProperty("mail.dry-run", "true"));
    }

    public String mailHost()     { return props.getProperty("mail.smtp.host", "smtp.gmail.com"); }
    public String mailPort()     { return props.getProperty("mail.smtp.port", "587"); }
    public String mailUsername() { return props.getProperty("mail.username", ""); }
    public String mailPassword() { return props.getProperty("mail.password", ""); }

    public int pbkdf2Iterations() {
        return Integer.parseInt(props.getProperty("security.pbkdf2.iterations", "120000"));
    }
}
