package org.example.chat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * ОБРАБОТЧИК ОДНОГО КЛИЕНТА.
 *
 * Работает в собственном потоке (extends Thread), поэтому сервер может
 * обслуживать много клиентов одновременно.
 */
public class ClientSession extends Thread {

    private static final Logger log = LoggerFactory.getLogger(ClientSession.class);

    private final Socket socket;

    /** Куда отправлять строки этому клиенту. Меняется из разных потоков. */
    private volatile PrintWriter out;

    /** Ник клиента; null, пока он не представился. Читается из других потоков. */
    volatile String nick;

    public ClientSession(Socket socket) {
        super("session-" + socket.getPort());
        this.socket = socket;
    }

    @Override
    public void run() {
        // try-with-resources сам закроет сокет и потоки ввода-вывода
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter writer = new PrintWriter(
                     new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {

            this.out = writer;

            // просим клиента представиться
            writer.println(Protocol.PROMPT + "Введите ваш ник:");

            String entered = in.readLine();
            if (entered == null || entered.isBlank()) {
                log.warn("Клиент {} отключился, не введя ник", s.getRemoteSocketAddress());
                return;
            }

            String wanted = entered.trim();
            if (!ChatServer.claimNick(wanted, this)) {
                log.warn("Ник '{}' уже занят (запрос от {})", wanted, s.getRemoteSocketAddress());
                writer.println(Protocol.ERROR + "Ник «" + wanted + "» уже занят, выберите другой.");
                return;
            }

            log.info("Пользователь '{}' подключился: {}", nick, s.getRemoteSocketAddress());

            writer.println(Protocol.INFO + "Добро пожаловать, " + nick + "!");
            writer.println(Protocol.INFO + "любой текст    -> сообщение всем");
            writer.println(Protocol.INFO + "@ник текст     -> личное сообщение");
            writer.println(Protocol.INFO + "/users         -> список участников");
            writer.println(Protocol.INFO + "/quit          -> выйти из чата");

            // остальным сообщаем, что в чате появился новый участник
            ChatServer.broadcastSystem("Пользователь " + nick + " присоединился к чату", this);

            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                // ---------- ВЫХОД ----------
                if (line.equalsIgnoreCase("/quit") || line.equalsIgnoreCase("/exit")) {
                    break;
                }

                // ---------- СПИСОК УЧАСТНИКОВ ----------
                if (line.equalsIgnoreCase("/users") || line.equalsIgnoreCase("/list")) {
                    log.info("'{}' запросил список участников", nick);
                    writer.println(Protocol.USERS + ChatServer.nicknames());
                    continue;
                }

                // ---------- ЛИЧНОЕ СООБЩЕНИЕ ----------
                if (line.startsWith("@")) {
                    handlePrivate(line, writer);
                    continue;
                }

                // ---------- СООБЩЕНИЕ ВСЕМ ----------
                log.info("Сообщение от '{}' для всех: {}", nick, line);
                ChatServer.broadcast(Protocol.MSG + nick + "|" + line, null);
            }

        } catch (IOException ex) {
            log.error("Обрыв связи с клиентом {}: {}", socket.getRemoteSocketAddress(), ex.getMessage(), ex);
        } finally {
            ChatServer.sessions.remove(this);
            if (nick != null) {
                log.info("Пользователь '{}' покинул чат", nick);
                ChatServer.broadcastSystem("Пользователь " + nick + " покинул чат", this);
            }
        }
    }

    /** Разбирает строку вида "@ник текст" и шлёт личное сообщение адресату. */
    private void handlePrivate(String line, PrintWriter writer) {
        int space = line.indexOf(' ');
        if (space == -1) {
            log.warn("Неверный формат личного сообщения от '{}': {}", nick, line);
            writer.println(Protocol.ERROR + "Формат: @ник текст сообщения");
            return;
        }

        String to = line.substring(1, space).trim();
        String text = line.substring(space + 1).trim();

        if (to.isEmpty() || text.isEmpty()) {
            writer.println(Protocol.ERROR + "Формат: @ник текст сообщения");
            return;
        }
        if (to.equalsIgnoreCase(nick)) {
            writer.println(Protocol.ERROR + "Нельзя отправить личное сообщение самому себе.");
            return;
        }

        log.info("Личное сообщение от '{}' для '{}': {}", nick, to, text);

        boolean delivered = ChatServer.sendPrivate(Protocol.PM + nick + "|" + to + "|" + text, to);
        if (!delivered) {
            log.warn("Получатель '{}' не найден (отправитель '{}')", to, nick);
            writer.println(Protocol.ERROR + "Пользователь «" + to + "» не в сети.");
        }
    }

    /** Отправить строку этому клиенту (вызывается из потоков других клиентов). */
    void send(String line) {
        PrintWriter w = out;
        if (w != null) {
            w.println(line);
        }
    }
}
