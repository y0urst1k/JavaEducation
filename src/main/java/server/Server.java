package server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Server {
    private static final Logger logger = LoggerFactory.getLogger(Server.class);
    public static final int PORT = 8080;

    // ник -> обработчик его соединения
    private final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        new Server().start();
    }

    public void start() throws IOException {
        try (ServerSocket server = new ServerSocket(PORT)) {
            logger.info("Сервер запущен на порту {}", PORT);
            while (true) {
                Socket socket = server.accept();
                logger.info("Новое подключение: {}", socket.getRemoteSocketAddress());
                new Thread(new ClientHandler(socket, this)).start();
            }
        }
    }

    public synchronized boolean register(String nickname, ClientHandler handler) {
        if (nickname == null || nickname.isBlank() || clients.containsKey(nickname)) {
            return false;
        }
        clients.put(nickname, handler);
        return true;
    }

    public void unregister(String nickname) {
        clients.remove(nickname);
        logger.info("Пользователь отключился: {}", nickname);
    }

    public void broadcast(String from, String text) {
        String formatted = "[" + from + " -> ALL]: " + text;
        for (ClientHandler c : clients.values()) {
            c.send(formatted);
        }
        logger.info("Входящее сообщение: {} -> ALL: {}", from, text);
    }

    public void sendPrivate(String from, String to, String text) {
        logger.info("Входящее сообщение: {} -> {}: {}", from, to, text);
        String formatted = "[" + from + " -> " + to + "]: " + text;
        ClientHandler target = clients.get(to);
        if (target == null) {
            logger.warn("Получатель не найден: {}", to);
            ClientHandler sender = clients.get(from);
            if (sender != null)
                sender.send("SYS|Пользователь \"" + to + "\" не найден или отключился.");
            return;
        }
        target.send(formatted);
        ClientHandler sender = clients.get(from);
        if (sender != null)
            sender.send(formatted); // копия отправителю
    }

    public String userList() {
        return String.join(", ", clients.keySet());
    }
}
