package org.example.chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * ЧАТ-КЛИЕНТ (консольный, с цветным выводом).
 *
 * 1. Подключается к серверу (host и port из application.properties).
 * 2. Спрашивает ник и отправляет его серверу.
 * 3. В фоновом потоке слушает сервер и раскрашивает пришедшие строки.
 * 4. В основном потоке читает ввод пользователя и отправляет его на сервер.
 *
 * Два потока нужны потому, что читать консоль и слушать сервер одновременно
 * в одном потоке нельзя: readLine() заблокировал бы один из них.
 */
public class ChatClient {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final ChatConfig config = ChatConfig.getInstance();

    /**
     * Кодировка консоли: на Windows она может отличаться от UTF-8,
     * поэтому берём её из системного свойства (а не декодируем вручную).
     * С сервером же всегда общаемся в UTF-8.
     */
    private static final Charset CONSOLE_CHARSET =
            Charset.forName(System.getProperty("stdin.encoding", "UTF-8"));

    public static void main(String[] args) {
        // try-with-resources: сокет и потоки закроются автоматически
        try (Socket socket = new Socket(config.getHost(), config.getPort());
             BufferedReader console = new BufferedReader(
                     new InputStreamReader(System.in, CONSOLE_CHARSET));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader fromServer = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

            printBanner();

            // сервер сразу присылает PROMPT|Введите ваш ник: - показываем как есть
            String first = fromServer.readLine();
            if (first != null) {
                System.out.print(render(first, null));
            }

            String entered = console.readLine();
            String myNick = entered == null ? "" : entered.trim();
            out.println(myNick);

            // ---------- ФОНОВЫЙ ПОТОК: ЧТЕНИЕ ОТ СЕРВЕРА ----------
            final boolean[] alive = {true};

            Thread listener = new Thread(() -> {
                try {
                    String line;
                    while (alive[0] && (line = fromServer.readLine()) != null) {
                        System.out.println(render(line, myNick));
                    }
                } catch (IOException ex) {
                    if (alive[0]) {
                        System.out.println(Ansi.paint("Связь с сервером прервалась: " + ex.getMessage(), Ansi.RED));
                    }
                }
            }, "server-listener");
            listener.setDaemon(true);
            listener.start();

            // ---------- ОСНОВНОЙ ЦИКЛ: ВВОД ПОЛЬЗОВАТЕЛЯ ----------
            String input;
            while ((input = console.readLine()) != null) {
                input = input.trim();
                if (input.isEmpty()) {
                    continue;
                }
                if (input.equalsIgnoreCase("/quit") || input.equalsIgnoreCase("/exit")) {
                    out.println("/quit");
                    break;
                }
                // всё остальное (обычный текст, @ник текст, /users) сервер разберёт сам
                out.println(input);
            }

            // ---------- КОРРЕКТНОЕ ЗАВЕРШЕНИЕ ----------
            alive[0] = false;
            socket.close();
            listener.join(1000);

        } catch (UnknownHostException ex) {
            System.out.println(Ansi.paint("Сервер не найден: " + ex.getMessage(), Ansi.RED));
        } catch (IOException ex) {
            System.out.println(Ansi.paint("Ошибка ввода-вывода: " + ex.getMessage(), Ansi.RED));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }

        System.out.println(Ansi.paint("Чат закрыт. До встречи!", Ansi.GRAY));
    }

    /** Рамка с названием чата, печатается после успешного подключения. */
    private static void printBanner() {
        String title = "КОНСОЛЬНЫЙ ЧАТ «СВЯЗЬ»";
        String subtitle = "сервер: " + config.getHost() + ":" + config.getPort();
        int width = 44;
        String bar = "═".repeat(width);

        System.out.println(Ansi.paint("╔" + bar + "╗", Ansi.CYAN));
        System.out.println(Ansi.paint("║", Ansi.CYAN)
                + Ansi.paint(center(title, width), Ansi.BOLD + Ansi.CYAN)
                + Ansi.paint("║", Ansi.CYAN));
        System.out.println(Ansi.paint("║", Ansi.CYAN)
                + Ansi.paint(center(subtitle, width), Ansi.GRAY)
                + Ansi.paint("║", Ansi.CYAN));
        System.out.println(Ansi.paint("╚" + bar + "╝", Ansi.CYAN));
    }

    /** Выравнивает строку по центру в поле заданной ширины. */
    private static String center(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int left = (width - text.length()) / 2;
        return " ".repeat(left) + text + " ".repeat(width - text.length() - left);
    }

    /**
     * Превращает строку протокола от сервера в красивую цветную строку.
     * myNick нужен, чтобы подсветить собственные сообщения другим цветом.
     */
    private static String render(String line, String myNick) {
        if (line.startsWith(Protocol.PROMPT)) {
            return Ansi.BOLD + "> " + line.substring(Protocol.PROMPT.length()) + " " + Ansi.RESET;
        }

        String time = Ansi.paint("[" + LocalTime.now().format(TIME) + "]", Ansi.GRAY) + " ";

        if (line.startsWith(Protocol.SYSTEM)) {
            return time + label("СИСТЕМА", Ansi.YELLOW) + line.substring(Protocol.SYSTEM.length());
        }
        if (line.startsWith(Protocol.ERROR)) {
            return time + label("ОШИБКА", Ansi.RED) + Ansi.paint(line.substring(Protocol.ERROR.length()), Ansi.RED);
        }
        if (line.startsWith(Protocol.INFO)) {
            return time + label("ИНФО", Ansi.GREEN) + Ansi.paint(line.substring(Protocol.INFO.length()), Ansi.GREEN);
        }
        if (line.startsWith(Protocol.USERS)) {
            String raw = line.substring(Protocol.USERS.length()).trim();
            if (raw.isEmpty()) {
                return time + label("УЧАСТНИКИ", Ansi.GREEN) + "в чате пока никого нет";
            }
            String[] names = raw.split(",");
            return time + label("УЧАСТНИКИ", Ansi.GREEN)
                    + "(" + names.length + ") " + String.join(", ", names);
        }
        if (line.startsWith(Protocol.MSG)) {
            String[] parts = line.split("\\|", 3);
            if (parts.length < 3) {
                return line;
            }
            return time + paintNick(parts[1], myNick)
                    + Ansi.paint(" -> всем: ", Ansi.GRAY) + parts[2];
        }
        if (line.startsWith(Protocol.PM)) {
            String[] parts = line.split("\\|", 4);
            if (parts.length < 4) {
                return line;
            }
            return time + paintNick(parts[1], myNick)
                    + Ansi.paint(" -> " + parts[2] + " (лично): ", Ansi.MAGENTA)
                    + Ansi.paint(parts[3], Ansi.MAGENTA);
        }
        return line;
    }

    /** Цветная метка типа строки, выровненная в поле из 10 символов. */
    private static String label(String text, String color) {
        return Ansi.paint(text + " ".repeat(10 - text.length()), color);
    }

    /** Ник отправителя: свой - зелёный, чужой - голубой. */
    private static String paintNick(String nick, String myNick) {
        boolean mine = myNick != null && nick.equals(myNick);
        return Ansi.paint(nick, (mine ? Ansi.GREEN : Ansi.CYAN) + Ansi.BOLD);
    }
}
