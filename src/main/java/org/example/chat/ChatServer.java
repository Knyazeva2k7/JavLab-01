package org.example.chat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * ЧАТ-СЕРВЕР.
 *
 * 1. Открывает порт из application.properties и ждёт подключений (accept()).
 * 2. На каждого клиента создаёт свой поток (ClientSession), поэтому сервер
 *    обслуживает несколько человек одновременно.
 * 3. Раздаёт сообщения: личные - одному адресату, общие - всем.
 * 4. Все события пишет в лог через SLF4J.
 */
public class ChatServer {

    private static final Logger log = LoggerFactory.getLogger(ChatServer.class);
    private static final ChatConfig config = ChatConfig.getInstance();

    /**
     * Все активные сессии.
     * synchronizedSet - чтобы потоки клиентов не сломали список при
     * одновременном добавлении/удалении/обходе.
     * LinkedHashSet - чтобы список участников шёл в порядке подключения.
     */
    static final Set<ClientSession> sessions = Collections.synchronizedSet(new LinkedHashSet<>());

    public static void main(String[] args) {
        // try-with-resources: ServerSocket закроется сам при выходе или ошибке
        try (ServerSocket serverSocket = new ServerSocket(config.getPort())) {
            log.info("Чат-сервер запущен на {}:{}", config.getHost(), config.getPort());

            while (true) {
                Socket socket = serverSocket.accept();
                log.info("Новое подключение: {}", socket.getRemoteSocketAddress());

                ClientSession session = new ClientSession(socket);
                sessions.add(session);
                session.start();
            }
        } catch (IOException ex) {
            log.error("Ошибка сервера: {}", ex.getMessage(), ex);
        }
    }

    /**
     * Закрепляет ник за сессией. false - такой ник уже занят другим участником.
     */
    static boolean claimNick(String wanted, ClientSession owner) {
        synchronized (sessions) {
            for (ClientSession s : sessions) {
                if (s != owner && wanted.equalsIgnoreCase(s.nick)) {
                    return false;
                }
            }
            owner.nick = wanted;
            return true;
        }
    }

    /**
     * Отправляет готовую строку всем клиентам, кроме except (может быть null).
     */
    static void broadcast(String line, ClientSession except) {
        synchronized (sessions) {
            for (ClientSession s : sessions) {
                if (s != except) {
                    s.send(line);
                }
            }
        }
    }

    /** Системное уведомление (вход/выход участника) всем, кроме except. */
    static void broadcastSystem(String text, ClientSession except) {
        broadcast(Protocol.SYSTEM + text, except);
    }

    /**
     * Личное сообщение конкретному нику.
     * @return true, если получатель нашёлся и сообщение отправлено
     */
    static boolean sendPrivate(String line, String toNick) {
        synchronized (sessions) {
            for (ClientSession s : sessions) {
                if (toNick.equalsIgnoreCase(s.nick)) {
                    s.send(line);
                    return true;
                }
            }
        }
        return false;
    }

    /** Ники всех участников одной строкой через запятую: "alice,bob". */
    static String nicknames() {
        StringBuilder sb = new StringBuilder();
        synchronized (sessions) {
            for (ClientSession s : sessions) {
                if (s.nick != null) {
                    if (sb.length() > 0) {
                        sb.append(",");
                    }
                    sb.append(s.nick);
                }
            }
        }
        return sb.toString();
    }
}
