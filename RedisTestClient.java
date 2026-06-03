import java.io.*;
import java.net.*;

public class RedisTestClient {

    static String send(String cmd) throws Exception {
        Socket s = new Socket("localhost", 6379);

        BufferedWriter out =
                new BufferedWriter(new OutputStreamWriter(s.getOutputStream()));
        BufferedReader in =
                new BufferedReader(new InputStreamReader(s.getInputStream()));

        out.write(cmd);
        out.flush();

        String line = in.readLine();
        s.close();
        return line;
    }

    public static void main(String[] args) throws Exception {

        System.out.println("PING -> " +
                send("*1\r\n$4\r\nPING\r\n"));

        send("*3\r\n$3\r\nSET\r\n$3\r\nkey\r\n$5\r\nvalue\r\n");

        System.out.println("GET -> " +
                send("*2\r\n$3\r\nGET\r\n$3\r\nkey\r\n"));
    }
}