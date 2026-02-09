import java.io.*;
import java.net.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Server {

    private static Map<String, ClientHandler> users = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(5555);
            System.out.println("Server started on port 5555...");

            while (true) {
                Socket socket = serverSocket.accept();
                new ClientHandler(socket).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addUser(String name, ClientHandler ch) {
        users.put(name, ch);
        broadcastUsers();
    }

    public static void removeUser(String name) {
        users.remove(name);
        broadcastUsers();
    }

    public static void broadcastUsers() {
        StringBuilder sb = new StringBuilder("ONLINE:");
        for (String user : users.keySet()) {
            sb.append(user).append(",");
        }
        for (ClientHandler ch : users.values()) {
            ch.send(sb.toString());
        }
    }

    public static void sendPrivate(String sender, String receiver, String msg) {
        ClientHandler r = users.get(receiver);
        ClientHandler s = users.get(sender);

        if (r != null)
            r.send("MSG:" + sender + ":" + msg);
        if (s != null)
            s.send("MSG:" + sender + ":" + msg);
    }
}

class ClientHandler extends Thread {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String name;

    public ClientHandler(Socket socket) {
        try {
            this.socket = socket;
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void send(String msg) {
        out.println(msg);
    }

    public void run() {
        try {
            name = in.readLine();
            System.out.println(name + " connected");
            Server.addUser(name, this);

            String msg;
            while ((msg = in.readLine()) != null) {
                if (msg.startsWith("PRIVATE:")) {
                    String[] parts = msg.split(":", 3);
                    Server.sendPrivate(name, parts[1], parts[2]);
                }
            }
        } catch (Exception e) {
            System.out.println(name + " disconnected");
        } finally {
            Server.removeUser(name);
        }
    }
}
