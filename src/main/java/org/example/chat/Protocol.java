package org.example.chat;

/**
 * Служебные метки протокола "сервер -> клиент".
 *
 * Каждая строка, которую сервер отправляет клиенту, начинается с метки,
 * чтобы клиент понимал, как её показать (цвет, формат):
 *   PROMPT|текст              - запрос ввода (например, ника);
 *   INFO|текст                - информационное сообщение;
 *   SYSTEM|текст              - системное уведомление (вход/выход участника);
 *   ERROR|текст               - сообщение об ошибке;
 *   USERS|ник1,ник2,...       - список участников;
 *   MSG|отправитель|текст     - сообщение всем;
 *   PM|отправитель|кому|текст - личное сообщение.
 *
 * Клиент -> сервер:
 *   первая строка              - ник;
 *   /users                     - список участников;
 *   /quit                      - выход;
 *   @ник текст                 - личное сообщение;
 *   любой другой текст         - сообщение всем.
 */
final class Protocol {

    static final String PROMPT = "PROMPT|";
    static final String INFO = "INFO|";
    static final String SYSTEM = "SYSTEM|";
    static final String ERROR = "ERROR|";
    static final String USERS = "USERS|";
    static final String MSG = "MSG|";
    static final String PM = "PM|";

    private Protocol() {
    }
}
