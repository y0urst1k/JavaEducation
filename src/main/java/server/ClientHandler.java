package server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(ClientHandler.class);

    private final Socket socket;
    private final Server server;
    private final BufferedReader in;
    private final PrintWriter out;
    private String nickname;

    public ClientHandler(Socket socket, Server server) throws IOException {
        this.socket = socket;
        this.server = server;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
    }

    @Override
    public void run() {
        try {
            // регистрация: клиент присылает ник первой строкой
            while (true) {
                String candidate = in.readLine();
                if (candidate == null)
                    return;
                String nick = candidate.trim();
                if (server.register(nick, this)) {
                    nickname = nick;
                    out.println("NICK_OK");
                    break;
                }
                logger.warn("Отклонён никнейм: {}", nick);
                out.println("NICK_TAKEN");
            }
            logger.info("Пользователь подключился: {}", nickname);
            out.println("SYS|Вы вошли как " + nickname + ". В сети: " + server.userList());

            String line;
            while ((line = in.readLine()) != null) {
                if ("EXIT".equals(line))
                    break;

                if ("USERS".equals(line)) {                       // запрос списка пользователей
                    out.println("LIST|" + server.userList());
                    continue;
                }

                String[] parts = line.split("\\|", 3);
                if (parts.length == 3 && "MSG".equals(parts[0])) {
                    String to = parts[1].trim();
                    String text = parts[2];
                    if (to.equalsIgnoreCase("ALL")) {
                        server.broadcast(nickname, text);
                    } else {
                        server.sendPrivate(nickname, to, text);
                    }
                } else {
                    logger.warn("Некорректный формат сообщения от {}: {}", nickname, line);
                    out.println("SYS|Некорректный формат сообщения.");
                }
            }
        } catch (IOException e) {
            logger.error("Ошибка при обработке клиента {}", nickname, e);
        } finally {
            if (nickname != null)
                server.unregister(nickname);
            try {
                socket.close();
            } catch (IOException e) {
                logger.error("Не удалось закрыть сокет клиента {}", nickname, e);
            }
        }
    }

    public void send(String message) {
        out.println(message);
    }
}