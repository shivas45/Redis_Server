import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class MiniRedisServer {

    static class Value {
        String data;
        long expiry; // -1 = no expiry

        Value(String d, long e) {
            data = d;
            expiry = e;
        }
    }

    static Map<String, Value> store = new ConcurrentHashMap<>();

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(6379);
        System.out.println("Redis server started on 6379");

        while (true) {
            Socket client = server.accept();
            new Thread(() -> handleClient(client)).start();
        }
    }

    static void handleClient(Socket socket) {
        try (
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            BufferedWriter out = new BufferedWriter(
                    new OutputStreamWriter(socket.getOutputStream()))
        ) {

            while (true) {
                List<String> cmd = parseRESP(in);
                if (cmd == null) break;

                String response = execute(cmd);
                out.write(response);
                out.flush();
            }

        } catch (Exception ignored) {}
    }

    // ---------------- RESP PARSER ----------------

    static List<String> parseRESP(BufferedReader in) throws IOException {
        String line = in.readLine();
        if (line == null) return null;

        if (!line.startsWith("*"))
            return null;

        int count = Integer.parseInt(line.substring(1));
        List<String> parts = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            String lenLine = in.readLine(); // $len
            int len = Integer.parseInt(lenLine.substring(1));

            char[] buf = new char[len];
            in.read(buf, 0, len);
            in.readLine(); // consume \r\n

            parts.add(new String(buf));
        }
        return parts;
    }

    // ---------------- COMMAND EXECUTION ----------------

    static String execute(List<String> cmd) {

        String name = cmd.get(0).toUpperCase();

        try {

            switch (name) {

                case "PING":
                    if (cmd.size() == 1) return "+PONG\r\n";
                    return bulk(cmd.get(1));

                case "ECHO":
                    if (cmd.size() != 2)
                        return error("wrong number of arguments");
                    return bulk(cmd.get(1));

                case "SET":
                    return handleSet(cmd);

                case "GET":
                    return handleGet(cmd);

                default:
                    return error("unknown command");
            }

        } catch (Exception e) {
            return error("protocol error");
        }
    }

    // ---------------- SET ----------------

    static String handleSet(List<String> cmd) {
        if (cmd.size() < 3) return error("wrong number of arguments");

        String key = cmd.get(1);
        String val = cmd.get(2);

        long expiry = -1;

        if (cmd.size() == 5) {
            String type = cmd.get(3).toUpperCase();
            long t = Long.parseLong(cmd.get(4));

            if (type.equals("EX"))
                expiry = System.currentTimeMillis() + t * 1000;
            else if (type.equals("PX"))
                expiry = System.currentTimeMillis() + t;
        }

        store.put(key, new Value(val, expiry));
        return "+OK\r\n";
    }

    // ---------------- GET ----------------

    static String handleGet(List<String> cmd) {
        if (cmd.size() != 2) return error("wrong number of arguments");

        String key = cmd.get(1);
        Value v = store.get(key);

        if (v == null) return "$-1\r\n";

        if (v.expiry != -1 && System.currentTimeMillis() > v.expiry) {
            store.remove(key);
            return "$-1\r\n";
        }

        return bulk(v.data);
    }

    // ---------------- RESP HELPERS ----------------

    static String bulk(String s) {
        return "$" + s.length() + "\r\n" + s + "\r\n";
    }

    static String error(String msg) {
        return "-ERR " + msg + "\r\n";
    }
}