package org.example.chat;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Настройки чата (host и port), прочитанные из application.properties.
 *
 * Синглтон: файл читается один раз, все классы получают один и тот же объект
 * через getInstance().
 */
public final class ChatConfig {

    private static final String FILE_NAME = "application.properties";

    private final String host;
    private final int port;

    private static volatile ChatConfig instance;

    private ChatConfig() {
        Properties props = new Properties();
        try (InputStream in = ChatConfig.class.getClassLoader().getResourceAsStream(FILE_NAME)) {
            if (in == null) {
                throw new IllegalStateException("Файл настроек не найден: " + FILE_NAME);
            }
            props.load(in);
            host = props.getProperty("server.host", "localhost");
            port = Integer.parseInt(props.getProperty("server.port", "12345"));
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать " + FILE_NAME, e);
        }
    }

    public static ChatConfig getInstance() {
        if (instance == null) {
            synchronized (ChatConfig.class) {
                if (instance == null) {
                    instance = new ChatConfig();
                }
            }
        }
        return instance;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}
