package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class Client {
    private static final String HOST = "localhost";
    private static final int PORT = 8080;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner console = new Scanner(System.in)) {

            // №2: запрашиваем ник до подключения, но отправляем уже после установки соединения
            out.println(askNickname(console));
            while (true) {
                String answer = in.readLine();
                if (answer == null)
                    return;
                if ("NICK_TAKEN".equals(answer)) {
                    System.out.println("Этот никнейм уже занят. Введите другой.");
                    out.println(askNickname(console));
                } else if ("NICK_OK".equals(answer)) {
                    break;
                }
            }
            System.out.println("Подключение установлено.");

            // все сообщения сервера складываем в очередь, разбирает их главный цикл
            LinkedBlockingQueue<String> inbox = new LinkedBlockingQueue<>();
            Thread reader = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null)
                        inbox.offer(line);
                    inbox.offer("SYS|Соединение с сервером потеряно.");
                } catch (IOException e) {
                    inbox.offer("SYS|Соединение с сервером потеряно.");
                }
            });
            reader.setDaemon(true);
            reader.start();

            boolean running = true;
            while (running) {
                drain(inbox); // показать всё, что накопилось, пока пользователь читал меню
                System.out.println("\nВыберите действие: 1 — личное сообщение, 2 — всем, 0 — выход");

                switch (console.nextLine().trim()) {
                    case "1" -> {
                        out.println("USERS");
                        showUsersAndSend(inbox, console, out);
                    }
                    case "2" -> {
                        System.out.print("Текст сообщения: ");
                        out.println("MSG|ALL|" + console.nextLine());
                    }
                    case "0" -> {
                        out.println("EXIT");  // №8: корректное закрытие
                        running = false;
                    }
                    default -> System.out.println("Неизвестная команда.");
                }
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("Не удалось подключиться к серверу: " + e.getMessage());
        }
    }

    private static String askNickname(Scanner console) {
        System.out.print("Введите никнейм: ");
        return console.nextLine().trim();
    }

    // №4: запрос списка, выбор адресата, отправка
    private static void showUsersAndSend(LinkedBlockingQueue<String> inbox,
                                         Scanner console, PrintWriter out) throws InterruptedException {
        while (true) {
            String msg = inbox.poll(5, TimeUnit.SECONDS);
            if (msg == null) {
                System.out.println("Сервер не ответил на запрос списка. Попробуйте ещё раз.");
                return;
            }
            if (msg.startsWith("LIST|")) {
                String users = msg.substring(5);
                System.out.println("Подключённые пользователи: " + (users.isEmpty() ? "(никого)" : users));
                System.out.print("Адресат: ");
                String to = console.nextLine().trim();
                System.out.print("Текст сообщения: ");
                out.println("MSG|" + to + "|" + console.nextLine());
                return;
            }
            printServerMessage(msg);
        }
    }

    private static void drain(LinkedBlockingQueue<String> inbox) throws InterruptedException {
        String pending;
        while ((pending = inbox.poll(100, TimeUnit.MILLISECONDS)) != null) {
            printServerMessage(pending);
        }
    }

    private static void printServerMessage(String msg) {
        if (msg.startsWith("SYS|"))
            System.out.println(msg.substring(4));
        else System.out.println(msg); // уже в формате [отправитель -> получатель]: текст
    }
}